"""
Word search grid generator.
Places words in 8 directions inside a 15x15 grid.
"""
import random
import string

GRID_SIZE = 15

# 8 directions: (dr, dc)
DIRECTIONS = [
    (0, 1),    # right
    (0, -1),   # left
    (1, 0),    # down
    (-1, 0),   # up
    (1, 1),    # down-right
    (-1, -1),  # up-left
    (1, -1),   # down-left
    (-1, 1),   # up-right
]


def _can_place(grid, word, r, c, dr, dc):
    n = len(word)
    rows = len(grid)
    cols = len(grid[0])
    end_r = r + dr * (n - 1)
    end_c = c + dc * (n - 1)
    if not (0 <= end_r < rows and 0 <= end_c < cols):
        return False
    for i, ch in enumerate(word):
        rr = r + dr * i
        cc = c + dc * i
        existing = grid[rr][cc]
        if existing != "" and existing != ch:
            return False
    return True


def _place(grid, mask, word, r, c, dr, dc):
    for i, ch in enumerate(word):
        rr = r + dr * i
        cc = c + dc * i
        grid[rr][cc] = ch
        mask[rr][cc] = True


def generate_puzzle(words, seed=None, size=GRID_SIZE):
    """
    Place every word in 'words' on a size x size grid.
    Returns: (grid, solution_mask, placed_words)
    grid: 2D list of single uppercase characters (final puzzle, fully filled)
    solution_mask: 2D list of booleans (True if cell is part of a placed word)
    placed_words: list of words actually placed (skips any that didn't fit)
    """
    rng = random.Random(seed)
    grid = [["" for _ in range(size)] for _ in range(size)]
    mask = [[False for _ in range(size)] for _ in range(size)]

    # Sort words longest first for better packing
    word_order = sorted(words, key=len, reverse=True)
    placed = []

    for word in word_order:
        if len(word) > size:
            continue
        success = False
        # Try many random positions/directions
        attempts = list(DIRECTIONS)
        rng.shuffle(attempts)
        for _ in range(400):
            dr, dc = rng.choice(DIRECTIONS)
            r = rng.randint(0, size - 1)
            c = rng.randint(0, size - 1)
            if _can_place(grid, word, r, c, dr, dc):
                _place(grid, mask, word, r, c, dr, dc)
                placed.append(word)
                success = True
                break
        if not success:
            # Exhaustive fallback
            positions = [(r, c, dr, dc)
                         for r in range(size)
                         for c in range(size)
                         for (dr, dc) in DIRECTIONS]
            rng.shuffle(positions)
            for r, c, dr, dc in positions:
                if _can_place(grid, word, r, c, dr, dc):
                    _place(grid, mask, word, r, c, dr, dc)
                    placed.append(word)
                    success = True
                    break

    # Fill empty cells with random letters
    for r in range(size):
        for c in range(size):
            if grid[r][c] == "":
                grid[r][c] = rng.choice(string.ascii_uppercase)

    return grid, mask, placed
