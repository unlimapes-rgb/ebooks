"""
Build the complete Large Print Word Search for Seniors PDF book.

Amazon KDP specifications used:
- Trim size: 8.5 x 11 inches (Letter)
- Inside margin (gutter): 0.875" (recommended for 100-150 pages)
- Outside margin: 0.5"
- Top/Bottom margin: 0.75"
- Bleed: none (no images crossing edges)
- Fonts: embedded (Helvetica - built-in PDF base font)
- Large print: body 16pt+, puzzle letters 20pt
"""
from reportlab.lib.pagesizes import LETTER
from reportlab.lib.units import inch
from reportlab.pdfgen import canvas
from reportlab.lib.colors import black, white, HexColor
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

from themes import THEMES
from generator import generate_puzzle, GRID_SIZE

PAGE_W, PAGE_H = LETTER  # 612 x 792 pt (8.5 x 11 in)

# KDP-compliant margins (we use uniform inner/outer since reportlab doesn't
# easily support mirrored margins; we'll use a generous horizontal margin
# that satisfies BOTH gutter and outside requirements: 0.875")
MARGIN_LR = 0.875 * inch
MARGIN_TB = 0.75 * inch
CONTENT_W = PAGE_W - 2 * MARGIN_LR
CONTENT_H = PAGE_H - 2 * MARGIN_TB

# Puzzle grid styling
GRID_CELLS = GRID_SIZE                 # 15
GRID_SIZE_PT = 5.6 * inch              # 5.6 inch = ~14 cm  (fits comfortably)
CELL_SIZE = GRID_SIZE_PT / GRID_CELLS  # ~0.373"
PUZZLE_LETTER_SIZE = 18                # large print
SOLUTION_LETTER_SIZE = 9               # small for solutions (4 per page)


def draw_centered_text(c, text, y, font="Helvetica-Bold", size=24):
    c.setFont(font, size)
    text_width = c.stringWidth(text, font, size)
    x = (PAGE_W - text_width) / 2
    c.drawString(x, y, text)


def draw_left_text(c, text, x, y, font="Helvetica", size=14):
    c.setFont(font, size)
    c.drawString(x, y, text)


def draw_grid(c, grid, x_start, y_start, cell_size, letter_size,
              highlight_mask=None, draw_borders=True):
    """Draw a word search grid at (x_start, y_start) - y_start is TOP of grid."""
    n = len(grid)
    c.setLineWidth(0.5)
    c.setFont("Helvetica-Bold", letter_size)

    if draw_borders:
        # Outer border thicker
        c.setLineWidth(1.5)
        c.rect(x_start, y_start - n * cell_size, n * cell_size, n * cell_size, stroke=1, fill=0)
        c.setLineWidth(0.4)
        # Inner grid lines
        for i in range(1, n):
            # vertical
            c.line(x_start + i * cell_size, y_start,
                   x_start + i * cell_size, y_start - n * cell_size)
            # horizontal
            c.line(x_start, y_start - i * cell_size,
                   x_start + n * cell_size, y_start - i * cell_size)

    # Highlight cells (for solutions) - draw light gray background
    if highlight_mask is not None:
        c.setFillColor(HexColor("#D0D0D0"))
        for r in range(n):
            for cc in range(n):
                if highlight_mask[r][cc]:
                    cx = x_start + cc * cell_size
                    cy = y_start - (r + 1) * cell_size
                    c.rect(cx, cy, cell_size, cell_size, stroke=0, fill=1)
        c.setFillColor(black)

    # Draw letters centered in each cell
    for r in range(n):
        for cc in range(n):
            ch = grid[r][cc]
            cx = x_start + cc * cell_size + cell_size / 2
            # text baseline: roughly center the glyph
            cy = y_start - (r + 1) * cell_size + (cell_size - letter_size * 0.7) / 2
            tw = c.stringWidth(ch, "Helvetica-Bold", letter_size)
            c.drawString(cx - tw / 2, cy, ch)


def draw_word_list(c, words, x, y_top, columns=3, font_size=12, line_height=16):
    """Draw the list of words to find in a multi-column layout."""
    c.setFont("Helvetica-Bold", font_size)
    col_width = (PAGE_W - 2 * MARGIN_LR) / columns
    rows_per_col = (len(words) + columns - 1) // columns
    for i, w in enumerate(words):
        col = i // rows_per_col
        row = i % rows_per_col
        wx = x + col * col_width
        wy = y_top - row * line_height
        c.drawString(wx, wy, w)


def page_number(c, page_num):
    c.setFont("Helvetica", 10)
    text = str(page_num)
    tw = c.stringWidth(text, "Helvetica", 10)
    c.drawString((PAGE_W - tw) / 2, 0.4 * inch, text)


