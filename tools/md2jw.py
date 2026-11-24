"""把课程设计报告 Markdown 排成《Java Web开发项目设计》任务书要求的 Word 格式。

格式要求（任务书第六节）：
  A4；页边距 上/下/右 2.5cm，左 3.0cm；1.5 倍行距；页脚居中页码（小五宋体）
  一级标题（章）小 3 号黑体；二级（节）4 号黑体；三级（条）小 4 号黑体
  正文小 4 号宋体；数字与字母 Times New Roman；目录单独一页
用法：
  python tools/md2jw.py <md> <docx> [cover.json] [toc_pages.json]
"""
import json
import re
import sys
from pathlib import Path

import docx
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_TAB_ALIGNMENT, WD_TAB_LEADER
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

SONG = "宋体"
HEI = "黑体"
TNR = "Times New Roman"
MONO = "Consolas"

TEXT_W = 15.5          # 版心宽度 cm（21 - 3.0 - 2.5）
CODE_COLS = 96         # 代码块每行最大显示宽（CJK 记 2）

SIZE_CH = 15           # 章标题 小 3 号
SIZE_SEC = 14          # 节标题 4 号
SIZE_SUB = 12          # 条标题 小 4 号
SIZE_BODY = 12         # 正文 小 4 号
SIZE_TABLE = 10.5      # 表格 五号
SIZE_CAP = 10.5        # 图表题注 五号


# --------------------------------------------------------------------------- 基础工具
def set_run(run, cn=SONG, size=SIZE_BODY, bold=False, latin=TNR, color=None):
    run.font.name = latin
    run.font.size = Pt(size)
    run.font.bold = bold
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:eastAsia"), cn)
    rfonts.set(qn("w:ascii"), latin)
    rfonts.set(qn("w:hAnsi"), latin)
    if color:
        run.font.color.rgb = RGBColor.from_string(color)
    return run


def para(doc, align=WD_ALIGN_PARAGRAPH.JUSTIFY, first=0.0, before=0, after=0,
         line=1.5, keep=False):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.alignment = align
    pf.first_line_indent = Cm(first)
    pf.space_before = Pt(before)
    pf.space_after = Pt(after)
    pf.line_spacing = line
    if keep:
        pf.keep_with_next = True
    return p


def shade(cell, hexcolor):
    tcpr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), hexcolor)
    tcpr.append(shd)


def cell_margins(cell, left=90, right=90, top=30, bottom=30):
    tcpr = cell._tc.get_or_add_tcPr()
    mar = OxmlElement("w:tcMar")
    for tag, val in (("top", top), ("start", left), ("bottom", bottom), ("end", right)):
        node = OxmlElement(f"w:{tag}")
        node.set(qn("w:w"), str(val))
        node.set(qn("w:type"), "dxa")
        mar.append(node)
    tcpr.append(mar)


def inner_text_width(text):
    """CJK 记 2，其它记 1。"""
    return sum(2 if ord(ch) > 0x2E80 else 1 for ch in text)


def smart_quotes(text):
    """把成对的 ASCII 直引号转成中文弯引号。"""
    out = []
    open_q = True
    for ch in text:
        if ch == '"':
            out.append("“" if open_q else "”")
            open_q = not open_q
        else:
            out.append(ch)
    return "".join(out)


def add_inline(p, text, size=SIZE_BODY, cn=SONG, bold=False):
    """处理 `code` 与 **加粗** 两种行内标记。"""
    for token in re.split(r"(`[^`]+`|\*\*[^*]+\*\*)", smart_quotes(text)):
        if not token:
            continue
        if token.startswith("`") and token.endswith("`") and len(token) > 2:
            run = p.add_run(token[1:-1])
            set_run(run, MONO, size - 1.5, False, MONO)
            run.font.color.rgb = RGBColor.from_string("1F2328")
        elif token.startswith("**") and token.endswith("**"):
            run = p.add_run(token[2:-2])
            set_run(run, cn, size, True, TNR)
        else:
            run = p.add_run(token)
            set_run(run, cn, size, bold, TNR)


