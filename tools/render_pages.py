"""把 PDF 每页渲染成 PNG，便于逐页检查排版。

用法：python tools/render_pages.py [pdf] [outdir] [dpi] [pages]
pages 形如 "1,2,7-9"，省略则渲染全部。
"""
import sys
from pathlib import Path

import pymupdf


def main():
    pdf = sys.argv[1] if len(sys.argv) > 1 else "docs/_preview.pdf"
    outdir = Path(sys.argv[2] if len(sys.argv) > 2 else "docs/_prev")
    dpi = int(sys.argv[3]) if len(sys.argv) > 3 else 110
    spec = sys.argv[4] if len(sys.argv) > 4 else ""
    outdir.mkdir(parents=True, exist_ok=True)
    doc = pymupdf.open(pdf)
    wanted = set()
    for part in filter(None, spec.split(",")):
        if "-" in part:
            a, b = part.split("-")
            wanted.update(range(int(a), int(b) + 1))
        else:
            wanted.add(int(part))
    if not wanted:
        wanted = set(range(1, doc.page_count + 1))
    for i in sorted(wanted):
        if i > doc.page_count:
            continue
        pix = doc[i - 1].get_pixmap(dpi=dpi)
        pix.save(str(outdir / f"p{i:02d}.png"))
    print("pdf pages", doc.page_count, "rendered", len(wanted))


if __name__ == "__main__":
    main()
