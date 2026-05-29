"""
Build the Large Print Word Search for Seniors book.

MINIMAL VERSION:
- Title page
- Copyright page
- 150 puzzles (one per page)
- Solutions (4 per page)

No welcome, how-to-solve, TOC, tips, notes, or extras.
Letters are precisely centered in each cell using true font metrics.
"""
from reportlab.lib.pagesizes import LETTER
from reportlab.lib.units import inch
from reportlab.pdfgen import canvas
from reportlab.lib.colors import black, HexColor

from themes import THEMES
from generator import generate_puzzle, GRID_SIZE

PAGE_W, PAGE_H = LETTER  # 612 x 792 pt (8.5 x 11 in)

# KDP-compliant margins
MARGIN_LR = 0.875 * inch
MARGIN_TB = 0.75 * inch

# Puzzle grid sizing - generous cells so letters sit comfortably
GRID_CELLS = GRID_SIZE                      # 15
GRID_SIZE_PT = 6.0 * inch                   # 432 pt total grid
CELL_SIZE = GRID_SIZE_PT / GRID_CELLS       # 28.8 pt per cell
PUZZLE_LETTER_SIZE = 18                     # large print

# Solution grid sizing - 4 per page (2 columns x 2 rows)
SOL_GRID_PT = 3.0 * inch                    # 216 pt
SOL_CELL = SOL_GRID_PT / GRID_CELLS         # 14.4 pt per cell
SOL_LETTER_SIZE = 9

# Helvetica-Bold cap height factor (from AFM: CapHeight = 718 / 1000)
CAP_HEIGHT_FACTOR = 0.718

FONT = "Helvetica-Bold"
FONT_REG = "Helvetica"


def draw_centered_letter(c, ch, cx, cy, font, size):
    """Draw a single character with its visual center exactly at (cx, cy)."""
    width = c.stringWidth(ch, font, size)
    cap_height = CAP_HEIGHT_FACTOR * size
    # Visual center of capital letter is cap_height/2 above the baseline.
    # We want the visual center at cy, so:
    baseline_y = cy - cap_height / 2
    c.setFont(font, size)
    c.drawString(cx - width / 2, baseline_y, ch)


def draw_centered_text(c, text, y, font=FONT, size=24):
    """Draw text horizontally centered on the page at given y (baseline)."""
    c.setFont(font, size)
    text_width = c.stringWidth(text, font, size)
    c.drawString((PAGE_W - text_width) / 2, y, text)


def draw_grid(c, grid, x_start, y_top, cell_size, letter_size,
              highlight_mask=None):
    """
    Draw a word search grid.
    - x_start: left edge of grid
    - y_top: top edge of grid (in PDF coordinates, larger y = up)
    - cell_size: side length of each cell
    - letter_size: font size for letters
    - highlight_mask: optional 2D bool list to shade cells (for solutions)
    """
    n = len(grid)
    grid_h = n * cell_size

    # Highlight cells (solutions) BEFORE grid lines so lines stay on top
    if highlight_mask is not None:
        c.setFillColor(HexColor("#CCCCCC"))
        for r in range(n):
            for cc in range(n):
                if highlight_mask[r][cc]:
                    cx = x_start + cc * cell_size
                    cy = y_top - (r + 1) * cell_size
                    c.rect(cx, cy, cell_size, cell_size, stroke=0, fill=1)
        c.setFillColor(black)

    # Inner grid lines (thin)
    c.setStrokeColor(black)
    c.setLineWidth(0.4)
    for i in range(1, n):
        # vertical
        x = x_start + i * cell_size
        c.line(x, y_top, x, y_top - grid_h)
        # horizontal
        y = y_top - i * cell_size
        c.line(x_start, y, x_start + grid_h, y)

    # Outer border (thick)
    c.setLineWidth(1.5)
    c.rect(x_start, y_top - grid_h, grid_h, grid_h, stroke=1, fill=0)

    # Letters - perfectly centered
    for r in range(n):
        for cc in range(n):
            ch = grid[r][cc]
            cell_cx = x_start + (cc + 0.5) * cell_size
            cell_cy = y_top - (r + 0.5) * cell_size
            draw_centered_letter(c, ch, cell_cx, cell_cy, FONT, letter_size)


def draw_word_list(c, words, y_top, font_size=12, line_height=17, columns=3):
    """Draw the find-these-words list under the grid in 3 columns."""
    # Sort alphabetically for cleaner appearance
    words = sorted(words)
    col_width = (PAGE_W - 2 * MARGIN_LR) / columns
    rows_per_col = (len(words) + columns - 1) // columns
    c.setFont(FONT, font_size)
    for i, w in enumerate(words):
        col = i // rows_per_col
        row = i % rows_per_col
        x = MARGIN_LR + col * col_width + 0.15 * inch
        y = y_top - row * line_height
        c.drawString(x, y, w)


def page_number(c, page_num):
    c.setFont(FONT_REG, 9)
    text = str(page_num)
    tw = c.stringWidth(text, FONT_REG, 9)
    c.drawString((PAGE_W - tw) / 2, 0.4 * inch, text)


