# ebooks

eBooks for Amazon KDP publishing.

## Volume 1: Large Print Word Search for Seniors

A 150-page word search puzzle book designed for seniors and adults who prefer
large print. Ready to upload to Amazon KDP as a paperback.

### Files

- **`Large_Print_Word_Search_for_Seniors.pdf`** — Print-ready interior PDF
  (150 pages, 8.5" x 11", KDP compliant)
- **`AMAZON_KDP_LISTING_GUIDE.md`** — Complete publishing guide with title,
  description, keywords, categories, and pricing
- **`wordsearch_book_source/`** — Python source code used to generate the book

### Book Specifications

| Spec | Value |
|---|---|
| Trim size | 8.5" x 11" (Letter) |
| Pages | 150 |
| Puzzles | 100 themed word searches |
| Grid | 15 x 15 cells, 8 directions |
| Print | Large print (18pt+) |
| Solutions | Included at the back |

### Regenerate the PDF

```bash
cd wordsearch_book_source
pip install reportlab
python build_book.py Large_Print_Word_Search_for_Seniors.pdf
```
