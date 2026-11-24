"""从导出的 PDF 里定位每个目录标题所在页，算出正文页码（封面 1 页 + 目录 1 页）。

用法：python tools/toc_from_pdf.py <pdf> <toc_entries.json> <out_pages.json>
"""
import json
import re
import sys
from pathlib import Path

import pymupdf

FRONT_PAGES = 2  # 封面 + 目录


def norm(text):
    return re.sub(r"\s+", "", text)


def main():
    pdf, entries_path, out_path = sys.argv[1], sys.argv[2], sys.argv[3]
    entries = json.loads(Path(entries_path).read_text(encoding="utf-8-sig"))
    doc = pymupdf.open(pdf)
    pages = {}
    for level, text in entries:
        target = norm(text)
        found = None
        for i in range(FRONT_PAGES, doc.page_count):
            page_text = norm(doc[i].get_text())
            if target in page_text:
                found = i + 1 - FRONT_PAGES
                break
        if found is None:
            print("  MISSING", text)
        pages[text] = found
        print(f"  {found if found is not None else '-':>3}  {text}")
    Path(out_path).write_text(json.dumps(pages, ensure_ascii=False, indent=2), encoding="utf-8")
    print("pdf pages:", doc.page_count, "->", out_path)


if __name__ == "__main__":
    main()
