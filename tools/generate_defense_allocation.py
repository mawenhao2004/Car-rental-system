# -*- coding: utf-8 -*-
"""Generate defense presentation allocation doc (1:1:2:3) on user Desktop."""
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
    add_title(doc, "答辩内容分工方案（1 : 1 : 2 : 3）", size=16)
    p = doc.add_paragraph(f"生成日期：{date.today().isoformat()}")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph()

    add_heading(doc, "一、分工总览", level=1)
    doc.add_paragraph(
        "本方案面向 4 人小组答辩，按 1:1:2:3 比例分配陈述内容（合计 7 份）。"
        "假设答辩总时长 15 分钟（含 2～3 分钟演示/问答预留），四人纯陈述约 12 分钟，"
        "对应每人约 1.7 / 1.7 / 3.4 / 5.1 分钟。若总时长为 10 或 20 分钟，可按同比例缩放。"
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
        ("成员 A", "1 份", "约 1.7 分钟", "项目概述、架构与数据库", "SQL 脚本、表结构、字典设计"),
        ("成员 B", "1 份", "约 1.7 分钟", "认证鉴权与安全拦截", "AuthController、Token 拦截器"),
        ("成员 C", "2 份", "约 3.4 分钟", "租客端业务闭环", "Vue 页面 + 下单/支付后端"),
        ("成员 D", "3 份", "约 5.1 分钟", "店员端、管理端、结算与财务", "三端后台 + POI 导出 + 调度"),
    ]
    for cells in rows:
        row = table.add_row().cells
        for i, val in enumerate(cells):
            row[i].text = val

    doc.add_paragraph()
    add_heading(doc, "二、答辩流程建议（15 分钟版）", level=1)
    flow = [
        "0:00–0:30  开场：项目名称、三端角色、技术栈（成员 A 简述）",
        "0:30–2:00  成员 A：架构 + 数据库（1 份）",
        "2:00–3:30  成员 B：登录注册 + 鉴权（1 份）",
        "3:30–7:00  成员 C：租客端演示 + 代码讲解（2 份）",
        "7:00–12:00 成员 D：店员/管理端 + 核心业务代码（3 份）",
        "12:00–15:00 系统联调演示 + 教师提问",
    ]
    for item in flow:
        doc.add_paragraph(item, style="List Bullet")

    add_heading(doc, "三、成员 A（1 份）— 项目概述、总体架构与数据库设计", level=1)
    doc.add_paragraph("陈述目标：让评委快速理解「做什么、用什么做、数据怎么存」。")

    add_heading(doc, "3.1 讲解要点", level=2)
    points_a = [
        "项目名称：叁零肆汽车租赁系统（304 Car Rental），面向豪车租赁三端协同场景。",
        "架构：Spring Boot 3 后端 + Vue3 前端 + MySQL 8，前后端分离，REST API 通信。",
        "三端角色：租客端（浏览/下单/支付）、店员端（门店运营/取还车）、管理端（看板/CRUD/财务）。",
        "开发红线：Vue3 Composition API、字典表维护状态、Apache POI 手写 Excel、无第三方脚手架皮肤。",
        "数据库库名固定 51a_01，共 14 张业务表，状态码统一走 ae_dict 字典表。",
    ]
    for pt in points_a:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "3.2 必讲代码与文件", level=2)
    add_bullet(doc, "db/51a_01.sql — 全量建库建表与种子数据", bold_prefix="① ")
    add_bullet(doc, "ae_dict / ae_order / ae_vehicle 等核心表 CREATE TABLE 片段", bold_prefix="② ")
    add_bullet(doc, "README.md — 快速启动与演示账号", bold_prefix="③ ")

    add_heading(doc, "3.3 代码讲解示例（答辩时可打开 IDE 定位）", level=2)
    doc.add_paragraph("字典表设计 — 车辆/订单状态不硬编码，统一查 ae_dict：")
    add_code_block(doc, [
        "-- 文件：db/51a_01.sql",
        "CREATE TABLE ae_dict (",
        "  id BIGINT PRIMARY KEY AUTO_INCREMENT,",
        "  dict_type VARCHAR(64) NOT NULL,  -- 如 vehicle_status / order_status",
        "  dict_code VARCHAR(32) NOT NULL,",
        "  dict_label VARCHAR(128) NOT NULL",
        ");",
        "-- 订单状态：0待支付 1待取车 2租赁中 3待核验 4已完成 5已取消",
    ])

    add_heading(doc, "3.4 演示动作", level=2)
    doc.add_paragraph("展示项目目录结构；在 MySQL 或 Navicat 中打开 ae_order、ae_vehicle 表关系图。", style="List Bullet")

    add_heading(doc, "3.5 预设问答", level=2)
    qa_a = [
        "Q：为什么用字典表而不是枚举？A：便于运营后台动态扩展状态文案，符合课程红线要求。",
        "Q：表之间如何关联？A：订单关联用户、车辆、取还车门店；财务/核验单关联订单。",
    ]
    for q in qa_a:
        doc.add_paragraph(q, style="List Bullet")

    add_heading(doc, "四、成员 B（1 份）— 认证、鉴权与请求安全", level=1)
    doc.add_paragraph("陈述目标：说明系统如何保证「谁能访问什么接口」。")

    add_heading(doc, "4.1 讲解要点", level=2)
    points_b = [
        "租客：手机号登录/注册、演示短信验证码、实名认证、找回密码。",
        "管理员：账号密码登录；店员：门店账号 + BCrypt 密码。",
        "登录成功后签发 Bearer Token，前端存入 sessionStorage，请求头 Authorization 携带。",
        "UserAuthInterceptor 拦截 /api/tenant/**、/api/admin/** 等受保护路径。",
        "GlobalExceptionHandler 统一返回 ApiResponse 格式；登录/短信接口有限流防刷。",
    ]
    for pt in points_b:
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
    doc.add_paragraph("AuthController 租客登录接口：")
    add_code_block(doc, [
        "// AuthController.java",
        "@PostMapping(\"/phone-login\")",
        "public ApiResponse<PhoneLoginResponse> phoneLogin(@RequestBody PhoneLoginRequest req) {",
        "    return ApiResponse.ok(authService.phoneLogin(req.phone()));",
        "}",
        "// 前端 session.js 保存 token，axios 拦截器自动附加 Authorization 头",
    ])

    add_heading(doc, "4.4 演示动作", level=2)
    doc.add_paragraph("租客端 /tenant 点击登录 → 输入 13900000001 / Staff@123 → 展示 Network 中 Bearer Token。", style="List Bullet")
    doc.add_paragraph("管理员 /admin 登录 admin / admin123456，对比不同角色路由跳转。", style="List Bullet")

    add_heading(doc, "4.5 预设问答", level=2)
    doc.add_paragraph("Q：密码如何存储？A：店员/管理员使用 BCrypt；租客以手机号为主，支持短信找回。", style="List Bullet")
    doc.add_paragraph("Q：旧版 X-Admin-User-Id 头为何废弃？A：统一 Bearer Token，避免伪造用户 ID。", style="List Bullet")

    add_heading(doc, "五、成员 C（2 份）— 租客端完整业务与前后端联调", level=1)
    doc.add_paragraph("陈述目标：讲清「看车 → 收藏/对比 → 下单 → 支付 → 订单管理」全链路，前后端各讲一段。")

    add_heading(doc, "5.1 讲解要点（按业务流程）", level=2)
    points_c = [
        "车辆列表：筛选品牌/价格/门店，TenantHomeView 全屏视频 + 卡片布局。",
        "车辆对比：CompareBasket + CompareDialog 多车参数对比。",
        "收藏功能：VehicleFavoriteStar，调用 /api/tenant/favorites/{id}/toggle。",
        "立即预订：BookingDialog 填写取还车时间、门店、天数，POST 创建订单。",
        "我的订单：TenantOrdersView 展示状态流转，待支付可取消/支付，租赁中可申请还车。",
        "后端：TenantOrderServiceImpl 写 ae_order；TenantOrderPaymentServiceImpl 模拟支付并写 ae_finance。",
    ]
    for pt in points_c:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "5.2 必讲代码与文件", level=2)
    files_c = [
        ("租客首页", "r304-car-rental-web/src/views/TenantHomeView.vue"),
        ("下单弹窗", "r304-car-rental-web/src/components/BookingDialog.vue"),
        ("订单页", "r304-car-rental-web/src/views/TenantOrdersView.vue"),
        ("车辆详情", "r304-car-rental-web/src/views/TenantVehicleDetailView.vue"),
        ("收藏页", "r304-car-rental-web/src/views/TenantFavoritesView.vue"),
        ("车辆 API", "r304-car-rental-server/.../controller/TenantVehicleController.java"),
        ("收藏 API", "r304-car-rental-server/.../controller/TenantFavoriteController.java"),
        ("下单服务", "r304-car-rental-server/.../service/impl/TenantOrderServiceImpl.java"),
        ("支付服务", "r304-car-rental-server/.../service/impl/TenantOrderPaymentServiceImpl.java"),
        ("还车申请", "r304-car-rental-server/.../service/impl/ReturnRequestServiceImpl.java"),
    ]
    for label, path in files_c:
        p = doc.add_paragraph(style="List Bullet")
        p.add_run(f"{label}：").bold = True
        p.add_run(path)

    add_heading(doc, "5.3 代码讲解示例", level=2)
    doc.add_paragraph("前端 BookingDialog 提交订单（核心 axios 调用）：")
    add_code_block(doc, [
        "// BookingDialog.vue — 创建订单",
        "await axios.post('/api/tenant/vehicles/orders', {",
        "  userId, vehicleId, pickupStoreId, returnStoreId,",
        "  pickupTime, returnTime, rentalDays, totalAmount",
        "});",
        "// 后端 TenantOrderServiceImpl — 订单初始状态 order_status = 0（待支付）",
    ])
    doc.add_paragraph("后端模拟支付状态流转：")
    add_code_block(doc, [
        "// TenantOrderPaymentServiceImpl",
        "// POST /api/tenant/vehicles/orders/{orderId}/pay",
        "// 1. 校验订单属于当前用户且状态为待支付",
        "// 2. 更新 ae_order.status -> 1（待取车）",
        "// 3. 写入/更新 ae_finance 应收实收记录",
    ])

    add_heading(doc, "5.4 演示动作（建议录屏备用）", level=2)
    demo_c = [
        "浏览 /tenant 车辆列表 → 加入对比 → 打开对比弹窗",
        "登录后收藏一辆车 → /tenant/favorites 查看",
        "车辆详情 → 立即预订 → 生成待支付订单",
        "/tenant/orders → 立即支付 → 状态变为待取车",
    ]
    for d in demo_c:
        doc.add_paragraph(d, style="List Bullet")

    add_heading(doc, "5.5 预设问答", level=2)
    doc.add_paragraph("Q：待支付订单能否取消？A：可以，POST .../cancel，状态改为已取消。", style="List Bullet")
    doc.add_paragraph("Q：支付是真实的吗？A：当前为模拟支付占位，便于答辩演示完整闭环。", style="List Bullet")

    add_heading(doc, "六、成员 D（3 份）— 店员端、管理端与核心业务后端", level=1)
    doc.add_paragraph(
        "陈述目标：承担最重份额，覆盖门店运营、后台管理、还车结算、资产调度、财务 Excel 等核心亮点。"
    )

    add_heading(doc, "6.1 讲解要点（分三个子模块，各约 1.7 分钟）", level=2)

    add_heading(doc, "子模块 1：店员端门店运营", level=3)
    staff_pts = [
        "StaffDashboardView：深色主题 + 高德地图 Marker 展示门店。",
        "待取车：StaffPickupController / StaffPickupServiceImpl 确认取车。",
        "还车申请：ReturnRequestController，店员处理租客还车申请。",
        "资产调度：DispatchDialog + AssetDispatchServiceImpl（STAY/RETURN 两种动作）。",
    ]
    for pt in staff_pts:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "子模块 2：管理端运营看板", level=3)
    admin_pts = [
        "AdminDashboardView：订单/财务/用户/门店/车辆 CRUD，支持分页（page、pageSize）。",
        "AdminDashboardController + AdminDashboardServiceImpl 聚合看板指标。",
        "派车/维保审批：ae_dispatch_request、ae_maintenance_request 工作流。",
        "门店歇业：AdminStoreCloseDialog + StoreCloseServiceImpl 营业日志入库。",
    ]
    for pt in admin_pts:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "子模块 3：还车结算与财务导出（技术亮点）", level=3)
    core_pts = [
        "还车结算：SettlementServiceImpl + OrderSettlementController。",
        "异地还车：AmapDistanceService 调用高德路线，失败回退 MockAmapDistanceService。",
        "异地费单价从 ae_dict.remote_fee_price 读取，叠加定损金额更新 ae_finance。",
        "财务导出/导入：FinanceExportServiceImpl / FinanceImportServiceImpl，Apache POI 手写，无第三方 Excel 工具类。",
    ]
    for pt in core_pts:
        doc.add_paragraph(pt, style="List Bullet")

    add_heading(doc, "6.2 必讲代码与文件", level=2)
    files_d = [
        ("店员工作台", "r304-car-rental-web/src/views/StaffDashboardView.vue"),
        ("调度弹窗", "r304-car-rental-web/src/components/DispatchDialog.vue"),
        ("管理后台", "r304-car-rental-web/src/views/AdminDashboardView.vue"),
        ("门店地图", "r304-car-rental-server/.../controller/StoreMapController.java"),
        ("取车确认", "r304-car-rental-server/.../controller/StaffPickupController.java"),
        ("还车结算", "r304-car-rental-server/.../service/impl/SettlementServiceImpl.java"),
        ("资产调度", "r304-car-rental-server/.../service/impl/AssetDispatchServiceImpl.java"),
        ("看板服务", "r304-car-rental-server/.../service/impl/AdminDashboardServiceImpl.java"),
        ("Excel 导出", "r304-car-rental-server/.../service/impl/FinanceExportServiceImpl.java"),
        ("Excel 导入", "r304-car-rental-server/.../service/impl/FinanceImportServiceImpl.java"),
    ]
    for label, path in files_d:
        p = doc.add_paragraph(style="List Bullet")
        p.add_run(f"{label}：").bold = True
        p.add_run(path)

    add_heading(doc, "6.3 代码讲解示例", level=2)
    doc.add_paragraph("还车结算 — 异地费计算逻辑（SettlementServiceImpl 核心思路）：")
    add_code_block(doc, [
        "// 1. 判断 pickup_store_id != return_store_id -> 异地还车",
        "// 2. distanceKm = amapDistanceService.drivingDistance(...) 或 mock 经纬度",
        "// 3. remoteFee = distanceKm * dictService.getRemoteFeePrice()",
        "// 4. totalDue = 租金 + remoteFee + damageFee",
        "// 5. 更新 ae_order、ae_check、ae_finance；车辆状态 -> 待调配(2)",
    ])
    doc.add_paragraph("财务导出 — Apache POI 手写（FinanceExportServiceImpl）：")
    add_code_block(doc, [
        "Workbook wb = new XSSFWorkbook();",
        "Sheet sheet = wb.createSheet(\"财务报表\");",
        "Row header = sheet.createRow(0);",
        "header.createCell(0).setCellValue(\"订单号\");",
        "// ... 手动写样式与数据行，response 输出 application/vnd.ms-excel",
    ])

    add_heading(doc, "6.4 演示动作", level=2)
    demo_d = [
        "/staff 店员登录 staff_pudu / Staff@123 → 地图与库存 → 待取车确认",
        "资产调度弹窗：选择 STAY 或 RETURN，讲解车辆状态字典变化",
        "/admin 看板 → 订单分页列表 → 财务导出 Excel 并打开文件",
        "（可选）还车结算接口演示：展示 ae_finance 中异地费字段",
    ]
    for d in demo_d:
        doc.add_paragraph(d, style="List Bullet")

    add_heading(doc, "6.5 预设问答", level=2)
    qa_d = [
        "Q：高德 Key 未配置怎么办？A：后端自动降级为经纬度模拟距离，不影响答辩演示。",
        "Q：Excel 为何不用 EasyExcel 等工具？A：课程要求 Apache POI 手写，体现底层实现。",
        "Q：管理端与店员端权限如何区分？A：不同登录接口与 Token 角色，拦截器按路径校验。",
    ]
    for q in qa_d:
        doc.add_paragraph(q, style="List Bullet")

    add_heading(doc, "七、四人协作与代码归属建议", level=1)
    doc.add_paragraph(
        "以下按模块标注主要代码贡献者，答辩时各讲自己参与或最熟悉的文件；"
        "若实际分工不同，只需替换成员姓名，比例与模块划分保持不变。"
    )

    coop_table = doc.add_table(rows=1, cols=3)
    coop_table.style = "Table Grid"
    ch = coop_table.rows[0].cells
    ch[0].text = "模块"
    ch[1].text = "主要代码目录"
    ch[2].text = "建议答辩人"

    coop_rows = [
        ("数据库", "db/51a_01.sql", "成员 A"),
        ("认证鉴权", "AuthController、session.js、router", "成员 B"),
        ("租客前端", "views/Tenant*.vue、components/Booking*", "成员 C"),
        ("租客后端", "TenantOrder*、TenantFavorite*", "成员 C"),
        ("店员端", "StaffDashboardView、Staff*Controller", "成员 D"),
        ("管理端", "AdminDashboardView、AdminDashboard*", "成员 D"),
        ("结算/财务", "Settlement*、FinanceExport*", "成员 D"),
    ]
    for mod, path, person in coop_rows:
        row = coop_table.add_row().cells
        row[0].text = mod
        row[1].text = path
        row[2].text = person

    add_heading(doc, "八、答辩检查清单", level=1)
    checklist = [
        "MySQL 已执行 db/51a_01.sql，后端 8080、前端 5173 可访问",
        "演示账号：租客 13900000001、管理员 admin、店员 staff_pudu（密码见 README）",
        "每人 IDE 中提前打开 2～3 个负责文件，讲解时可快速跳转",
        "准备 1 条完整业务链：下单 → 支付 → 取车 → 还车申请 → 结算 → 导出 Excel",
        "PPT 与本文档模块对应，代码截图不超过 3 张/人，以 live demo 为主",
    ]
    for item in checklist:
        doc.add_paragraph("☐ " + item, style="List Bullet")

    add_heading(doc, "九、附录：演示账号与关键路由", level=1)
    acc_table = doc.add_table(rows=1, cols=4)
    acc_table.style = "Table Grid"
    ah = acc_table.rows[0].cells
    ah[0].text = "角色"
    ah[1].text = "账号"
    ah[2].text = "密码"
    ah[3].text = "入口"

    accounts = [
        ("租客", "13900000001", "Staff@123", "/tenant"),
        ("管理员", "admin", "admin123456", "/admin"),
        ("店员", "staff_pudu", "Staff@123", "/staff"),
    ]
    for role, acc, pwd, url in accounts:
        row = acc_table.add_row().cells
        row[0].text = role
        row[1].text = acc
        row[2].text = pwd
        row[3].text = url

    doc.add_paragraph()
    note = doc.add_paragraph()
    note.add_run("说明：").bold = True
    note.add_run(
        "请将「成员 A/B/C/D」替换为小组成员真实姓名。"
        "若答辩时长不是 15 分钟，按 1:1:2:3 同比例调整各段时长即可。"
    )

    return doc


def main() -> None:
    desktop = os.path.join(os.environ.get("USERPROFILE", "."), "Desktop")
    os.makedirs(desktop, exist_ok=True)
    filename = "叁零肆汽车租赁系统-答辩内容分工方案(1-1-2-3).docx"
    path = os.path.join(desktop, filename)
    build_defense_doc().save(path)
    print("Wrote:", path)


if __name__ == "__main__":
    main()