def heading(doc, text, level, page_break=False):
    sizes = {1: SIZE_CH, 2: SIZE_SEC, 3: SIZE_SUB}
    before = {1: 0, 2: 12, 3: 9}[level]
    after = {1: 16, 2: 8, 3: 6}[level]
    p = para(doc, WD_ALIGN_PARAGRAPH.LEFT, 0, before, after, 1.5, keep=True)
    if page_break:
        p.paragraph_format.page_break_before = True
    run = p.add_run(text)
    if text.strip().lower() == "abstract":
        set_run(run, TNR, SIZE_CH, True, TNR)
    else:
        set_run(run, HEI, sizes[level], False, TNR)
    # 大纲级别（章 1、节 2、条 3），便于 Word 导航与"更新目录"
    ppr = p._p.get_or_add_pPr()
    outline = OxmlElement("w:outlineLvl")
    outline.set(qn("w:val"), str(level - 1))
    ppr.append(outline)
    return p


def horizontal_line(p, size=6, color="000000"):
    ppr = p._p.get_or_add_pPr()
    pbdr = OxmlElement("w:pBdr")
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), str(size))
    bottom.set(qn("w:space"), "1")
    bottom.set(qn("w:color"), color)
    pbdr.append(bottom)
    ppr.append(pbdr)


# --------------------------------------------------------------------------- 表格 / 代码 / 图片
def set_table_borders(table, top=12, header=6, bottom=12):
    """三线表：顶线、表头下线、底线，无竖线。"""
    tbl = table._tbl
    tblPr = tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for tag, sz in (("top", top), ("bottom", bottom)):
        node = OxmlElement(f"w:{tag}")
        node.set(qn("w:val"), "single")
        node.set(qn("w:sz"), str(sz))
        node.set(qn("w:space"), "0")
        node.set(qn("w:color"), "000000")
        borders.append(node)
    for tag in ("left", "right", "insideV", "insideH"):
        node = OxmlElement(f"w:{tag}")
        node.set(qn("w:val"), "none")
        node.set(qn("w:sz"), "0")
        node.set(qn("w:space"), "0")
        node.set(qn("w:color"), "auto")
        borders.append(node)
    tblPr.append(borders)


def header_bottom_border(table, sz=6):
    for cell in table.rows[0].cells:
        tcpr = cell._tc.get_or_add_tcPr()
        borders = OxmlElement("w:tcBorders")
        node = OxmlElement("w:bottom")
        node.set(qn("w:val"), "single")
        node.set(qn("w:sz"), str(sz))
        node.set(qn("w:space"), "0")
        node.set(qn("w:color"), "000000")
        borders.append(node)
        tcpr.append(borders)


def table_block(doc, rows, caption=None):
    ncol = len(rows[0])
    lens = [max(inner_text_width(r[i]) for r in rows) for i in range(ncol)]
    weights = [(l + 2) ** 0.85 for l in lens]
    raw = [TEXT_W * w / sum(weights) for w in weights]
    widths = [min(max(w, 1.6), 9.0) for w in raw]
    scale = TEXT_W / sum(widths)
    widths = [w * scale for w in widths]

    if caption:
        cap = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 8, 3, 1.0, keep=True)
        add_inline(cap, caption, SIZE_CAP)

    table = doc.add_table(rows=len(rows), cols=ncol)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    set_table_borders(table)
    for ridx, row in enumerate(rows):
        tr = table.rows[ridx]
        trpr = tr._tr.get_or_add_trPr()
        trpr.append(OxmlElement("w:cantSplit"))
        for cidx, val in enumerate(row):
            cell = tr.cells[cidx]
            cell.width = Cm(widths[cidx])
            cell_margins(cell)
            p = cell.paragraphs[0]
            p.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.LEFT
            p.paragraph_format.line_spacing = 1.0
            p.paragraph_format.space_before = Pt(1)
            p.paragraph_format.space_after = Pt(1)
            add_inline(p, val, SIZE_TABLE, bold=(ridx == 0))
            # 小表整体不跨页：除最后一行外都 keep_with_next，避免只剩表头或表尾单独成页
            if ridx < len(rows) - 1 and len(rows) <= 6:
                p.paragraph_format.keep_with_next = True
            if ridx == 0:
                p.paragraph_format.keep_with_next = True
        if ridx == 0:
            # 表格跨页时重复表头（tblHeader 属于行属性，必须只加一次）
            trpr.append(OxmlElement("w:tblHeader"))
    header_bottom_border(table)
    for c in table.columns[0].cells:
        pass
    for row in table.rows:
        for cell in row.cells:
            cell.width = cell.width  # 触发 tcW 写入
    return table


