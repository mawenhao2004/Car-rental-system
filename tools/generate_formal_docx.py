from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.text import WD_PARAGRAPH_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt


ROOT = Path(__file__).resolve().parents[1]
SOURCE_MD = ROOT / "docs" / "304-car-rental-system-report.md"
TARGET_DOCX = ROOT / "docs" / "304-car-rental-system-report-formal.docx"


def set_run_font(run, name, size=None, bold=None, italic=None):
    run.font.name = name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), name)
    if size is not None:
        run.font.size = Pt(size)
    if bold is not None:
        run.bold = bold
    if italic is not None:
        run.italic = italic


def add_page_number(paragraph):
    paragraph.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    run = paragraph.add_run("第 ")
    set_run_font(run, "SimSun", 10.5)

    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    run._r.append(fld_begin)

    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = "PAGE"
    run._r.append(instr)

    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    run._r.append(fld_sep)

    run2 = paragraph.add_run("1")
    set_run_font(run2, "SimSun", 10.5)

    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run2._r.append(fld_end)

    run3 = paragraph.add_run(" 页")
    set_run_font(run3, "SimSun", 10.5)


def add_toc(paragraph):
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    run._r.append(fld_begin)

    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = 'TOC \\o "1-3" \\h \\z \\u'
    run._r.append(instr)

    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    run._r.append(fld_sep)

    note = paragraph.add_run("更新目录：在 Word 中右键目录并选择“更新域”。")
    set_run_font(note, "SimSun", 11, italic=True)

    fld_end_run = paragraph.add_run()
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    fld_end_run._r.append(fld_end)


def configure_section(section):
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(3.0)
    section.right_margin = Cm(2.5)


def build_cover(doc):
    p = doc.add_paragraph()
    p.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    p.space_after = Pt(24)
    run = p.add_run("课程设计系统说明书")
    set_run_font(run, "Microsoft YaHei", 22, bold=True)

    p = doc.add_paragraph()
    p.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    p.space_after = Pt(40)
    run = p.add_run("叁零肆租车系统（304 Car Rental）")
    set_run_font(run, "Microsoft YaHei", 20, bold=True)

    cover_items = [
        ("项目名称", "叁零肆租车系统（304 Car Rental）"),
        ("项目类型", "前后端分离三端租车管理系统"),
        ("技术栈", "Vue3、Element Plus、Spring Boot、MySQL、Apache POI"),
        ("说明", "本文件为课程设计/项目答辩使用的正式版系统说明书"),
    ]

    for label, value in cover_items:
        p = doc.add_paragraph()
        p.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
        run = p.add_run(f"{label}：{value}")
        set_run_font(run, "SimSun", 14)

    p = doc.add_paragraph()
    p.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    p.space_before = Pt(80)
    run = p.add_run("2026 年 4 月")
    set_run_font(run, "SimSun", 14)


def build_toc_page(doc):
    section = doc.add_section(WD_SECTION.NEW_PAGE)
    configure_section(section)

    p = doc.add_paragraph()
    p.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
    run = p.add_run("目录")
    set_run_font(run, "Microsoft YaHei", 18, bold=True)

    p = doc.add_paragraph()
    add_toc(p)


def add_markdown_content(doc, markdown_text):
    section = doc.add_section(WD_SECTION.NEW_PAGE)
    configure_section(section)

    in_code = False
    first_title_skipped = False

    for raw_line in markdown_text.splitlines():
        line = raw_line.rstrip()

        if line.startswith("```"):
            in_code = not in_code
            if not in_code:
                doc.add_paragraph("")
            continue

        if in_code:
            p = doc.add_paragraph()
            run = p.add_run(line)
            set_run_font(run, "Consolas", 9)
            continue

        if not line.strip():
            doc.add_paragraph("")
            continue

        if line.startswith("# "):
            if not first_title_skipped:
                first_title_skipped = True
                continue
            p = doc.add_paragraph()
            p.alignment = WD_PARAGRAPH_ALIGNMENT.CENTER
            run = p.add_run(line[2:].strip())
            set_run_font(run, "Microsoft YaHei", 18, bold=True)
            continue

        if line.startswith("## "):
            doc.add_heading(line[3:].strip(), level=1)
            continue

        if line.startswith("### "):
            doc.add_heading(line[4:].strip(), level=2)
            continue

        if line.startswith("#### "):
            doc.add_heading(line[5:].strip(), level=3)
            continue

        if line.startswith("- "):
            p = doc.add_paragraph(style="List Bullet")
            run = p.add_run(line[2:].strip())
            set_run_font(run, "SimSun", 12)
            continue

        if ". " in line:
            prefix, rest = line.split(". ", 1)
            if prefix.isdigit():
                p = doc.add_paragraph(style="List Number")
                run = p.add_run(rest.strip())
                set_run_font(run, "SimSun", 12)
                continue

        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0.74)
        p.paragraph_format.line_spacing = 1.5
        run = p.add_run(line)
        set_run_font(run, "SimSun", 12)


def main():
    markdown_text = SOURCE_MD.read_text(encoding="utf-8")

    doc = Document()
    configure_section(doc.sections[0])

    normal = doc.styles["Normal"]
    normal.font.name = "SimSun"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "SimSun")
    normal.font.size = Pt(12)

    for style_name in ["Title", "Heading 1", "Heading 2", "Heading 3"]:
        style = doc.styles[style_name]
        style.font.name = "Microsoft YaHei"
        style._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")

    build_cover(doc)
    build_toc_page(doc)
    add_markdown_content(doc, markdown_text)

    for section in doc.sections:
        footer = section.footer.paragraphs[0]
        add_page_number(footer)

    TARGET_DOCX.parent.mkdir(parents=True, exist_ok=True)
    doc.save(TARGET_DOCX)
    print(TARGET_DOCX)


if __name__ == "__main__":
    main()
