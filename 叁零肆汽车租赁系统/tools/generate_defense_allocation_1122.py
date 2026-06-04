# -*- coding: utf-8 -*-
"""Generate defense presentation allocation doc (1:1:2:2) on user Desktop."""
import os
from datetime import date

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.shared import Pt, RGBColor, Cm


def set_doc_fonts(doc: Document) -> None:
    style = doc.styles["Normal"]
    style.font.name = "Microsoft YaHei"
    style._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")
    style.font.size = Pt(11)


def add_title(doc: Document, text: str, size: int = 18) -> None:
    p = doc.add_paragraph()
    r = p.add_run(text)
    r.bold = True
    r.font.size = Pt(size)
    r.font.name = "Microsoft YaHei"
    r._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER


def add_heading(doc: Document, text: str, level: int = 1) -> None:
    doc.add_heading(text, level=level)


def add_bullet(doc: Document, text: str, bold_prefix: str = "") -> None:
    p = doc.add_paragraph(style="List Bullet")
    if bold_prefix:
        r = p.add_run(bold_prefix)
        r.bold = True
        p.add_run(text)
    else:
        p.add_run(text)


def add_code_block(doc: Document, lines: list[str]) -> None:
    for line in lines:
        p = doc.add_paragraph()
        r = p.add_run(line)
        r.font.name = "Consolas"
        r._element.rPr.rFonts.set(qn("w:eastAsia"), "Consolas")
        r.font.size = Pt(9)
        r.font.color.rgb = RGBColor(0x33, 0x33, 0x33)
        p.paragraph_format.left_indent = Cm(0.5)
        p.paragraph_format.space_after = Pt(0)