def wrap_code(text, cols=CODE_COLS):
    out = []
    for line in text.split("\n"):
        while inner_text_width(line) > cols:
            acc, cut = 0, len(line)
            for i, ch in enumerate(line):
                acc += 2 if ord(ch) > 0x2E80 else 1
                if acc > cols:
                    cut = i
                    break
            out.append(line[:cut])
            line = "    " + line[cut:].lstrip()
        out.append(line)
    return out


def code_block(doc, code):
    lines = wrap_code(code.rstrip("\n"))
    table = doc.add_table(rows=len(lines), cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    tblPr = table._tbl.tblPr
    borders = OxmlElement("w:tblBorders")
    for tag in ("top", "left", "bottom", "right", "insideH", "insideV"):
        node = OxmlElement(f"w:{tag}")
        node.set(qn("w:val"), "none")
        node.set(qn("w:sz"), "0")
        node.set(qn("w:space"), "0")
        node.set(qn("w:color"), "auto")
        borders.append(node)
    tblPr.append(borders)
    for i, line in enumerate(lines):
        cell = table.rows[i].cells[0]
        cell.width = Cm(TEXT_W)
        shade(cell, "F7F8FA")
        cell_margins(cell, left=110, right=110, top=8, bottom=8)
        p = cell.paragraphs[0]
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run(line if line else " ")
        set_run(run, MONO, 8.5, False, MONO)
        trpr = table.rows[i]._tr.get_or_add_trPr()
        trpr.append(OxmlElement("w:cantSplit"))
    spacer = doc.add_paragraph()
    spacer.paragraph_format.space_after = Pt(0)
    spacer.paragraph_format.line_spacing = 0.6


def image_block(doc, path, caption):
    from PIL import Image

    w_px, h_px = Image.open(str(path)).size
    aspect = h_px / w_px
    width_cm = TEXT_W - 0.4
    if aspect > 0.8:  # 偏竖的图（顺序图、活动图）不要撑满整行
        width_cm = min(width_cm, 12.5)
    if width_cm * aspect > 18.5:  # 再高的图按高度封顶
        width_cm = 18.5 / aspect
    p = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 8, 2, 1.0, keep=True)
    run = p.add_run()
    run.add_picture(str(path), width=Cm(width_cm))
    cap = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 2, 8, 1.0)
    add_inline(cap, caption, SIZE_CAP)


# --------------------------------------------------------------------------- 解析
def parse(md_text):
    blocks, buf = [], []
    state = {"code": False, "table": False, "code_buf": [], "table_buf": []}

    def flush_para():
        if buf:
            blocks.append(("p", "".join(buf).strip()))
            buf.clear()

    for raw in md_text.split("\n"):
        line = raw.rstrip()
        if line.startswith("```"):
            if state["code"]:
                blocks.append(("code", "\n".join(state["code_buf"])))
                state["code_buf"] = []
                state["code"] = False
            else:
                flush_para()
                state["code"] = True
            continue
        if state["code"]:
            state["code_buf"].append(raw)
            continue
        if line.startswith("|"):
            flush_para()
            cells = [c.strip() for c in line.strip().strip("|").split("|")]
            if all(re.fullmatch(r":?-{2,}:?", c) for c in cells if c):
                continue
            state["table_buf"].append(cells)
            state["table"] = True
            continue
        if state["table"]:
            blocks.append(("table", state["table_buf"]))
            state["table_buf"] = []
            state["table"] = False
        if not line.strip():
            flush_para()
            continue
        m = re.match(r"^(#{1,3})\s+(.*)$", line)
        if m:
            flush_para()
            blocks.append((f"h{len(m.group(1))}", m.group(2).strip()))
            continue
        m = re.match(r"^!\[(.*?)\]\((.*?)\)\s*$", line)
        if m:
            flush_para()
            blocks.append(("img", (m.group(2), m.group(1))))
            continue
        if re.match(r"^表\s*\d+-\d+", line):
            flush_para()
            blocks.append(("tcap", line.strip()))
            continue
        if line.startswith("- ") or line.startswith("* "):
            flush_para()
            blocks.append(("li", line[2:].strip()))
            continue
        m = re.match(r"^(\d+)[.、)]\s+", line)
        if m:
            flush_para()
            blocks.append(("li", line))
            continue
        buf.append(line)
    flush_para()
    if state["table"]:
        blocks.append(("table", state["table_buf"]))
    return blocks


