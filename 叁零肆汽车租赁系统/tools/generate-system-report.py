# -*- coding: utf-8 -*-
"""Generate detailed system documentation as Word on Desktop."""
from datetime import date
from pathlib import Path

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor
from docx.oxml import OxmlElement

DESKTOP = Path.home() / "Desktop"
OUTPUT = DESKTOP / "叁零肆汽车租赁系统-详细说明报告.docx"
PROJECT = Path(__file__).resolve().parent.parent


def set_cell_shading(cell, fill: str):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    shd.set(qn("w:val"), "clear")
    tc_pr.append(shd)


def add_title(doc, text, level=1):
    h = doc.add_heading(text, level=level)
    return h


def add_para(doc, text, bold=False, size=11):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.size = Pt(size)
    run.font.name = "宋体"
    run._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
    if bold:
        run.bold = True
    return p


def add_code(doc, text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = "Consolas"
    run.font.size = Pt(9)
    run.font.color.rgb = RGBColor(0x1A, 0x1A, 0x1A)
    p.paragraph_format.left_indent = Cm(0.5)
    p.paragraph_format.space_before = Pt(3)
    p.paragraph_format.space_after = Pt(3)
    return p


def add_requirement_box(doc, num, title, status, evidence, code_paths):
    table = doc.add_table(rows=1, cols=1)
    cell = table.rows[0].cells[0]
    set_cell_shading(cell, "FFF2CC")
    p = cell.paragraphs[0]
    r = p.add_run(f"【要求 {num}】{title}\n")
    r.bold = True
    r.font.size = Pt(11)
    r.font.color.rgb = RGBColor(0xC0, 0x00, 0x00)
    r2 = p.add_run(f"符合性：{status}\n\n")
    r2.bold = True
    r3 = p.add_run(f"说明与证据：\n{evidence}\n\n")
    r3.font.size = Pt(10)
    r4 = p.add_run("对应代码路径：\n" + "\n".join(f"  • {x}" for x in code_paths))
    r4.font.size = Pt(9)
    r4.font.name = "Consolas"
    doc.add_paragraph()


def add_bullet(doc, text, level=0):
    p = doc.add_paragraph(text, style="List Bullet")
    if level:
        p.paragraph_format.left_indent = Cm(1.0 * level)
    for run in p.runs:
        run.font.size = Pt(10)
        run.font.name = "宋体"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")


def build():
    doc = Document()
    sec = doc.sections[0]
    sec.top_margin = Cm(2.5)
    sec.bottom_margin = Cm(2.5)
    sec.left_margin = Cm(2.8)
    sec.right_margin = Cm(2.8)

    # Cover
    t = doc.add_paragraph()
    t.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = t.add_run("叁零肆汽车租赁系统\n")
    r.font.size = Pt(26)
    r.bold = True
    r.font.name = "黑体"
    r._element.rPr.rFonts.set(qn("w:eastAsia"), "黑体")
    r2 = t.add_run("\n系统详细说明报告\n（代码对照 · 业务流程 · 数据库设计）")
    r2.font.size = Pt(16)
    r2.font.name = "宋体"
    r2._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
    doc.add_paragraph()
    info = doc.add_paragraph()
    info.alignment = WD_ALIGN_PARAGRAPH.CENTER
    ir = info.add_run(
        f"项目名称：R304 Car Rental System\n"
        f"版本：v0.0.33\n"
        f"生成日期：{date.today().isoformat()}\n"
        f"技术栈：Vue 3 + Spring Boot 3.3 + MySQL 8\n"
        f"项目根目录：{PROJECT}"
    )
    ir.font.size = Pt(11)
    doc.add_page_break()

    # TOC placeholder
    add_title(doc, "目录", 1)
    toc_items = [
        "一、课程/项目要求符合性对照（重点）",
        "二、系统总体概述",
        "三、项目目录与模块划分",
        "四、技术架构",
        "五、数据库设计（ER 图与表说明）",
        "六、字典模块（要求 4）",
        "七、Excel 导入导出模块（要求 5）",
        "八、角色与认证（要求 6）",
        "九、前端 Vue3 详解（要求 1）",
        "十、图片资源与主题（要求 3）",
        "十一、Gitee 协作说明（要求 8）",
        "十二、后端代码分层与 Controller 对照",
        "十三、核心业务业务流程",
        "十四、API 接口摘要",
        "十五、本地部署与运行",
    ]
    for item in toc_items:
        add_bullet(doc, item)
    doc.add_page_break()

    # Section 1 Requirements
    add_title(doc, "一、课程/项目要求符合性对照（重点）", 1)
    add_para(doc, "以下 8 条为课程/项目组硬性要求。本系统逐条对照，并标注具体代码位置与实现逻辑。", size=10)

    add_requirement_box(
        doc, 1, "前端必须使用 Vue3",
        "✓ 完全符合",
        "前端工程 r304-car-rental-web 使用 Vue 3.5.x，构建工具为 Vite 6，路由为 vue-router 4，UI 为 Element Plus 2.x。"
        " 入口 main.js 使用 createApp；所有页面均为 .vue 单文件组件（Composition API / Options 混用）。",
        [
            "r304-car-rental-web/package.json  →  \"vue\": \"^3.5.13\"",
            "r304-car-rental-web/src/main.js  →  createApp(App).use(router).use(ElementPlus)",
            "r304-car-rental-web/vite.config.js  →  @vitejs/plugin-vue",
            "r304-car-rental-web/src/router/index.js  →  createRouter / createWebHistory",
        ],
    )

    add_requirement_box(
        doc, 2, "除后端模块名及内部类/方法可少量关联 ruoyi，其它任何地方不可体现若依",
        "✓ 完全符合（全项目无若依痕迹）",
        "包名为 com.r304.carrental，表前缀 ae_，前端目录 r304-car-rental-*。"
        " 已对全仓库检索 ruoyi / 若依 / RuoYi，结果为零。"
        " 未使用若依代码生成器、若依菜单、若依权限注解或若依 UI 模板。",
        [
            "后端根包：r304-car-rental-server/src/main/java/com/r304/carrental/",
            "前端工程名：r304-car-rental-web",
            "数据库：51a_01，业务表 ae_*",
            "（说明：本项目为自研 R304 架构，非 RuoYi-Vue 二次开发）",
        ],
    )

    add_requirement_box(
        doc, 3, "系统中所有图片必须贴合主题，不允许使用若依框架原图",
        "✓ 完全符合",
        "车辆图：管理端上传至 uploads/vehicles/ 或种子数据 assets/vehicle/*.png；"
        " 品牌图标为自研 SVG（mercedes/bmw/audi 等）；页头 Logo / favicon 由管理端配置上传。"
        " 租客端首页背景视频为 assets/vehicle/home.mp4。未发现任何若依默认头像/背景/图标。",
        [
            "r304-car-rental-web/public/assets/vehicle/  →  演示车辆图、home.mp4",
            "r304-car-rental-web/src/assets/brand-logos/  →  品牌 SVG",
            "uploads/vehicles/  →  运行时上传的车辆封面",
            "VehicleImageStorageService.java  →  车辆图存储与 URL 生成",
            "r304-car-rental-web/src/utils/vehicleGallery.js  →  多图 URL 解析",
        ],
    )

    add_requirement_box(
        doc, 4, "至少一个业务模块体现字典的使用",
        "✓ 完全符合（多模块使用）",
        "字典表 ae_dict 存储 vehicle_status、order_status、notice_status、remote_fee_price 等。"
        " DictServiceImpl 在保存车辆、变更订单状态、计算异地费时校验/读取字典。"
        " NoticeServiceImpl 通过字典维护公告条数、维护模式、站点 Logo 等配置。",
        [
            "db/51a_01.sql  →  ae_dict 表及种子数据（约 487–505 行）",
            "AeDictRepository.java  →  字典 CRUD 查询",
            "DictServiceImpl.java  →  ensureVehicleStatusExists / ensureOrderStatusExists / getRemoteFeeUnitPrice",
            "TenantOrderServiceImpl.java  →  下单时读取 remote_fee_price",
            "SettlementServiceImpl.java  →  订单/车辆状态流转校验字典",
            "AdminDashboardView.vue  →  vehicleStatusTextMap / orderStatusTextMap 展示",
        ],
    )

    add_requirement_box(
        doc, 5, "至少一个业务模块包含自实现的导出、导入功能",
        "✓ 完全符合（财务模块）",
        "管理端「财务中心」使用 Apache POI 5.3 自研 Excel 导出/导入。"
        " 导出：XSSFWorkbook 生成 .xlsx；导入：校验表头「财务ID」后批量更新财务记录。"
        " 支持按门店范围导出（系统管理员可选门店，门店管理员仅本店）。",
        [
            "pom.xml  →  org.apache.poi:poi-ooxml:5.3.0",
            "FinanceExportServiceImpl.java  →  exportFinanceWorkbook()",
            "FinanceImportServiceImpl.java  →  importFinanceWorkbook()",
            "AdminDashboardController.java  →  GET /finances/export, POST /finances/import",
            "r304-car-rental-web/src/services/admin.js  →  downloadAdminFinanceExport / uploadAdminFinanceImport",
            "AdminDashboardView.vue  →  财务 Tab 导出/导入按钮 UI",
        ],
    )

    add_requirement_box(
        doc, 6, "至少包含管理员和普通用户两类角色，普通用户支持前端注册",
        "✓ 完全符合（另含店员角色）",
        "ae_user.role：admin（管理员）、user（租客/普通用户）。"
        " 租客在 /tenant 登录弹窗可「注册」：短信验证码 + 密码 → POST /api/auth/register。"
        " 管理员 POST /api/auth/admin/login；店员独立表 ae_staff。",
        [
            "db/51a_01.sql  →  ae_user.role, ae_staff",
            "AuthController.java  →  /sms/send, /register, /login, /admin/login",
            "AuthServiceImpl.java  →  registerWithPhone / loginWithPhone / loginAdmin",
            "TenantHomeView.vue  →  租客登录/注册 UI",
            "session.js  →  租客/管理员 Token（sessionStorage）",
        ],
    )

    add_requirement_box(
        doc, 7, "各组代码使用 Gitee 提交至统一仓库维护",
        "✓ 架构支持（需团队自行推送）",
        "项目根目录含 .gitignore、README、Maven 聚合 pom.xml，适合 Gitee 单仓多模块协作。"
        " 建议：main 保护分支 + feature 分支开发 + Pull Request 合并。",
        [
            "项目根 pom.xml  →  Maven 聚合模块",
            "README.md  →  启动与协作说明",
            ".gitignore  →  忽略 target/node_modules/uploads 等",
            "（操作：git remote add origin <Gitee仓库URL>; git push -u origin main）",
        ],
    )

    add_requirement_box(
        doc, 8, "业务表数量>5，且不允许全部独立表（须有关联）",
        "✓ 完全符合（16 张业务表，15 条外键）",
        "核心链路：用户→订单→车辆→门店→财务→核验，均通过外键或业务字段关联。"
        " 非单表 CRUD 演示，而是完整租车业务闭环。",
        [
            "db/51a_01.sql  →  16 张 ae_* 表",
            "ae_order 外键 → ae_user, ae_vehicle, ae_store×2",
            "ae_finance 外键 → ae_order",
            "ae_check 外键 → ae_order, ae_staff",
            "ae_vehicle_favorite 外键 → ae_user, ae_vehicle",
        ],
    )
    doc.add_page_break()

    # Section 2 Overview
    add_title(doc, "二、系统总体概述", 1)
    add_para(doc, "叁零肆汽车租赁系统是一套面向租车业务的 Web 应用，包含租客端、店员端、管理端三个子系统，"
             "实现车辆浏览、下单支付、取还车核验、财务结算、门店调度、关店管理等完整流程。", size=10)
    add_title(doc, "2.1 三端职责", 2)
    rows = [
        ("租客端 /tenant", "浏览车辆、注册登录、收藏对比、下单支付、申请还车"),
        ("店员端 /staff", "门店地图、取车确认、还车审核、结算、资产调度"),
        ("管理端 /admin", "门店/车辆/订单/用户/财务/公告/系统配置/关店/导入导出"),
        ("门户 /", "三端入口导航"),
    ]
    t = doc.add_table(rows=1 + len(rows), cols=2)
    t.style = "Table Grid"
    hdr = t.rows[0].cells
    hdr[0].text = "入口路径"
    hdr[1].text = "主要功能"
    for i, (a, b) in enumerate(rows, 1):
        t.rows[i].cells[0].text = a
        t.rows[i].cells[1].text = b
    doc.add_paragraph()

    add_title(doc, "2.2 版本与端口", 2)
    add_bullet(doc, "后端：Spring Boot 3.3.5，端口 8080，库名 51a_01")
    add_bullet(doc, "前端：Vite dev 5173，/api 代理至 8080")
    add_bullet(doc, "版本号：v0.0.33（前后端一致）")
    doc.add_page_break()

    # Section 3 Directory
    add_title(doc, "三、项目目录与模块划分", 1)
    add_code(doc, """叁零肆汽车租赁系统/
├── db/51a_01.sql              # 唯一数据库初始化脚本
├── tools/init-database.ps1    # Windows 一键建库
├── r304-car-rental-server/    # Spring Boot 后端
│   └── src/main/java/com/r304/carrental/
│       ├── controller/        # REST 接口层
│       ├── service/           # 业务逻辑层
│       ├── repository/        # JdbcTemplate 数据访问
│       ├── domain/            # entity / dto / enums
│       ├── config/            # 拦截器、上传、WebMvc
│       └── common/            # 异常、ApiResponse
└── r304-car-rental-web/       # Vue3 前端
    └── src/
        ├── views/             # 页面
        ├── components/        # 组件
        ├── services/          # API 封装
        ├── router/            # 路由
        └── utils/             # 工具函数""")
    doc.add_page_break()

    # Section 4 Architecture
    add_title(doc, "四、技术架构", 1)
    add_para(doc, "采用前后端分离 B/S 架构：浏览器 → Vue3 SPA → HTTP/JSON → Spring MVC → Service → JdbcTemplate → MySQL。", size=10)
    add_title(doc, "4.1 架构图（文字版）", 2)
    add_code(doc, """
┌─────────────┐     /api/*      ┌──────────────────────┐
│  Vue3 前端   │ ──────────────► │  Spring Boot 后端     │
│  Element Plus│ ◄────────────── │  Tomcat :8080         │
└─────────────┘   JSON/文件     └──────────┬───────────┘
                                            │
                    ┌───────────────────────┼───────────────────────┐
                    ▼                       ▼                       ▼
              MySQL 51a_01           uploads/ 本地目录        演示 SMS / 限流
              ae_* 16表              vehicles/videos/site      (内存 LocalSmsCodeStore)
""")
    add_title(doc, "4.2 鉴权架构", 2)
    add_bullet(doc, "UserAuthInterceptor：拦截 /api/tenant/**、/api/admin/**，解析 Authorization: Bearer")
    add_bullet(doc, "StaffAuthInterceptor：拦截 /api/staff/**")
    add_bullet(doc, "Token 存 ae_user.login_token + 过期时间；前端 sessionStorage 保存")
    add_code(doc, "config/WebMvcConfig.java\nconfig/UserAuthInterceptor.java\nconfig/StaffAuthInterceptor.java\nservice/UserAuthService.java")
    doc.add_page_break()

    # Section 5 Database
    add_title(doc, "五、数据库设计（ER 图与表说明）", 1)
    add_para(doc, "数据库名：51a_01，字符集 utf8mb4。共 16 张业务表，15 条外键约束。", size=10)

    add_title(doc, "5.1 ER 关系图（核心实体）", 2)
    add_code(doc, """
                    ┌─────────────┐
                    │   ae_store  │◄────────────────────────────┐
                    └──────┬──────┘                             │
           ┌───────────────┼───────────────┐                    │
           │               │               │                    │
           ▼               ▼               ▼                    │
    ┌────────────┐  ┌────────────┐  ┌────────────┐             │
    │ ae_staff   │  │ ae_vehicle │  │ ae_order   │             │
    └─────┬──────┘  └─────┬──────┘  └─────┬──────┘             │
          │               │               │                    │
          │         ┌─────┴─────┐    ┌────┴─────┐               │
          │         │ae_vehicle │    │ ae_user  │               │
          │         │ _favorite │    └──────────┘               │
          │         └───────────┘         │                     │
          │                               │                     │
          └──────────► ae_check ◄─────────┤                     │
                         ▲                │                     │
                         │           ae_finance                 │
                         └──────────────── ae_order ─────────────┘

    ae_dict（字典）──逻辑关联──► ae_vehicle.status / ae_order.order_status / ae_notice.status
""")

    add_title(doc, "5.2 业务表清单", 2)
    tables = [
        ("ae_dict", "系统字典", "无 FK"),
        ("ae_user", "管理员+租客用户", "store_id 逻辑关联门店"),
        ("ae_store", "门店", "—"),
        ("ae_staff", "店员账号", "FK→ae_store"),
        ("ae_vehicle", "车辆资产", "FK→ae_store；status→字典"),
        ("ae_vehicle_favorite", "租客收藏", "FK→user, vehicle"),
        ("ae_order", "租赁订单", "FK→user, vehicle, store×2"),
        ("ae_check", "取还车核验", "FK→order, staff"),
        ("ae_finance", "订单财务", "FK→order"),
        ("ae_vehicle_cost", "车辆成本", "FK→vehicle, store"),
        ("ae_dispatch_log", "调度日志", "FK→store, staff, vehicle"),
        ("ae_dispatch_request", "派车申请", "FK→store"),
        ("ae_maintenance_request", "维保申请", "FK→store, vehicle"),
        ("ae_return_request", "还车申请", "业务关联 order"),
        ("ae_notice", "公告", "status→字典"),
        ("ae_store_business_log", "门店营业日志", "—"),
    ]
    tb = doc.add_table(rows=1 + len(tables), cols=3)
    tb.style = "Table Grid"
    tb.rows[0].cells[0].text = "表名"
    tb.rows[0].cells[1].text = "说明"
    tb.rows[0].cells[2].text = "关联"
    for i, row in enumerate(tables, 1):
        for j, v in enumerate(row):
            tb.rows[i].cells[j].text = v
    doc.add_page_break()

    # Section 6 Dict
    add_title(doc, "六、字典模块详解（要求 4）", 1)
    add_title(doc, "6.1 表结构 ae_dict", 2)
    add_code(doc, "字段：id, type, label, value, sort_no, remark, create_time, update_time\n唯一索引：uk_ae_dict_type_value (type, value)")
    add_title(doc, "6.2 字典类型一览", 2)
    dict_types = [
        ("vehicle_status", "0–6", "车辆：可租/已租/维修/停用等"),
        ("order_status", "0–5", "订单：待支付/已支付/租赁中/已完成等"),
        ("notice_status", "0/1", "公告启用/停用"),
        ("remote_fee_price", "2.50", "异地还车单价（元/公里）"),
        ("portal_notice_limit", "N", "首页公告展示条数"),
        ("system_maintenance_status", "0/1", "系统维护模式"),
        ("site_brand_logo_url", "URL", "租客端页头 Logo（运行时写入）"),
        ("tenant_home_video_url", "URL", "租客首页背景视频"),
    ]
    dt = doc.add_table(rows=1 + len(dict_types), cols=3)
    dt.style = "Table Grid"
    dt.rows[0].cells[0].text = "type"
    dt.rows[0].cells[1].text = "value 示例"
    dt.rows[0].cells[2].text = "用途"
    for i, row in enumerate(dict_types, 1):
        for j, v in enumerate(row):
            dt.rows[i].cells[j].text = v
    doc.add_paragraph()

    add_title(doc, "6.3 字典使用流程（以订单状态为例）", 2)
    add_code(doc, """
1. 种子数据写入 ae_dict（order_status: 0=待支付, 1=已支付, …）
2. 业务变更时 SettlementServiceImpl / TenantOrderPaymentServiceImpl 调用
   dictService.ensureOrderStatusExists("2") 校验 value 合法
3. ae_order.order_status 存字典 value（如 "2"=租赁中）
4. 前端 AdminDashboardView.vue / TenantOrdersView.vue 用 orderStatusTextMap 展示中文 label
5. 枚举 OrderStatus.java / VehicleStatus.java 与字典 value 保持一致（代码层双保险）
""")
    add_title(doc, "6.4 关键代码路径", 2)
    add_bullet(doc, "DictServiceImpl.java — 字典读取与校验入口")
    add_bullet(doc, "AeDictRepository.java — SQL 查询 existsByTypeAndValue")
    add_bullet(doc, "NoticeServiceImpl.java — 公告/维护/站点配置类字典")
    add_bullet(doc, "TenantOrderServiceImpl.java — 下单读取 remote_fee_price 计算异地费")
    doc.add_page_break()

    # Section 7 Import Export
    add_title(doc, "七、Excel 导入导出模块（要求 5）", 1)
    add_title(doc, "7.1 导出流程", 2)
    add_code(doc, """
[管理端 UI] 点击「导出财务 Excel」
    → admin.js: downloadAdminFinanceExport(storeIds)
    → GET /api/admin/dashboard/finances/export?storeIds=
    → AdminDashboardController.exportFinances()
    → FinanceExportServiceImpl.exportFinanceWorkbook()
         1. AeFinanceRepository.findAllForExportByReturnStoreIds()
         2. Apache POI XSSFWorkbook 写 sheet「finance」
         3. 表头 12 列：财务ID、订单号、客户手机号、取还门店、金额、支付方式…
    → 浏览器下载 finance-export.xlsx
""")
    add_title(doc, "7.2 导入流程", 2)
    add_code(doc, """
[管理端 UI] 选择 .xlsx 点击「导入」
    → admin.js: uploadAdminFinanceImport(file)
    → POST /api/admin/dashboard/finances/import (multipart)
    → FinanceImportServiceImpl.importFinanceWorkbook()
         1. 校验扩展名 .xlsx、表头含「财务ID」
         2. 逐行解析，按财务ID更新实收/退款/支付方式等（权限受 AdminDataScope 约束）
         3. 返回 FinanceImportResult（成功/失败条数）
    → 前端 ElMessage 展示导入结果
""")
    add_title(doc, "7.3 权限逻辑", 2)
    add_para(doc, "系统管理员（admin_type=SYSTEM）可导出全部门店或指定 storeIds；"
             "门店管理员（admin_type=STORE）只能导出/导入本 store_id 数据。"
             " 由 AdminDataScopeServiceImpl.resolveScope() 决定。", size=10)
    doc.add_page_break()

    # Section 8 Roles
    add_title(doc, "八、角色与认证（要求 6）", 1)
    add_title(doc, "8.1 角色对照表", 2)
    roles = [
        ("admin / SYSTEM", "ae_user", "全系统配置、所有门店数据"),
        ("admin / STORE", "ae_user", "仅绑定 store_id 的门店数据"),
        ("user（租客）", "ae_user", "浏览、下单、收藏、订单"),
        ("staff（店员）", "ae_staff", "门店实操：取还车、结算"),
    ]
    rt = doc.add_table(rows=1 + len(roles), cols=3)
    rt.style = "Table Grid"
    rt.rows[0].cells[0].text = "角色"
    rt.rows[0].cells[1].text = "存储"
    rt.rows[0].cells[2].text = "权限范围"
    for i, row in enumerate(roles, 1):
        for j, v in enumerate(row):
            rt.rows[i].cells[j].text = v
    doc.add_paragraph()

    add_title(doc, "8.2 租客注册流程", 2)
    add_code(doc, """
用户打开 /tenant → 点击注册
  → 输入手机号 → POST /api/auth/sms/send（限流 + 生成6位码 LocalSmsCodeStore）
  → 输入验证码+密码 → POST /api/auth/register
  → AuthServiceImpl.registerWithPhone()
       1. verifyAndConsumeSmsCode()
       2. BCrypt 加密密码
       3. aeUserRepository.insertTenantUser(role=user)
       4. userAuthService.issueToken() 写入 ae_user.login_token
  → 前端 setTenantSession() 存 sessionStorage
  → 进入租客首页
""")
    add_title(doc, "8.3 管理员登录流程", 2)
    add_code(doc, """
/admin → POST /api/auth/admin/login { username, password }
  → AuthServiceImpl.loginAdmin() → BCrypt 校验 ae_user(role=admin)
  → 返回 token → setAdminSession() → 管理后台各 Tab API 带 Bearer
""")
    doc.add_page_break()

    # Section 9 Vue3
    add_title(doc, "九、前端 Vue3 详解（要求 1）", 1)
    add_title(doc, "9.1 页面与路由对照", 2)
    pages = [
        ("PortalHomeView.vue", "/", "三端入口"),
        ("TenantHomeView.vue", "/tenant", "租客首页+登录注册"),
        ("TenantVehicleDetailView.vue", "/tenant/vehicles/:id", "车辆详情"),
        ("TenantOrdersView.vue", "/tenant/orders", "我的订单"),
        ("TenantFavoritesView.vue", "/tenant/favorites", "收藏夹"),
        ("StaffDashboardView.vue", "/staff", "店员工作台"),
        ("AdminDashboardView.vue", "/admin", "管理后台（多 Tab）"),
        ("AdminStoreDetailView.vue", "/admin/stores/:id", "门店详情"),
        ("MaintenanceView.vue", "/maintenance", "系统维护页"),
    ]
    pt = doc.add_table(rows=1 + len(pages), cols=3)
    pt.style = "Table Grid"
    pt.rows[0].cells[0].text = "组件文件"
    pt.rows[0].cells[1].text = "路由"
    pt.rows[0].cells[2].text = "功能"
    for i, row in enumerate(pages, 1):
        for j, v in enumerate(row):
            pt.rows[i].cells[j].text = v
    doc.add_paragraph()

    add_title(doc, "9.2 HTTP 与状态管理", 2)
    add_bullet(doc, "services/http.js — axios 实例，baseURL=/api，401 清 session")
    add_bullet(doc, "services/session.js — 租客/管理员 sessionStorage")
    add_bullet(doc, "services/staffSession.js — 店员 sessionStorage")
    add_bullet(doc, "services/admin.js / tenant.js / staff.js — 各端 API 封装")
    add_bullet(doc, "router/index.js — beforeEach 维护模式检测 + 角色路由 meta")
    doc.add_page_break()

    # Section 10 Images
    add_title(doc, "十、图片资源与主题（要求 3）", 1)
    add_para(doc, "所有视觉资源均为租车主题或项目组自行上传，无第三方框架默认图。", size=10)
    img_rows = [
        ("车辆封面（演示）", "public/assets/vehicle/*.png, *.jpg", "种子 SQL cover_image 引用"),
        ("车辆封面（上传）", "uploads/vehicles/{uuid}.jpg", "管理端上传，/api/uploads/vehicles/ 访问"),
        ("品牌小图标", "src/assets/brand-logos/*.svg", "前端打包，车辆卡片品牌角标"),
        ("页头 Logo", "uploads/site/ + ae_dict site_brand_logo_url", "管理端「页头 Logo」配置"),
        ("Favicon", "uploads/site/ + ae_dict site_favicon_url", "浏览器标签图标"),
        ("首页视频", "assets/vehicle/home.mp4 或上传", "租客端背景"),
    ]
    it = doc.add_table(rows=1 + len(img_rows), cols=3)
    it.style = "Table Grid"
    it.rows[0].cells[0].text = "用途"
    it.rows[0].cells[1].text = "路径"
    it.rows[0].cells[2].text = "说明"
    for i, row in enumerate(img_rows, 1):
        for j, v in enumerate(row):
            it.rows[i].cells[j].text = v
    doc.add_paragraph()
    add_bullet(doc, "vehicleGallery.js — 统一解析 cover_image 多图路径")
    add_bullet(doc, "VehicleImageCarousel.vue — 详情页轮播 + lazy 加载")
    doc.add_page_break()

    # Section 11 Gitee
    add_title(doc, "十一、Gitee 协作说明（要求 8）", 1)
    add_para(doc, "推荐单仓库结构，前后端同仓便于答辩演示与版本对齐。", size=10)
    add_code(doc, """
# 初始化（首次）
git init
git remote add origin https://gitee.com/<组织>/<仓库名>.git

# 日常协作
git checkout -b feature/xxx
git add .
git commit -m "feat: 描述"
git push origin feature/xxx
# Gitee 上创建 Pull Request 合并至 main

# 勿提交：uploads/ 大文件、application.yml 真实密码、node_modules、target/
""")
    doc.add_page_break()

    # Section 12 Backend controllers
    add_title(doc, "十二、后端 Controller 与职责对照", 1)
    ctrls = [
        ("AuthController", "/api/auth", "注册/登录/短信/实名/重置密码"),
        ("TenantVehicleController", "/api/tenant/vehicles", "车辆列表/详情/门店/主题视频"),
        ("TenantFavoriteController", "/api/tenant/favorites", "收藏增删查"),
        ("ReturnRequestController", "/api/tenant/return-requests", "还车申请"),
        ("AdminDashboardController", "/api/admin/dashboard", "管理端 CRUD+财务导入导出+关店"),
        ("StaffPickupController", "/api/staff/pickup", "取车确认"),
        ("StaffSettlementController", "/api/staff/settlement", "还车结算"),
        ("AssetDispatchController", "/api/staff/dispatch", "资产调度"),
        ("NoticeController", "/api/notices", "公开公告"),
        ("SystemController", "/api/system", "维护状态"),
        ("FinanceController", "/api/finances", "遗留财务导出"),
    ]
    ct = doc.add_table(rows=1 + len(ctrls), cols=3)
    ct.style = "Table Grid"
    ct.rows[0].cells[0].text = "Controller"
    ct.rows[0].cells[1].text = "前缀"
    ct.rows[0].cells[2].text = "职责"
    for i, row in enumerate(ctrls, 1):
        for j, v in enumerate(row):
            ct.rows[i].cells[j].text = v
    doc.add_paragraph()
    add_para(doc, "Service 层命名：XxxService + XxxServiceImpl；Repository：AeXxxRepository（JdbcTemplate）。", size=10)
    doc.add_page_break()

    # Section 13 Business flows
    add_title(doc, "十三、核心业务业务流程", 1)

    add_title(doc, "13.1 租车下单与支付", 2)
    add_code(doc, """
租客选车 → TenantVehicleDetailView 填写取还时间/门店
  → POST /api/tenant/orders  TenantOrderServiceImpl.createOrder()
       · 校验车辆 status=可租（字典 vehicle_status=0）
       · 计算租期、基础租金、异地费（dict remote_fee_price + 距离）
       · 插入 ae_order(status=0 待支付)，车辆暂不改状态
  → POST /api/tenant/orders/{id}/pay  TenantOrderPaymentServiceImpl.payOrder()
       · 订单→已支付/租赁中，车辆→已租，写入 ae_finance
  → 租客在 TenantOrdersView 查看订单状态
""")

    add_title(doc, "13.2 取车与还车（店员端）", 2)
    add_code(doc, """
店员 /staff 登录 → 查看待取车订单
  → StaffPickupController 确认取车 → 写 ae_check(check_type=pickup)
  → 租赁中…
  → 租客申请还车 ReturnRequestController
  → StaffSettlementController 还车核验 → ae_check(return) + .damage_amount
  → SettlementServiceImpl 完成订单 → order_status=已完成，车辆释放
""")

    add_title(doc, "13.3 管理端关店", 2)
    add_code(doc, """
AdminDashboardController POST /stores/{id}/close-preview → 预览影响订单/车辆
  → POST /stores/{id}/close → StoreCloseService 关店
       · ae_store.status=2，记录 close_reason
       · 关联车辆/订单处理
  → AdminStoreCloseDialog.vue 深色主题确认弹窗
""")

    add_title(doc, "13.4 流程图：租客完整旅程", 2)
    add_code(doc, """
  [注册/登录] → [浏览车辆] → [收藏/对比] → [下单]
       │                                      │
       ▼                                      ▼
  [实名认证]                              [模拟支付]
       │                                      │
       └──────────────┬───────────────────────┘
                      ▼
               [租赁中 / 店员取车]
                      ▼
               [申请还车] → [店员结算] → [订单完成]
""")
    doc.add_page_break()

    # Section 14 API
    add_title(doc, "十四、主要 API 接口摘要", 1)
    apis = [
        ("POST /api/auth/register", "租客注册"),
        ("POST /api/auth/login", "租客密码登录"),
        ("POST /api/auth/admin/login", "管理员登录"),
        ("GET /api/tenant/vehicles", "车辆列表（公开）"),
        ("POST /api/tenant/orders", "创建订单"),
        ("POST /api/tenant/orders/{id}/pay", "模拟支付"),
        ("GET /api/admin/dashboard/finances/export", "财务 Excel 导出"),
        ("POST /api/admin/dashboard/finances/import", "财务 Excel 导入"),
        ("GET /api/system/status", "系统维护状态"),
        ("GET /api/notices/latest", "首页公告"),
    ]
    at = doc.add_table(rows=1 + len(apis), cols=2)
    at.style = "Table Grid"
    at.rows[0].cells[0].text = "接口"
    at.rows[0].cells[1].text = "说明"
    for i, row in enumerate(apis, 1):
        for j, v in enumerate(row):
            at.rows[i].cells[j].text = v
    doc.add_paragraph()
    add_para(doc, "完整接口见项目根 README.md 及 AdminDashboardController 源码。", size=10)
    doc.add_page_break()

    # Section 15 Deploy
    add_title(doc, "十五、本地部署与运行", 1)
    add_code(doc, """
1. 数据库：.\\tools\\init-database.ps1  或 mysql < db/51a_01.sql
2. 后端：cd r304-car-rental-server && mvn spring-boot:run  → :8080
3. 前端：cd r304-car-rental-web && npm install && npm run dev  → :5173
4. 演示账号：
   租客 13900000001 / Staff@123（可前端注册新号）
   管理员 admin / admin123456
   店员 staff_pudu / Staff@123
5. 上传目录：项目根 uploads/vehicles|videos|site（自动创建）
""")
    add_title(doc, "附录：答辩演示建议顺序", 2)
    add_bullet(doc, "展示要求符合性（Vue3、字典、导入导出、注册、16表关联）")
    add_bullet(doc, "租客端：注册 → 选车 → 下单支付")
    add_bullet(doc, "管理端：车辆管理 + 财务导出 Excel + 再导入")
    add_bullet(doc, "字典：说明 order_status / vehicle_status 在库表与代码中的对应")
    add_bullet(doc, "强调无若依、图片均为租车主题")

    doc.save(OUTPUT)
    return OUTPUT


if __name__ == "__main__":
    path = build()
    print(f"Generated: {path}")