def build_defense_doc() -> Document:
    doc = Document()
    set_doc_fonts(doc)

    add_title(doc, "叁零肆汽车租赁系统")
    add_title(doc, "答辩内容分工方案（1 : 1 : 2 : 2）", size=16)
    p = doc.add_paragraph(f"生成日期：{date.today().isoformat()}")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph()

    add_heading(doc, "一、分工总览", level=1)
    doc.add_paragraph(
        "本方案面向 4 人小组答辩，按 1:1:2:2 比例分配陈述内容（合计 6 份）。"
        "假设答辩总时长 15 分钟（含 2～3 分钟演示/问答预留），四人纯陈述约 12 分钟，"
        "对应每人约 2 / 2 / 4 / 4 分钟。若总时长为 10 或 18 分钟，可按同比例缩放。"
    )

    table = doc.add_table(rows=1, cols=5)
    table.style = "Table Grid"
    hdr = table.rows[0].cells
    hdr[0].text = "成员"
    hdr[1].text = "份额"
    hdr[2].text = "建议时长"
    hdr[3].text = "负责模块"
    hdr[4].text = "代码侧重"

    rows = [
        ("成员 A", "1 份", "约 2 分钟", "项目概述、架构与数据库", "SQL 脚本、表结构、字典设计"),
        ("成员 B", "1 份", "约 2 分钟", "认证鉴权与安全拦截", "AuthController、Token 拦截器"),
        ("成员 C", "2 份", "约 4 分钟", "租客端业务闭环", "Vue 页面 + 下单/支付/还车申请"),
        ("成员 D", "2 份", "约 4 分钟", "店员端 + 管理端 + 结算财务", "三端后台 + POI 导出 + 调度"),
    ]
    for cells in rows:
        row = table.add_row().cells
        for i, val in enumerate(cells):
            row[i].text = val

    doc.add_paragraph()
    add_heading(doc, "二、答辩流程建议（15 分钟版）", level=1)
    flow = [
        "0:00–0:30  开场：项目名称、三端角色、技术栈（成员 A 简述）",
        "0:30–2:30  成员 A：架构 + 数据库（1 份）",
        "2:30–4:30  成员 B：登录注册 + 鉴权（1 份）",
        "4:30–8:30  成员 C：租客端演示 + 代码讲解（2 份）",
        "8:30–12:30 成员 D：店员/管理端 + 结算财务代码（2 份）",
        "12:30–15:00 系统联调演示 + 教师提问",
    ]
    for item in flow:
        doc.add_paragraph(item, style="List Bullet")

    add_heading(doc, "三、成员 A（1 份）— 项目概述、总体架构与数据库设计", level=1)
    doc.add_paragraph("陈述目标：让评委快速理解「做什么、用什么做、数据怎么存」。")

    add_heading(doc, "3.1 讲解要点", level=2)
    for pt in [
        "项目名称：叁零肆汽车租赁系统（304 Car Rental），面向豪车租赁三端协同场景。",
        "架构：Spring Boot 3 后端 + Vue3 前端 + MySQL 8，前后端分离，REST API 通信。",
        "三端角色：租客端（浏览/下单/支付）、店员端（门店运营/取还车）、管理端（看板/CRUD/财务）。",
        "开发红线：Vue3 Composition API、字典表维护状态、Apache POI 手写 Excel、无第三方脚手架皮肤。",
        "数据库库名固定 51a_01，共 14 张业务表，状态码统一走 ae_dict 字典表。",
    ]:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "3.2 必讲代码与文件", level=2)
    add_bullet(doc, "db/51a_01.sql — 全量建库建表与种子数据", bold_prefix="① ")
    add_bullet(doc, "ae_dict / ae_order / ae_vehicle 等核心表 CREATE TABLE 片段", bold_prefix="② ")
    add_bullet(doc, "README.md — 快速启动与演示账号", bold_prefix="③ ")

    add_heading(doc, "3.3 代码讲解示例", level=2)
    doc.add_paragraph("字典表设计 — 车辆/订单状态不硬编码，统一查 ae_dict：")
    add_code_block(doc, [
        "-- 文件：db/51a_01.sql",
        "CREATE TABLE ae_dict (",
        "  dict_type VARCHAR(64) NOT NULL,  -- vehicle_status / order_status",
        "  dict_code VARCHAR(32) NOT NULL,",
        "  dict_label VARCHAR(128) NOT NULL",
        ");",
        "-- 订单状态：0待支付 1待取车 2租赁中 3待核验 4已完成 5已取消",
    ])

    add_heading(doc, "3.4 演示动作", level=2)
    doc.add_paragraph("展示项目目录结构；在 MySQL 中打开 ae_order、ae_vehicle 表关系。", style="List Bullet")

    add_heading(doc, "3.5 预设问答", level=2)
    doc.add_paragraph("Q：为什么用字典表？A：便于扩展状态文案，符合课程红线。", style="List Bullet")
    doc.add_paragraph("Q：表之间如何关联？A：订单关联用户、车辆、门店；财务/核验单关联订单。", style="List Bullet")

    add_heading(doc, "四、成员 B（1 份）— 认证、鉴权与请求安全", level=1)
    doc.add_paragraph("陈述目标：说明系统如何保证「谁能访问什么接口」。")

    add_heading(doc, "4.1 讲解要点", level=2)
    for pt in [
        "租客：手机号登录/注册、演示短信验证码、实名认证、找回密码。",
        "管理员：账号密码登录；店员：门店账号 + BCrypt 密码。",
        "登录成功后签发 Bearer Token，前端 sessionStorage 保存，请求头 Authorization 携带。",
        "UserAuthInterceptor 拦截受保护路径；GlobalExceptionHandler 统一 ApiResponse。",
    ]:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "4.2 必讲代码与文件", level=2)
    files_b = [
        ("后端入口", "r304-car-rental-server/.../controller/AuthController.java"),
        ("登录逻辑", "r304-car-rental-server/.../service/impl/AuthServiceImpl.java"),
        ("Token 校验", "r304-car-rental-server/.../service/impl/UserAuthServiceImpl.java"),
        ("全局异常", "r304-car-rental-server/.../common/web/GlobalExceptionHandler.java"),
        ("前端会话", "r304-car-rental-web/src/services/session.js"),
        ("登录弹窗", "r304-car-rental-web/src/components/LoginDialog.vue"),
        ("路由守卫", "r304-car-rental-web/src/router/index.js"),
    ]
    for label, path in files_b:
        p = doc.add_paragraph(style="List Bullet")
        p.add_run(f"{label}：").bold = True
        p.add_run(path)

    add_heading(doc, "4.3 代码讲解示例", level=2)
    add_code_block(doc, [
        "// AuthController.java",
        "@PostMapping(\"/phone-login\")",
        "public ApiResponse<PhoneLoginResponse> phoneLogin(@RequestBody PhoneLoginRequest req) {",
        "    return ApiResponse.ok(authService.phoneLogin(req.phone()));",
        "}",
        "// session.js 保存 token，axios 拦截器附加 Authorization: Bearer <token>",
    ])

    add_heading(doc, "4.4 演示动作", level=2)
    doc.add_paragraph("租客 /tenant 登录 13900000001；管理员 /admin 登录 admin，对比 Token 与路由。", style="List Bullet")

    add_heading(doc, "五、成员 C（2 份）— 租客端完整业务与前后端联调", level=1)
    doc.add_paragraph("陈述目标：讲清「看车 → 收藏/对比 → 下单 → 支付 → 还车申请」全链路。")

    add_heading(doc, "5.1 讲解要点（约 4 分钟，分两段）", level=2)
    add_heading(doc, "第 1 段（~2 分钟）：前端展示与交互", level=3)
    for pt in [
        "TenantHomeView：全屏视频背景、车辆卡片、筛选与对比篮子 CompareBasket。",
        "CompareDialog 多车参数对比；VehicleFavoriteStar 收藏星标。",
        "TenantVehicleDetailView 详情页；BookingDialog 填写取还车信息下单。",
    ]:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "第 2 段（~2 分钟）：后端订单与支付", level=3)
    for pt in [
        "TenantOrderServiceImpl：POST /api/tenant/vehicles/orders，写入 ae_order，状态待支付。",
        "TenantOrderPaymentServiceImpl：模拟支付，状态变待取车，写入 ae_finance。",
        "TenantOrdersView：订单列表、取消待支付、申请还车 ReturnRequestServiceImpl。",
        "TenantFavoriteController：收藏 toggle 接口。",
    ]:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "5.2 必讲代码与文件", level=2)
    files_c = [
        ("租客首页", "r304-car-rental-web/src/views/TenantHomeView.vue"),
        ("下单弹窗", "r304-car-rental-web/src/components/BookingDialog.vue"),
        ("订单页", "r304-car-rental-web/src/views/TenantOrdersView.vue"),
        ("车辆 API", "r304-car-rental-server/.../controller/TenantVehicleController.java"),
        ("下单服务", "r304-car-rental-server/.../service/impl/TenantOrderServiceImpl.java"),
        ("支付服务", "r304-car-rental-server/.../service/impl/TenantOrderPaymentServiceImpl.java"),
        ("还车申请", "r304-car-rental-server/.../service/impl/ReturnRequestServiceImpl.java"),
    ]
    for label, path in files_c:
        p = doc.add_paragraph(style="List Bullet")
        p.add_run(f"{label}：").bold = True
        p.add_run(path)

    add_heading(doc, "5.3 代码讲解示例", level=2)
    add_code_block(doc, [
        "// BookingDialog.vue — 创建订单",
        "await axios.post('/api/tenant/vehicles/orders', { userId, vehicleId,",
        "  pickupStoreId, returnStoreId, pickupTime, returnTime, rentalDays });",
        "// TenantOrderPaymentServiceImpl — pay 后 order_status: 0 -> 1，写 ae_finance",
    ])

    add_heading(doc, "5.4 演示动作", level=2)
    for d in [
        "/tenant 浏览 → 对比 → 收藏 → 立即预订 → 生成待支付订单",
        "/tenant/orders 支付 → 状态变待取车；租赁中订单发起还车申请",
    ]:
        doc.add_paragraph(d, style="List Bullet")

    add_heading(doc, "六、成员 D（2 份）— 店员端、管理端与核心业务", level=1)
    doc.add_paragraph("陈述目标：与成员 C 时长对等（各 4 分钟），覆盖门店运营、后台管理与结算财务亮点。")

    add_heading(doc, "6.1 讲解要点（约 4 分钟，分两段）", level=2)
    add_heading(doc, "第 1 段（~2 分钟）：店员端 + 资产调度", level=3)
    for pt in [
        "StaffDashboardView：高德地图 Marker、门店库存、车辆状态筛选。",
        "StaffPickupController：待取车确认，订单进入租赁中。",
        "ReturnRequestController：店员处理租客还车申请。",
        "AssetDispatchServiceImpl + DispatchDialog：STAY/RETURN 调度，更新 ae_dict 车辆状态。",
    ]:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "第 2 段（~2 分钟）：管理端 + 结算 + 财务导出", level=3)
    for pt in [
        "AdminDashboardView：看板、订单/财务分页、用户/门店/车辆 CRUD。",
        "SettlementServiceImpl：异地还车距离（高德/Mock）、异地费、定损、更新 ae_finance。",
        "FinanceExportServiceImpl / FinanceImportServiceImpl：Apache POI 手写 Excel。",
        "派车/维保审批：AdminDashboardController 审核 dispatch/maintenance 申请。",
    ]:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "6.2 必讲代码与文件", level=2)
    files_d = [
        ("店员工作台", "r304-car-rental-web/src/views/StaffDashboardView.vue"),
        ("调度弹窗", "r304-car-rental-web/src/components/DispatchDialog.vue"),
        ("管理后台", "r304-car-rental-web/src/views/AdminDashboardView.vue"),
        ("取车确认", "r304-car-rental-server/.../controller/StaffPickupController.java"),
        ("还车结算", "r304-car-rental-server/.../service/impl/SettlementServiceImpl.java"),
        ("资产调度", "r304-car-rental-server/.../service/impl/AssetDispatchServiceImpl.java"),
        ("看板服务", "r304-car-rental-server/.../service/impl/AdminDashboardServiceImpl.java"),
        ("Excel 导出", "r304-car-rental-server/.../service/impl/FinanceExportServiceImpl.java"),
    ]
    for label, path in files_d:
        p = doc.add_paragraph(style="List Bullet")
        p.add_run(f"{label}：").bold = True
        p.add_run(path)

    add_heading(doc, "6.3 代码讲解示例", level=2)
    add_code_block(doc, [
        "// SettlementServiceImpl — 异地费",
        "if (!pickupStoreId.equals(returnStoreId)) {",
        "    double km = amapDistanceService.drivingDistance(...) /* 或 mock */;",
        "    remoteFee = km * dictService.getRemoteFeePrice();",
        "}",
        "// FinanceExportServiceImpl — POI 手写 Workbook，无第三方 Excel 工具类",
    ])

    add_heading(doc, "6.4 演示动作", level=2)
    for d in [
        "/staff 登录 → 地图 → 待取车确认 → 资产调度弹窗",
        "/admin 看板 → 订单分页 → 财务导出 Excel",
        "（衔接成员 C）还车申请 → 店员处理 → 结算流程",
    ]:
        doc.add_paragraph(d, style="List Bullet")

    add_heading(doc, "6.5 预设问答", level=2)
    for q in [
        "Q：高德 Key 未配置？A：后端降级为经纬度模拟距离。",
        "Q：Excel 为何手写 POI？A：课程红线，体现底层实现。",
        "Q：C 与 D 如何衔接？A：C 演示租客还车申请，D 接店员处理与结算。",
    ]:
        doc.add_paragraph(q, style="List Bullet")

    add_heading(doc, "七、1:1:2:2 与 1:1:2:3 方案对比", level=1)
    cmp_table = doc.add_table(rows=1, cols=3)
    cmp_table.style = "Table Grid"
    ch = cmp_table.rows[0].cells
    ch[0].text = "对比项"
    ch[1].text = "1:1:2:2（本文档）"
    ch[2].text = "1:1:2:3"

    cmp_rows = [
        ("合计份额", "6 份", "7 份"),
        ("成员 C / D 时长", "各约 4 分钟（对等）", "C 约 3.4 分钟，D 约 5.1 分钟"),
        ("成员 D 负担", "店员 + 管理 + 结算（压缩为 2 段）", "同上但多 1 份子模块展开"),
        ("适用场景", "四人实力较均衡、后端两人各讲一半", "一人擅长后端可承担更多管理/财务讲解"),
    ]
    for a, b, c in cmp_rows:
        row = cmp_table.add_row().cells
        row[0].text = a
        row[1].text = b
        row[2].text = c

    add_heading(doc, "八、四人协作与代码归属", level=1)
    coop_table = doc.add_table(rows=1, cols=3)
    coop_table.style = "Table Grid"
    ch2 = coop_table.rows[0].cells
    ch2[0].text = "模块"
    ch2[1].text = "主要代码目录"
    ch2[2].text = "建议答辩人"

    for mod, path, person in [
        ("数据库", "db/51a_01.sql", "成员 A"),
        ("认证鉴权", "AuthController、session.js", "成员 B"),
        ("租客端", "Tenant*.vue、TenantOrder*", "成员 C"),
        ("店员端", "StaffDashboardView、Staff*Controller", "成员 D"),
        ("管理/结算/财务", "AdminDashboard*、Settlement*、Finance*", "成员 D"),
    ]:
        row = coop_table.add_row().cells
        row[0].text = mod
        row[1].text = path
        row[2].text = person

    add_heading(doc, "九、答辩检查清单", level=1)
    for item in [
        "MySQL 已执行 db/51a_01.sql，后端 8080、前端 5173 可访问",
        "演示账号：租客 13900000001、管理员 admin、店员 staff_pudu（密码见 README）",
        "C 与 D 提前排练衔接：还车申请 → 店员处理 → 结算 → 导出",
        "每人 IDE 打开 2～3 个负责文件，讲解时可快速跳转",
    ]:
        doc.add_paragraph("☐ " + item, style="List Bullet")

    add_heading(doc, "十、附录：演示账号", level=1)
    acc_table = doc.add_table(rows=1, cols=4)
    acc_table.style = "Table Grid"
    ah = acc_table.rows[0].cells
    ah[0].text = "角色"
    ah[1].text = "账号"
    ah[2].text = "密码"
    ah[3].text = "入口"
    for role, acc, pwd, url in [
        ("租客", "13900000001", "Staff@123", "/tenant"),
        ("管理员", "admin", "admin123456", "/admin"),
        ("店员", "staff_pudu", "Staff@123", "/staff"),
    ]:
        row = acc_table.add_row().cells
        row[0].text = role
        row[1].text = acc
        row[2].text = pwd
        row[3].text = url

    doc.add_paragraph()
    note = doc.add_paragraph()
    note.add_run("说明：").bold = True
    note.add_run("请将「成员 A/B/C/D」替换为小组成员真实姓名。")

    return doc


def main() -> None:
    desktop = os.path.join(os.environ.get("USERPROFILE", "."), "Desktop")
    os.makedirs(desktop, exist_ok=True)
    filename = "叁零肆汽车租赁系统-答辩内容分工方案(1-1-2-2).docx"
    path = os.path.join(desktop, filename)
    build_defense_doc().save(path)
    print("Wrote:", path)


if __name__ == "__main__":
    main()