# --------------------------------------------------------------------------- 结构件
def cover(doc, meta):
    for _ in range(1):
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.0
    p = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 36, 24, 1.0)
    add_inline(p, "广东白云学院", 22, HEI)
    p = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 0, 6, 1.0)
    add_inline(p, "《 Java Web开发项目设计》", 22, HEI)
    p = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 0, 48, 1.0)
    add_inline(p, "课程设计报告", 30, HEI)

    rows = [("项目名称", meta.get("title", "")), ("专业班级", meta.get("klass", "")),
            ("学    号", meta.get("sid", "")), ("姓    名", meta.get("name", "")),
            ("指导教师", meta.get("teacher", "")), ("完成时间", meta.get("date", ""))]
    for label, value in rows:
        p = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 16, 0, 1.0)
        p.paragraph_format.tab_stops.add_tab_stop(Cm(4.2))
        p.paragraph_format.tab_stops.add_tab_stop(Cm(11.4), WD_TAB_ALIGNMENT.LEFT,
                                                 WD_TAB_LEADER.LINES)
        run = p.add_run(f"{label}：")
        set_run(run, HEI, 14, False, HEI)
        run = p.add_run("\t")
        set_run(run, SONG, 14)
        if value:
            run = p.add_run(value)
            set_run(run, SONG, 14)
        else:
            run = p.add_run("\t")
            set_run(run, SONG, 14)


def toc_page(doc, entries, pages):
    p = para(doc, WD_ALIGN_PARAGRAPH.CENTER, 0, 0, 18, 1.5)
    add_inline(p, "目　　录", 16, HEI)
    for level, text in entries:
        page = pages.get(text, "")
        p = para(doc, WD_ALIGN_PARAGRAPH.LEFT, 0, 0, 0, 1.0)
        p.paragraph_format.tab_stops.add_tab_stop(Cm(TEXT_W), WD_TAB_ALIGNMENT.RIGHT,
                                                 WD_TAB_LEADER.DOTS)
        if level == 2:
            p.paragraph_format.left_indent = Cm(0.74)
        run = p.add_run(text)
        set_run(run, SONG, SIZE_BODY, level == 1)
        run = p.add_run("\t")
        set_run(run, SONG, SIZE_BODY)
        run = p.add_run(str(page))
        set_run(run, SONG, SIZE_BODY)


def footer_page_numbers(section, start_at=1):
    footer = section.footer
    footer.is_linked_to_previous = False
    p = footer.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    set_run(run, SONG, 9, False, TNR)
    fld = OxmlElement("w:fldSimple")
    fld.set(qn("w:instr"), "PAGE")
    r = OxmlElement("w:r")
    rpr = OxmlElement("w:rPr")
    rfonts = OxmlElement("w:rFonts")
    rfonts.set(qn("w:ascii"), TNR)
    rfonts.set(qn("w:hAnsi"), TNR)
    rfonts.set(qn("w:eastAsia"), SONG)
    rpr.append(rfonts)
    sz = OxmlElement("w:sz")
    sz.set(qn("w:val"), "18")
    rpr.append(sz)
    szcs = OxmlElement("w:szCs")
    szcs.set(qn("w:val"), "18")
    rpr.append(szcs)
    r.append(rpr)
    t = OxmlElement("w:t")
    t.text = "1"
    r.append(t)
    fld.append(r)
    p._p.append(fld)
    sectPr = section._sectPr
    pg = OxmlElement("w:pgNumType")
    pg.set(qn("w:start"), str(start_at))
    sectPr.append(pg)