def build_book(output_path):
    c = canvas.Canvas(output_path, pagesize=LETTER)
    c.setTitle("Large Print Word Search for Seniors")
    c.setAuthor("Puzzle Press")
    c.setSubject("150 Large Print Word Search Puzzles for Adults and Seniors")
    c.setKeywords("word search, large print, seniors, puzzles, brain games, activity book")

    page_num = 0

    # =========================================================
    # PAGE 1: TITLE
    # =========================================================
    page_num += 1
    draw_centered_text(c, "LARGE PRINT", PAGE_H - 3.0 * inch, FONT, 44)
    draw_centered_text(c, "WORD SEARCH", PAGE_H - 3.85 * inch, FONT, 44)
    draw_centered_text(c, "FOR SENIORS", PAGE_H - 4.7 * inch, FONT, 44)

    c.setLineWidth(2)
    c.line(2 * inch, PAGE_H - 5.2 * inch, PAGE_W - 2 * inch, PAGE_H - 5.2 * inch)

    draw_centered_text(c, "150 LARGE PRINT PUZZLES", PAGE_H - 5.85 * inch, FONT, 22)
    draw_centered_text(c, "WITH COMPLETE SOLUTIONS", PAGE_H - 6.35 * inch, FONT, 22)

    draw_centered_text(c, "Puzzle Press", 1.3 * inch, FONT, 18)
    c.showPage()

    # =========================================================
    # PAGE 2: COPYRIGHT
    # =========================================================
    page_num += 1
    y = PAGE_H / 2 + 0.5 * inch
    lines = [
        "Copyright (c) 2026 Puzzle Press",
        "",
        "All rights reserved.",
        "",
        "No part of this book may be reproduced",
        "without the written permission of the publisher.",
        "",
        "First Edition, 2026",
    ]
    c.setFont(FONT_REG, 12)
    for line in lines:
        tw = c.stringWidth(line, FONT_REG, 12)
        c.drawString((PAGE_W - tw) / 2, y, line)
        y -= 0.32 * inch
    c.showPage()

    # =========================================================
    # 150 PUZZLE PAGES (one per page)
    # =========================================================
    puzzles_data = []
    for idx, (title, words) in enumerate(THEMES):
        page_num += 1
        grid, mask, placed = generate_puzzle(words, seed=2000 + idx)
        puzzles_data.append((title, grid, mask, placed))

        # Header
        draw_centered_text(c, f"Puzzle {idx + 1}", PAGE_H - 0.95 * inch, FONT_REG, 14)
        draw_centered_text(c, title.upper(), PAGE_H - 1.35 * inch, FONT, 24)

        # Grid centered horizontally, just under header
        grid_x = (PAGE_W - GRID_SIZE_PT) / 2
        grid_y_top = PAGE_H - 1.75 * inch
        draw_grid(c, grid, grid_x, grid_y_top, CELL_SIZE, PUZZLE_LETTER_SIZE)

        # Word list below grid
        wl_y = grid_y_top - GRID_SIZE_PT - 0.45 * inch
        draw_word_list(c, placed, wl_y, font_size=12, line_height=17, columns=3)

        page_number(c, page_num)
        c.showPage()

    # =========================================================
    # SOLUTIONS - 4 per page (2x2 grid)
    # =========================================================
    SOL_PER_PAGE = 4
    # Layout: 2 columns x 2 rows
    horizontal_gap = 0.3 * inch
    block_w = SOL_GRID_PT
    total_blocks_w = 2 * block_w + horizontal_gap
    start_x = (PAGE_W - total_blocks_w) / 2
    col_xs = [start_x, start_x + block_w + horizontal_gap]

    # Vertical positions: title baselines for top and bottom rows
    title_size_sol = 11
    sol_top_padding = 0.6 * inch       # space below page header
    title_to_grid_gap = 0.18 * inch
    row_block_h = title_size_sol + title_to_grid_gap * 72 / 72 + SOL_GRID_PT
    # Simplify: place top row title at PAGE_H - 1.0", bottom row at midpoint
    title_ys = [
        PAGE_H - 1.05 * inch,
        PAGE_H - 1.05 * inch - SOL_GRID_PT - 0.85 * inch,
    ]

    sol_count = 0
    sol_page_open = False
    for idx, (title, grid, mask, placed) in enumerate(puzzles_data):
        if sol_count % SOL_PER_PAGE == 0:
            if sol_page_open:
                page_number(c, page_num)
                c.showPage()
            page_num += 1
            sol_page_open = True
            draw_centered_text(c, "SOLUTIONS", PAGE_H - 0.55 * inch, FONT, 12)

        slot = sol_count % SOL_PER_PAGE
        row = slot // 2
        col = slot % 2
        x = col_xs[col]
        y_title = title_ys[row]

        # Title
        ttl = f"#{idx + 1}: {title}"
        # truncate if too wide
        max_w = block_w
        while c.stringWidth(ttl, FONT, title_size_sol) > max_w and len(ttl) > 4:
            ttl = ttl[:-2] + "."
        c.setFont(FONT, title_size_sol)
        ttl_w = c.stringWidth(ttl, FONT, title_size_sol)
        c.drawString(x + (block_w - ttl_w) / 2, y_title, ttl)

        # Grid
        grid_y = y_title - 0.2 * inch
        draw_grid(c, grid, x, grid_y, SOL_CELL, SOL_LETTER_SIZE,
                  highlight_mask=mask)

        sol_count += 1

    if sol_page_open:
        page_number(c, page_num)
        c.showPage()

    c.save()
    return page_num


if __name__ == "__main__":
    import sys
    out = sys.argv[1] if len(sys.argv) > 1 else "Large_Print_Word_Search_for_Seniors.pdf"
    total = build_book(out)
    print(f"Built {out} with {total} pages")