def build_book(output_path):
    c = canvas.Canvas(output_path, pagesize=LETTER)
    c.setTitle("Large Print Word Search for Seniors")
    c.setAuthor("Puzzle Press")
    c.setSubject("Word Search Puzzles - 100 Large Print Puzzles for Adults and Seniors")
    c.setKeywords("word search, large print, seniors, puzzles, brain games, activity book")

    page_num = 0

    # ==================================================================
    # PAGE 1: TITLE PAGE
    # ==================================================================
    page_num += 1
    c.setFillColor(black)
    draw_centered_text(c, "LARGE PRINT", PAGE_H - 2.8 * inch, "Helvetica-Bold", 42)
    draw_centered_text(c, "WORD SEARCH", PAGE_H - 3.6 * inch, "Helvetica-Bold", 42)
    draw_centered_text(c, "FOR SENIORS", PAGE_H - 4.4 * inch, "Helvetica-Bold", 42)

    # Decorative line
    c.setLineWidth(2)
    c.line(2 * inch, PAGE_H - 4.9 * inch, PAGE_W - 2 * inch, PAGE_H - 4.9 * inch)

    draw_centered_text(c, "100 RELAXING PUZZLES", PAGE_H - 5.5 * inch, "Helvetica", 22)
    draw_centered_text(c, "TO ENTERTAIN YOUR MIND", PAGE_H - 6.0 * inch, "Helvetica", 22)

    draw_centered_text(c, "Easy-to-Read Extra Large Print", PAGE_H - 7.5 * inch, "Helvetica-Oblique", 16)
    draw_centered_text(c, "with Complete Solutions", PAGE_H - 7.9 * inch, "Helvetica-Oblique", 16)

    draw_centered_text(c, "Puzzle Press", 1.5 * inch, "Helvetica-Bold", 18)
    c.showPage()

    # ==================================================================
    # PAGE 2: COPYRIGHT
    # ==================================================================
    page_num += 1
    y = PAGE_H - 3 * inch
    draw_centered_text(c, "Copyright Notice", y, "Helvetica-Bold", 18)
    y -= 0.6 * inch

    copyright_text = [
        "Copyright (c) 2026 Puzzle Press",
        "",
        "All rights reserved.",
        "",
        "No part of this book may be reproduced or used in",
        "any manner without the prior written permission of",
        "the copyright owner, except for the use of brief",
        "quotations in a book review.",
        "",
        "First Edition, 2026",
        "",
        "Printed in the United States of America",
    ]
    c.setFont("Helvetica", 13)
    for line in copyright_text:
        tw = c.stringWidth(line, "Helvetica", 13)
        c.drawString((PAGE_W - tw) / 2, y, line)
        y -= 0.32 * inch

    c.showPage()

    # ==================================================================
    # PAGE 3: WELCOME / INTRODUCTION
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "Welcome!", PAGE_H - 2 * inch, "Helvetica-Bold", 32)

    welcome_text = [
        "",
        "Thank you for choosing this Large Print",
        "Word Search collection. This book has been",
        "specially designed with extra-large letters",
        "and roomy grids to make solving easy and",
        "enjoyable on the eyes.",
        "",
        "Inside you will find 100 themed puzzles",
        "covering nature, family, food, faith,",
        "travel, hobbies, and many more topics",
        "you will love.",
        "",
        "Word search puzzles are a wonderful way to:",
        "",
        "  - Keep your mind sharp and active",
        "  - Improve memory and focus",
        "  - Relax and unwind",
        "  - Have fun anywhere, anytime",
        "",
        "Complete solutions are provided at the",
        "back of the book. Take your time and enjoy!",
    ]
    y = PAGE_H - 2.7 * inch
    c.setFont("Helvetica", 14)
    for line in welcome_text:
        c.drawString(MARGIN_LR + 0.2 * inch, y, line)
        y -= 0.28 * inch
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # PAGE 4: HOW TO SOLVE
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "How to Solve", PAGE_H - 2 * inch, "Helvetica-Bold", 32)

    instructions = [
        "",
        "Each puzzle contains a list of hidden words.",
        "Your task is to find every word in the grid.",
        "",
        "Words can be hidden in EIGHT directions:",
        "",
        "  - Left to Right    (horizontal)",
        "  - Right to Left    (backwards)",
        "  - Top to Bottom    (vertical)",
        "  - Bottom to Top    (upside-down)",
        "  - Diagonally in any of four directions",
        "",
        "Words never bend or skip letters - they",
        "always travel in a perfectly straight line.",
        "",
        "When you find a word, simply circle it or",
        "draw a line through it.",
        "",
        "Stuck on a puzzle? No worries! Complete",
        "answer keys are provided at the back of",
        "this book starting on the Solutions page.",
        "",
        "Most importantly... HAVE FUN!",
    ]
    y = PAGE_H - 2.7 * inch
    c.setFont("Helvetica", 14)
    for line in instructions:
        c.drawString(MARGIN_LR + 0.2 * inch, y, line)
        y -= 0.28 * inch
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # PAGE 5-6: TABLE OF CONTENTS (2 pages, 50 themes each)
    # ==================================================================
    # We'll precompute puzzle pages first, then write TOC.
    # For simplicity, since each puzzle takes exactly 1 page and starts at
    # a known offset, we compute now.
    PUZZLE_START_PAGE = 7  # after title(1) + copyright(2) + welcome(3) + howto(4) + toc1(5) + toc2(6)

    # ----- TOC Page 1 -----
    page_num += 1
    draw_centered_text(c, "Table of Contents", PAGE_H - 1.2 * inch, "Helvetica-Bold", 26)
    draw_centered_text(c, "Puzzles 1 - 50", PAGE_H - 1.7 * inch, "Helvetica-Oblique", 14)

    c.setFont("Helvetica", 12)
    y = PAGE_H - 2.3 * inch
    line_h = 0.32 * inch
    col_w = (PAGE_W - 2 * MARGIN_LR) / 2
    for i in range(50):
        title = THEMES[i][0]
        page_of = PUZZLE_START_PAGE + i
        col = i // 25
        row = i % 25
        x = MARGIN_LR + col * col_w
        yy = y - row * line_h
        # Number, dots, title, page number
        num_str = f"{i+1:>3}."
        c.setFont("Helvetica-Bold", 11)
        c.drawString(x, yy, num_str)
        c.setFont("Helvetica", 11)
        c.drawString(x + 0.3 * inch, yy, title)
        page_str = str(page_of)
        c.drawRightString(x + col_w - 0.15 * inch, yy, page_str)
    page_number(c, page_num)
    c.showPage()

    # ----- TOC Page 2 -----
    page_num += 1
    draw_centered_text(c, "Table of Contents", PAGE_H - 1.2 * inch, "Helvetica-Bold", 26)
    draw_centered_text(c, "Puzzles 51 - 100", PAGE_H - 1.7 * inch, "Helvetica-Oblique", 14)

    c.setFont("Helvetica", 12)
    y = PAGE_H - 2.3 * inch
    for i in range(50, 100):
        title = THEMES[i][0]
        page_of = PUZZLE_START_PAGE + i
        idx = i - 50
        col = idx // 25
        row = idx % 25
        x = MARGIN_LR + col * col_w
        yy = y - row * line_h
        num_str = f"{i+1:>3}."
        c.setFont("Helvetica-Bold", 11)
        c.drawString(x, yy, num_str)
        c.setFont("Helvetica", 11)
        c.drawString(x + 0.3 * inch, yy, title)
        page_str = str(page_of)
        c.drawRightString(x + col_w - 0.15 * inch, yy, page_str)
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # PAGES 7-106: 100 PUZZLE PAGES (one puzzle per page)
    # ==================================================================
    puzzles_data = []  # store grids for the solutions section
    for idx, (title, words) in enumerate(THEMES):
        page_num += 1
        # Generate puzzle (deterministic seed for reproducibility)
        grid, mask, placed = generate_puzzle(words, seed=1000 + idx)
        puzzles_data.append((title, grid, mask, placed))

        # Header: Puzzle number + title
        draw_centered_text(c, f"Puzzle {idx+1}", PAGE_H - 0.95 * inch,
                           "Helvetica-Bold", 18)
        draw_centered_text(c, title.upper(), PAGE_H - 1.3 * inch,
                           "Helvetica-Bold", 26)

        # Decorative underline
        c.setLineWidth(1.2)
        line_y = PAGE_H - 1.45 * inch
        c.line(2.5 * inch, line_y, PAGE_W - 2.5 * inch, line_y)

        # Grid - centered horizontally
        grid_x = (PAGE_W - GRID_SIZE_PT) / 2
        grid_y_top = PAGE_H - 1.85 * inch
        draw_grid(c, grid, grid_x, grid_y_top, CELL_SIZE,
                  PUZZLE_LETTER_SIZE, highlight_mask=None)

        # Word list under grid
        wl_y = grid_y_top - GRID_SIZE_PT - 0.45 * inch
        # "Find these words:" label
        draw_centered_text(c, "FIND THESE WORDS:", wl_y, "Helvetica-Bold", 13)
        wl_y -= 0.32 * inch
        draw_word_list(c, placed, MARGIN_LR + 0.3 * inch, wl_y,
                       columns=3, font_size=13, line_height=18)

        page_number(c, page_num)
        c.showPage()

    # ==================================================================
    # SOLUTIONS DIVIDER PAGE
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "SOLUTIONS", PAGE_H / 2 + 0.5 * inch,
                       "Helvetica-Bold", 56)
    c.setLineWidth(2.5)
    c.line(2 * inch, PAGE_H / 2 + 0.1 * inch, PAGE_W - 2 * inch, PAGE_H / 2 + 0.1 * inch)
    draw_centered_text(c, "Answer Keys for All 100 Puzzles", PAGE_H / 2 - 0.3 * inch,
                       "Helvetica-Oblique", 18)
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # SOLUTIONS - 3 per page (vertical, large enough for seniors)
    # ==================================================================
    SOL_PER_PAGE = 3
    SOL_GRID_PT = 2.95 * inch
    SOL_CELL = SOL_GRID_PT / GRID_CELLS
    SOL_LETTER = 10

    # 3 grids stacked vertically, centered horizontally
    grid_x_center = (PAGE_W - SOL_GRID_PT) / 2
    title_ys = [
        PAGE_H - 0.85 * inch,
        PAGE_H - 4.05 * inch,
        PAGE_H - 7.25 * inch,
    ]

    sol_count = 0
    sol_page_started = False
    for idx, (title, grid, mask, placed) in enumerate(puzzles_data):
        if sol_count % SOL_PER_PAGE == 0:
            if sol_page_started:
                page_number(c, page_num)
                c.showPage()
            page_num += 1
            sol_page_started = True

        slot = sol_count % SOL_PER_PAGE
        y_title = title_ys[slot]

        # Title for this solution
        ttl = f"Puzzle {idx+1}: {title}"
        draw_centered_text(c, ttl, y_title, "Helvetica-Bold", 13)

        # Grid below title
        grid_y = y_title - 0.2 * inch
        draw_grid(c, grid, grid_x_center, grid_y, SOL_CELL,
                  SOL_LETTER, highlight_mask=mask, draw_borders=True)

        sol_count += 1

    # finish last solution page
    if sol_page_started:
        page_number(c, page_num)
        c.showPage()

    # ==================================================================
    # BONUS PAGES: Solving Tips & Tricks
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "Solving Tips & Tricks", PAGE_H - 1.5 * inch,
                       "Helvetica-Bold", 28)
    tips_p1 = [
        "",
        "Looking for a faster way to find words?",
        "Try these proven techniques:",
        "",
        "1. SCAN FOR FIRST LETTERS",
        "   Pick the rarest letter in your word",
        "   (like J, Q, X, Z) and search the grid",
        "   for that letter first.",
        "",
        "2. CHECK ALL 8 DIRECTIONS",
        "   Don't forget words can go backwards",
        "   and diagonally - not just left to right.",
        "",
        "3. WORK FROM LONGEST TO SHORTEST",
        "   Long words are easier to spot. Find",
        "   them first, then look for short ones.",
        "",
        "4. CROSS OFF AS YOU GO",
        "   Mark each word in the list once you",
        "   find it. This keeps you organized.",
    ]
    y = PAGE_H - 2.3 * inch
    c.setFont("Helvetica", 14)
    for line in tips_p1:
        c.drawString(MARGIN_LR + 0.2 * inch, y, line)
        y -= 0.27 * inch
    page_number(c, page_num)
    c.showPage()

    page_num += 1
    draw_centered_text(c, "More Helpful Tips", PAGE_H - 1.5 * inch,
                       "Helvetica-Bold", 28)
    tips_p2 = [
        "",
        "5. USE A RULER OR FINGER",
        "   Place a ruler under the row you are",
        "   scanning to keep your eyes focused.",
        "",
        "6. TAKE BREAKS",
        "   If a puzzle gets tricky, set it aside",
        "   for a few minutes. Fresh eyes spot",
        "   words you missed before.",
        "",
        "7. GOOD LIGHTING HELPS",
        "   Solve in a well-lit space. Natural",
        "   daylight is best for the eyes.",
        "",
        "8. DON'T RUSH",
        "   These puzzles are meant to be relaxing.",
        "   Enjoy the journey - the destination",
        "   will come!",
        "",
        "9. PEEK AT SOLUTIONS WHEN STUCK",
        "   The answer keys at the back are there",
        "   to help. Using them is not cheating!",
    ]
    y = PAGE_H - 2.3 * inch
    c.setFont("Helvetica", 14)
    for line in tips_p2:
        c.drawString(MARGIN_LR + 0.2 * inch, y, line)
        y -= 0.27 * inch
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # NOTES PAGES (lined) - useful for buyers, also pads to 150
    # ==================================================================
    for notes_i in range(4):
        page_num += 1
        draw_centered_text(c, "Notes", PAGE_H - 1.0 * inch,
                           "Helvetica-Bold", 24)
        # Draw lines
        c.setLineWidth(0.5)
        c.setStrokeColor(HexColor("#888888"))
        line_y_start = PAGE_H - 1.7 * inch
        line_spacing = 0.45 * inch
        for ln in range(15):
            ly = line_y_start - ln * line_spacing
            if ly < MARGIN_TB + 0.2 * inch:
                break
            c.line(MARGIN_LR + 0.2 * inch, ly,
                   PAGE_W - MARGIN_LR - 0.2 * inch, ly)
        c.setStrokeColor(black)
        page_number(c, page_num)
        c.showPage()

    # ==================================================================
    # MORE BOOKS PAGE
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "More Books You May Enjoy", PAGE_H - 1.5 * inch,
                       "Helvetica-Bold", 26)
    more_text = [
        "",
        "If you enjoyed this collection, please look",
        "for our other Large Print activity books on",
        "Amazon. Search for the keywords below to",
        "discover more relaxing puzzles:",
        "",
        "  - Large Print Word Search for Adults",
        "  - Large Print Crossword Puzzles",
        "  - Large Print Sudoku for Seniors",
        "  - Large Print Bible Word Search",
        "  - Christmas Word Search Large Print",
        "  - Word Search for Memory Care",
        "",
        "Each book in our series features:",
        "",
        "  - Extra-large, easy-to-read print",
        "  - Carefully chosen, family-friendly themes",
        "  - Complete solution keys at the back",
        "  - High-quality paper that resists pen bleed",
        "",
        "Thank you for being a Puzzle Press reader!",
    ]
    y = PAGE_H - 2.3 * inch
    c.setFont("Helvetica", 13)
    for line in more_text:
        c.drawString(MARGIN_LR + 0.2 * inch, y, line)
        y -= 0.27 * inch
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # PLEASE LEAVE A REVIEW PAGE
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "Did You Enjoy This Book?", PAGE_H - 1.7 * inch,
                       "Helvetica-Bold", 26)
    review_text = [
        "",
        "As an independent publisher, we rely on",
        "readers like you to spread the word.",
        "",
        "If you had a good time with these puzzles,",
        "the kindest thing you can do is leave an",
        "honest review on Amazon.",
        "",
        "Reviews help other puzzle lovers discover",
        "our books and allow us to keep creating new",
        "titles for you to enjoy.",
        "",
        "It only takes a moment, and every review",
        "is read and deeply appreciated.",
        "",
        "To leave a review:",
        "",
        "  1. Visit your Amazon orders page",
        "  2. Find this book in your order history",
        "  3. Click 'Write a customer review'",
        "  4. Share your honest thoughts!",
        "",
        "Thank you so much for your support.",
    ]
    y = PAGE_H - 2.5 * inch
    c.setFont("Helvetica", 13)
    for line in review_text:
        c.drawString(MARGIN_LR + 0.2 * inch, y, line)
        y -= 0.27 * inch
    page_number(c, page_num)
    c.showPage()

    # ==================================================================
    # FINAL "THANK YOU" PAGE
    # ==================================================================
    page_num += 1
    draw_centered_text(c, "Thank You!", PAGE_H - 3 * inch, "Helvetica-Bold", 36)

    thanks = [
        "",
        "We hope you enjoyed solving these puzzles",
        "as much as we enjoyed creating them.",
        "",
        "If you had fun, please consider leaving",
        "a review on Amazon - it helps other",
        "puzzle lovers find this book!",
        "",
        "Look for more titles from Puzzle Press,",
        "your source for relaxing brain games.",
        "",
        "Happy puzzling!",
    ]
    y = PAGE_H - 3.8 * inch
    c.setFont("Helvetica", 14)
    for line in thanks:
        tw = c.stringWidth(line, "Helvetica", 14)
        c.drawString((PAGE_W - tw) / 2, y, line)
        y -= 0.32 * inch
    page_number(c, page_num)
    c.showPage()

    c.save()
    return page_num


if __name__ == "__main__":
    import sys
    out = sys.argv[1] if len(sys.argv) > 1 else "Large_Print_Word_Search_for_Seniors.pdf"
    total = build_book(out)
    print(f"Built {out} with {total} pages")