def collect_toc(blocks):
    entries = []
    for kind, val in blocks:
        if kind == "h1":
            entries.append((1, val))
        elif kind == "h2":
            entries.append((2, val))
    return entries


def build(md_path, out_path, cover_meta, toc_pages):
    md_text = Path(md_path).read_text(encoding="utf-8")
    blocks = parse(md_text)
    doc = docx.Document()

    sec = doc.sections[0]
    sec.page_width, sec.page_height = Cm(21), Cm(29.7)
    sec.top_margin = Cm(2.5)
    sec.bottom_margin = Cm(2.5)
    sec.left_margin = Cm(3.0)
    sec.right_margin = Cm(2.5)

    style = doc.styles["Normal"]
    style.font.name = TNR
    style.font.size = Pt(SIZE_BODY)
    style.element.rPr.rFonts.set(qn("w:eastAsia"), SONG)

    # 封面
    cover_meta = cover_meta or {}
    cover(doc, cover_meta)

    # 目录（单独一页）
    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)
    toc_page(doc, collect_toc(blocks), toc_pages)

    # 正文（新起一节，页码从 1 开始）
    body = doc.add_section(WD_SECTION.NEW_PAGE)
    body.top_margin = Cm(2.5)
    body.bottom_margin = Cm(2.5)
    body.left_margin = Cm(3.0)
    body.right_margin = Cm(2.5)
    footer_page_numbers(body, 1)

    first_chapter = True
    pending_caption = None
    for kind, val in blocks:
        if kind == "h1":
            # 参考文献紧随正文，不另起一页，避免正文末页只剩几行
            heading(doc, val, 1, page_break=not first_chapter and not val.startswith("参考文献"))
            first_chapter = False
        elif kind == "h2":
            heading(doc, val, 2)
        elif kind == "h3":
            heading(doc, val, 3)
        elif kind == "p":
            # 含行内代码或为参考文献条目（以 [ 开头）的段落左对齐，避免两端对齐把长串拉开
            if "`" in val or val.startswith("["):
                align = WD_ALIGN_PARAGRAPH.LEFT
            else:
                align = WD_ALIGN_PARAGRAPH.JUSTIFY
            p = para(doc, align, 0.74, 0, 3, 1.5)
            add_inline(p, val, SIZE_BODY)
        elif kind == "li":
            p = para(doc, WD_ALIGN_PARAGRAPH.JUSTIFY, 0, 0, 3, 1.5)
            p.paragraph_format.left_indent = Cm(0.74)
            p.paragraph_format.first_line_indent = Cm(-0.37)
            body_text = val if re.match(r"^\d", val) else f"• {val}"
            add_inline(p, body_text, SIZE_BODY)
        elif kind == "tcap":
            pending_caption = val
        elif kind == "table":
            table_block(doc, val, pending_caption)
            pending_caption = None
            spacer = doc.add_paragraph()
            spacer.paragraph_format.space_after = Pt(0)
            spacer.paragraph_format.line_spacing = 0.8
        elif kind == "code":
            code_block(doc, val)
        elif kind == "img":
            path, caption = val
            img_path = Path(md_path).parent / path
            if not img_path.exists():
                img_path = Path(md_path).parent.parent / path
            image_block(doc, img_path, caption)

    # 删除正文末尾多余空段
    body_el = doc.element.body
    for p in list(body_el.findall(qn("w:p")))[-1:]:
        pass

    doc.save(out_path)
    toc_entries = collect_toc(blocks)
    entries_path = Path(out_path).parent / "_toc_entries.json"
    entries_path.write_text(json.dumps(toc_entries, ensure_ascii=False, indent=2), encoding="utf-8")
    print("saved", out_path, "blocks", len(blocks), "toc", len(toc_entries))


def main():
    md, out = sys.argv[1], sys.argv[2]
    cover_path = Path(sys.argv[3]) if len(sys.argv) > 3 else None
    pages_path = Path(sys.argv[4]) if len(sys.argv) > 4 else None
    cover_meta = json.loads(cover_path.read_text(encoding="utf-8-sig")) if cover_path else {}
    pages = json.loads(pages_path.read_text(encoding="utf-8-sig")) if pages_path else {}
    build(md, out, cover_meta, pages)


if __name__ == "__main__":
    main()
