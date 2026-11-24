"""合并 docs/part*.md 为完整报告 Markdown。"""
from pathlib import Path

DOCS = Path(__file__).resolve().parent.parent / "docs"
parts = sorted(DOCS.glob("part[1-9].md"))
text = "\n\n".join(p.read_text(encoding="utf-8").strip() for p in parts)
out = DOCS / "课程设计报告.md"
out.write_text(text + "\n", encoding="utf-8")
print("merged", len(parts), "parts ->", out.name, len(text), "chars")
