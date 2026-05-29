# ebooks

eBooks for Amazon KDP publishing.

## Volume 1: Large Print Word Search for Seniors (150 Puzzles)

A 190-page word search puzzle book with **150 themed puzzles**, designed for
seniors and adults who prefer large print. Letters are perfectly centered in
each cell using true font metrics. Ready to upload to Amazon KDP.

### Files

- **`Large_Print_Word_Search_for_Seniors.pdf`** — Print-ready interior PDF
- **`AMAZON_KDP_LISTING_GUIDE.md`** — Publishing guide
- **`wordsearch_book_source/`** — Python source code

### Book Specifications

| Spec | Value |
|---|---|
| Trim size | 8.5" x 11" (Letter) |
| Pages | 190 |
| Puzzles | 150 themed word searches |
| Grid | 15 x 15 cells, 8 directions |
| Print | Large print (18pt), perfectly centered |
| Solutions | All 150 at the back (4 per page) |

### Regenerate the PDF

```bash
cd wordsearch_book_source
pip install reportlab
python build_book.py Large_Print_Word_Search_for_Seniors.pdf
```
