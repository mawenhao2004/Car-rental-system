# -*- coding: utf-8 -*-
"""
Generate enterprise-style defense allocation docs (1:1:2:3 & 1:1:2:2) on Desktop.
Role model aligned with typical internet company squad: PO / Tech Lead / FE / BE.
"""
import os
from datetime import date

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.shared import Pt, RGBColor, Cm


# ---------------------------------------------------------------------------
# Document helpers
# ---------------------------------------------------------------------------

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


def add_bullets(doc: Document, items: list[str]) -> None:
    for item in items:
        doc.add_paragraph(item, style="List Bullet")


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


def add_table(doc: Document, headers: list[str], rows: list[tuple]) -> None:
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    for i, h in enumerate(headers):
        table.rows[0].cells[i].text = h
    for row_data in rows:
        row = table.add_row().cells
        for i, val in enumerate(row_data):
            row[i].text = str(val)


# ---------------------------------------------------------------------------
# Shared enterprise sections
# ---------------------------------------------------------------------------

ROLES = {
    "po": ("产品负责人", "Product Owner / 业务分析", "PO"),
    "tl": ("技术负责人", "Tech Lead / 架构师", "TL"),
    "fe": ("前端工程师", "Frontend Engineer", "FE"),
    "be": ("后端工程师", "Backend Engineer", "BE"),
}


def add_mandatory_code_rule(doc: Document) -> None:
    add_heading(doc, "★ 硬性要求：四人答辩均须讲解自己负责的代码", level=1)
    doc.add_paragraph(
        "答辩时每位成员必须在 IDE 中打开至少 2 个下列「必讲文件」，现场讲解 3～5 分钟代码逻辑"
        "（不能只讲 PPT 或只操作页面）。PO 讲业务规则如何落地为 SQL/Java/前端映射；"
        "TL 讲架构与安全横切代码；FE 讲 Vue 组件；BE 讲 Controller/Service。"
    )
    add_table(
        doc,
        ["角色", "必讲语言/类型", "必讲文件（答辩前打开）", "讲解重点"],
        [
            (
                "PO",
                "SQL + Java + Vue",
                "db/51a_01.sql\nDictServiceImpl.java\nTenantOrdersView.vue",
                "字典 INSERT、状态校验、orderStatusTextMap 与 ae_dict 对应",
            ),
            (
                "TL",
                "Java + YAML",
                "UserAuthInterceptor.java\nApiResponse.java\napplication.yml",
                "Token 拦截、统一响应封装、数据源与安全配置",
            ),
            (
                "FE",
                "Vue / JS",
                "BookingDialog.vue\nTenantOrdersView.vue\nrouter/index.js",
                "下单 axios、订单按钮条件渲染、路由守卫",
            ),
            (
                "BE",
                "Java",
                "TenantOrderServiceImpl.java\nTenantOrderPaymentServiceImpl.java\n(+ 店员/管理 Service)",
                "下单写库、@Transactional 支付、结算/POI（按份额选文件）",
            ),
        ],
    )


def add_enterprise_team_model(doc: Document) -> None:
    add_heading(doc, "一、团队组织模型（对标互联网企业 Squad）", level=1)
    doc.add_paragraph(
        "参考阿里、字节、美团等公司的「小团队全栈交付」模式：一个 Feature Squad 通常包含"
        "产品负责人（PO）、技术负责人（TL）、前端工程师（FE）、后端工程师（BE）。"
        "企业中 PO 也会维护规则配置/SQL 种子、TL 写框架与安全代码——并非「只讲文档」。"
        "本答辩要求四人都在 IDE 里讲自己写或主责的代码文件。"
    )

    add_heading(doc, "1.1 岗位映射", level=2)
    add_table(
        doc,
        ["企业岗位", "英文职级", "在本项目中的职责", "答辩代号"],
        [
            ("产品负责人", "PO / BA", "业务域建模、用户旅程、需求验收、数据字典规则", "角色①"),
            ("技术负责人", "TL / Architect", "总体架构、技术选型、鉴权方案、数据库设计、接口规范", "角色②"),
            ("前端工程师", "FE", "Vue3 三端 UI、路由与状态、接口联调、交互演示", "角色③"),
            ("后端工程师", "BE", "Spring Boot 服务、核心业务逻辑、POI 导出、门店/结算域", "角色④"),
        ],
    )

    add_heading(doc, "1.2 分层与代码归属（类 CODEOWNERS）", level=2)
    add_table(
        doc,
        ["层级", "目录/包", "Owner"],
        [
            ("数据层", "db/51a_01.sql — ae_dict INSERT", "PO（规则）+ TL（表结构）"),
            ("规则校验", "DictServiceImpl.java", "PO（需求）+ BE（实现，PO 答辩讲校验逻辑）"),
            ("接口层", "controller/*Controller.java", "BE（主）+ TL（Review）"),
            ("业务层", "service/impl/*ServiceImpl.java", "BE"),
            ("表现层", "views/*.vue、components/*.vue", "FE + PO（状态文案 orderStatusTextMap）"),
            ("横切 concern", "config/*Interceptor、ApiResponse.java", "TL"),
            ("联调契约", "session.js、axios 拦截器", "FE + TL"),
        ],
    )

    add_heading(doc, "1.3 RACI 责任矩阵（核心模块）", level=2)
    doc.add_paragraph("R=负责执行  A=最终问责  C=协商  I=知会")
    add_table(
        doc,
        ["模块", "PO", "TL", "FE", "BE"],
        [
            ("需求与业务流程", "R/A", "C", "I", "C"),
            ("架构与技术选型", "I", "R/A", "C", "C"),
            ("数据库与字典设计", "C", "R/A", "I", "R"),
            ("认证鉴权", "I", "R/A", "R", "R"),
            ("租客端 UI", "C", "C", "R/A", "C"),
            ("租客订单/支付 API", "C", "C", "C", "R/A"),
            ("店员/管理端 UI", "C", "C", "R", "C"),
            ("还车结算/财务 POI", "C", "C", "I", "R/A"),
            ("答辩演示脚本", "R", "C", "R", "R"),
        ],
    )

    add_heading(doc, "1.4 迭代交付里程碑（类比 Sprint）", level=2)
    add_table(
        doc,
        ["迭代", "目标", "主要交付", "负责人"],
        [
            ("Sprint 0", "基线搭建", "51a_01.sql、Spring Boot 骨架、Vue Router", "TL"),
            ("Sprint 1", "身份与入口", "AuthController、LoginDialog、三端 Portal", "TL+FE+BE"),
            ("Sprint 2", "租客 MVP", "TenantHome、BookingDialog、下单/支付 API", "PO+FE+BE"),
            ("Sprint 3", "门店运营", "StaffDashboard、取车/还车/调度", "FE+BE"),
            ("Sprint 4", "管理后台", "AdminDashboard、分页 CRUD、POI 导出", "PO+BE+FE"),
        ],
    )


def add_demo_accounts(doc: Document) -> None:
    add_heading(doc, "附录：演示账号与联调环境", level=1)
    add_table(
        doc,
        ["角色", "账号", "密码", "入口", "联调说明"],
        [
            ("租客", "13900000001", "Staff@123", "/tenant", "FE 演示下单，BE 讲解 OrderService"),
            ("管理员", "admin", "admin123456", "/admin", "BE 演示 CRUD + POI，FE 讲解看板 UI"),
            ("店员", "staff_pudu", "Staff@123", "/staff", "FE 地图 UI，BE Pickup/Settlement"),
        ],
    )
    add_bullets(doc, [
        "后端：http://localhost:8080  前端：http://localhost:5173",
        "答辩前四人分别在 IDE 打开文首「必讲文件」表中的路径",
        "PO：SQL + DictServiceImpl + TenantOrdersView | TL：Interceptor + ApiResponse | FE：BookingDialog | BE：OrderService",
    ])


def add_checklist(doc: Document) -> None:
    add_heading(doc, "答辩检查清单（Release Checklist）", level=1)
    for item in [
        "【环境】MySQL 已初始化，前后端可启动，四人 IDE 已打开各自必讲文件",
        "【PO 代码】能讲 db/51a_01.sql 字典 INSERT + DictServiceImpl 校验 + TenantOrdersView 状态映射",
        "【TL 代码】能讲 UserAuthInterceptor 逐行 + ApiResponse 结构 + application.yml 关键项",
        "【FE 代码】能讲 BookingDialog 下单函数 + router.beforeEach 守卫逻辑",
        "【BE 代码】能讲 TenantOrderServiceImpl 创建订单 + PaymentServiceImpl 支付事务",
        "【Demo】FE 操作页面时，PO/BE 可对照代码说明状态字段变化",
        "【联调】四人串讲端到端链路，每人至少 1 次 IDE 代码讲解",
        "【问答】每人准备 2 个与己代码相关的问题",
    ]:
        doc.add_paragraph("☐ " + item, style="List Bullet")


# ---------------------------------------------------------------------------
# Role detail sections
# ---------------------------------------------------------------------------

def add_role_po(doc: Document, minutes: str) -> None:
    add_heading(doc, f"角色① 产品负责人（PO）— 建议陈述 {minutes}", level=1)
    doc.add_paragraph(
        "企业对标：PO 在真实团队中也维护规则配置、SQL 种子数据、验收脚本。"
        "答辩必须包含 IDE 代码讲解（至少 3 个文件），说明「业务规则如何写成可执行代码」。"
    )
    add_heading(doc, "讲解要点（口播 ≤40%，代码 ≥60%）", level=2)
    add_bullets(doc, [
        "业务闭环：浏览 → 下单 → 支付 → 取车 → 租赁 → 还车 → 结算 → 财务（30 秒带过）。",
        "核心：订单/车辆状态以 ae_dict 为单一数据源，前后端禁止魔数硬编码（除展示映射）。",
        "PO 主责：字典 INSERT、DictService 校验规则、前端 orderStatusTextMap 与字典一致。",
    ])
    add_heading(doc, "★ 必讲代码文件（IDE 现场打开，缺一不可）", level=2)
    add_bullets(doc, [
        "① db/51a_01.sql — 搜索 order_status / vehicle_status 的 INSERT（约 493～506 行）",
        "② r304-car-rental-server/.../service/impl/DictServiceImpl.java — ensureOrderStatusExists",
        "③ r304-car-rental-web/src/views/TenantOrdersView.vue — orderStatusTextMap（约 243～250 行）",
        "④（补充）db/51a_01.sql — ae_order.order_status 字段 COMMENT 与 idx 定义",
    ])
    add_heading(doc, "代码讲解脚本（按顺序点击行号）", level=2)
    add_heading(doc, "文件 1：SQL 字典 — 业务规则源头", level=3)
    add_code_block(doc, [
        "-- db/51a_01.sql — PO 讲解：每条 INSERT 即一条产品规则",
        "INSERT INTO ae_dict (type, label, value, sort_order, remark) VALUES",
        "('order_status', '待支付', '0', 1, '下单未支付'),",
        "('order_status', '待取车', '1', 2, '已支付待取车'),",
        "('order_status', '租赁中', '2', 3, '用户已取车'),",
        "-- ... 0→1→2→3→4 主路径，0→5 取消分支",
    ])
    add_heading(doc, "文件 2：Java — 规则在服务端强制校验", level=3)
    add_code_block(doc, [
        "// DictServiceImpl.java — PO 讲解：防止写入非法状态码",
        "public void ensureOrderStatusExists(String status) {",
        "    if (!aeDictRepository.existsByTypeAndValue(ORDER_STATUS_TYPE, status)) {",
        "        throw new BusinessException(\"订单状态字典不存在: \" + status);",
        "    }",
        "}",
        "// 口播：BE 下单/支付前会调此方法，保证与 PO 定义的 SQL 字典一致",
    ])
    add_heading(doc, "文件 3：Vue — 规则在前端展示层映射", level=3)
    add_code_block(doc, [
        "// TenantOrdersView.vue — PO 讲解：value 必须与 ae_dict.value 一致",
        "const orderStatusTextMap = {",
        "  0: '待支付', 1: '待取车', 2: '租赁中',",
        "  3: '待核验', 4: '已完成', 5: '已取消'",
        "}",
        "// 配合演示：v-if=\"item.orderStatus === '0'\" 显示支付/取消按钮",
    ])
    add_heading(doc, "演示动作（代码 + 数据联动）", level=2)
    add_bullets(doc, [
        "IDE 分屏：左 SQL 字典，右 TenantOrdersView 映射，说明 value 0~5 一一对应",
        "浏览器 /tenant/orders：指认某订单 status，回到代码讲对应按钮 v-if 条件",
        "Navicat 执行：SELECT * FROM ae_dict WHERE type='order_status' 与 SQL 文件对照",
    ])
    add_heading(doc, "预设问答（均与代码相关）", level=2)
    add_bullets(doc, [
        "Q：为何 PO 也要讲 Java？A：DictServiceImpl 是 PO 定义的规则在代码层的守门员。",
        "Q：前端 map 和数据库字典重复了？A：展示层映射；权威数据源仍是 ae_dict，改规则先改 SQL。",
    ])


def add_role_tl(doc: Document, minutes: str) -> None:
    add_heading(doc, f"角色② 技术负责人（TL）— 建议陈述 {minutes}", level=1)
    doc.add_paragraph(
        "企业对标：TL 亲自写框架层、安全、统一规范代码。"
        "答辩必须在 IDE 讲解拦截器与 ApiResponse，并用 Network 演示 401/200。"
    )
    add_heading(doc, "讲解要点（口播 ≤40%，代码 ≥60%）", level=2)
    add_bullets(doc, [
        "30 秒架构图：Vue3 → Spring Boot Controller → Service → MySQL。",
        "重点：鉴权拦截器如何注册、Token 如何解析、异常如何统一 JSON 返回。",
    ])
    add_heading(doc, "★ 必讲代码文件（IDE 现场打开，缺一不可）", level=2)
    add_bullets(doc, [
        "① r304-car-rental-server/.../config/UserAuthInterceptor.java — preHandle 全方法",
        "② r304-car-rental-server/.../config/WebMvcConfig.java — addInterceptors 注册路径",
        "③ r304-car-rental-server/.../common/web/ApiResponse.java — 统一响应 record/class",
        "④ r304-car-rental-server/.../common/web/GlobalExceptionHandler.java — @ExceptionHandler",
        "⑤ r304-car-rental-server/src/main/resources/application.yml — spring.datasource、r304.sms",
        "⑥ r304-car-rental-web/src/services/session.js — axios 注入 Authorization（与拦截器呼应）",
    ])
    add_heading(doc, "代码讲解脚本", level=2)
    add_code_block(doc, [
        "// UserAuthInterceptor.java — TL 逐行讲解",
        "String auth = request.getHeader(\"Authorization\");",
        "if (auth == null || !auth.startsWith(\"Bearer \")) {",
        "    response.setStatus(401); return false;",
        "}",
        "Long userId = userAuthService.validateToken(auth.substring(7));",
        "request.setAttribute(\"currentUserId\", userId); return true;",
    ])
    add_code_block(doc, [
        "// ApiResponse.java — TL 讲解前后端契约",
        "public record ApiResponse<T>(boolean success, String message, T data) {",
        "    public static <T> ApiResponse<T> ok(T data) { ... }",
        "}",
        "// GlobalExceptionHandler — BusinessException -> HTTP 400 + ApiResponse",
    ])
    add_code_block(doc, [
        "// session.js — TL 讲解客户端如何配合服务端鉴权",
        "axios.interceptors.request.use(cfg => {",
        "  const token = getTenantSession()?.token;",
        "  if (token) cfg.headers.Authorization = `Bearer ${token}`;",
        "  return cfg;",
        "});",
    ])
    add_heading(doc, "演示动作（代码 + Network）", level=2)
    add_bullets(doc, [
        "断点或口播：访问 /api/tenant/vehicles/orders/me 无 Header → 401",
        "登录后同一接口带 Bearer → 200，指认 Network 里 Authorization 与 session.js 对应",
        "故意抛 BusinessException，展示 GlobalExceptionHandler 返回 JSON 结构",
    ])
    add_heading(doc, "预设问答", level=2)
    add_bullets(doc, [
        "Q：StaffAuthInterceptor 与 UserAuthInterceptor 区别？A：店员/租客 Token 校验分离，打开 StaffAuthInterceptor 对比。",
        "Q：为何用 ApiResponse 包一层？A：前端 axios 统一读 success/message，TL 打开 ApiResponse 讲字段。",
    ])


def add_role_fe(doc: Document, minutes: str, ratio_label: str) -> None:
    add_heading(doc, f"角色③ 前端工程师（FE）— 建议陈述 {minutes}（{ratio_label}）", level=1)
    doc.add_paragraph(
        "企业对标：FE 答辩 = Live Demo + IDE 讲组件逻辑。"
        "演示每个按钮时，必须切回 IDE 指认对应 v-if / axios 代码行。"
    )
    add_heading(doc, "讲解要点", level=2)
    add_bullets(doc, [
        "技术栈：Vue3 + Composition API + script setup、Vue Router、Element Plus、Axios、Vite。",
        "目录规范：views/ 页面级、components/ 可复用组件、services/ 会话与 API 封装。",
        "租客端：TenantHomeView 视频背景 + 车辆卡片 + CompareBasket/CompareDialog 对比。",
        "交互：BookingDialog 下单、LoginDialog/RealNameDialog 登录实名、VehicleFavoriteStar 收藏。",
        "订单：TenantOrdersView 状态展示、支付/取消/还车申请按钮与 API 联调。",
        "会话：session.js + authStorage.js；router/index.js 路由守卫控制 /tenant/orders 等需登录页。",
    ])
    if "2 份" in ratio_label or ratio_label.startswith("2"):
        add_bullets(doc, [
            "（1:1:2:2 扩展）店员端 StaffDashboardView 地图 Marker UI、DispatchDialog 调度弹窗 FE 实现。",
        ])
    add_heading(doc, "★ 必讲代码文件（IDE 现场打开，至少 4 个）", level=2)
    files = [
        "① r304-car-rental-web/src/components/BookingDialog.vue — submitOrder / axios.post",
        "② r304-car-rental-web/src/views/TenantOrdersView.vue — 支付/取消 v-if、payOrder 函数",
        "③ r304-car-rental-web/src/router/index.js — beforeEach 路由守卫（约 60 行起）",
        "④ r304-car-rental-web/src/components/CompareDialog.vue — 对比逻辑",
        "⑤ r304-car-rental-web/src/views/TenantHomeView.vue — 列表加载、筛选",
    ]
    if "2 份" in ratio_label:
        files.append("⑥ r304-car-rental-web/src/views/StaffDashboardView.vue — 地图 initMap、Marker")
    add_bullets(doc, files)

    add_heading(doc, "代码讲解脚本", level=2)
    add_code_block(doc, [
        "// BookingDialog.vue — FE 讲解下单 payload 组装",
        "async function submitBooking() {",
        "  const { data } = await axios.post('/api/tenant/vehicles/orders', {",
        "    userId, vehicleId, pickupStoreId, returnStoreId, rentalDays, ...",
        "  });",
        "  if (data.success) { ElMessage.success('下单成功'); emit('success'); }",
        "}",
    ])
    add_code_block(doc, [
        "// TenantOrdersView.vue — FE 讲解按钮与状态绑定",
        "<template v-if=\"item.orderStatus === '0'\">",
        "  <button @click=\"payOrder(item)\">立即支付</button>",
        "  <button @click=\"cancelOrder(item)\">取消订单</button>",
        "</template>",
        "// payOrder 内：axios.post(`/api/tenant/vehicles/orders/${id}/pay`)",
    ])
    add_code_block(doc, [
        "// router/index.js — FE 讲解未登录拦截",
        "router.beforeEach((to, from, next) => {",
        "  if (to.meta.roles && !to.meta.public) { /* 校验 session */ }",
        "});",
    ])
    add_heading(doc, "演示动作（Demo 每一步对应代码）", level=2)
    add_bullets(doc, [
        "下单：浏览器点「预订」→ IDE 切 BookingDialog.vue submit 函数",
        "支付：点「立即支付」→ IDE 切 TenantOrdersView.vue payOrder",
        "未登录访问 /tenant/orders → IDE 切 router/index.js 守卫",
    ])
    add_heading(doc, "预设问答", level=2)
    add_bullets(doc, [
        "Q：为何 Element Plus？A：管理端表单效率高；租客端大量自研样式满足红线。",
        "Q：路由如何防未登录访问？A：router.beforeEach 读 sessionStorage 判断 role/token。",
    ])


def add_role_be(doc: Document, minutes: str, ratio_label: str, extended: bool) -> None:
    add_heading(doc, f"角色④ 后端工程师（BE）— 建议陈述 {minutes}（{ratio_label}）", level=1)
    doc.add_paragraph(
        "企业对标：领域服务、REST API、事务与数据一致性、第三方集成（地图/POI）。"
        "答辩侧重业务逻辑实现与接口设计，配合 FE 完成联调演示。"
    )

    add_heading(doc, "讲解要点", level=2)
    core = [
        "分层：Controller 参数校验 → Service 业务逻辑 → Repository/JDBC 持久化。",
        "租客域：TenantVehicleController、TenantOrderServiceImpl、TenantOrderPaymentServiceImpl。",
        "认证域：AuthController、AuthServiceImpl（与 TL 分工：TL 讲拦截器，BE 讲登录注册实现）。",
        "收藏：TenantFavoriteController / TenantFavoriteServiceImpl。",
    ]
    add_bullets(doc, core)

    if extended:
        add_heading(doc, "扩展职责（1:1:2:3 — BE 主责门店/管理/结算域）", level=3)
        add_bullets(doc, [
            "店员域：StaffPickupController、ReturnRequestController、StoreMapController。",
            "调度：AssetDispatchServiceImpl — STAY/RETURN，车辆状态写 ae_dict。",
            "管理域：AdminDashboardController / AdminDashboardServiceImpl — 看板、分页 CRUD。",
            "结算：SettlementServiceImpl — 异地费（AmapDistanceService / Mock）、定损、ae_finance。",
            "财务：FinanceExportServiceImpl / FinanceImportServiceImpl — Apache POI 手写。",
            "管理端 UI 由 FE 配合，BE 主讲接口与 Service 层代码。",
        ])
    else:
        add_heading(doc, "职责范围（1:1:2:2 — 与 FE 对等，压缩为两段）", level=3)
        add_bullets(doc, [
            "第 1 段：店员 API — Pickup、ReturnRequest、AssetDispatch、StoreMap。",
            "第 2 段：管理 API + 结算 + POI — AdminDashboard、Settlement、FinanceExport。",
            "管理端/店员端页面 UI 由 FE 简述，BE 聚焦 ServiceImpl 与 SQL 事务。",
        ])

    add_heading(doc, "★ 必讲代码文件（IDE 现场打开，至少 4 个）", level=2)
    files = [
        "① TenantVehicleController.java — POST /orders 入口参数",
        "② TenantOrderServiceImpl.java — createOrder 写 ae_order、status=0",
        "③ TenantOrderPaymentServiceImpl.java — @Transactional pay() 状态 0→1",
        "④ AuthController.java + AuthServiceImpl.java — phoneLogin 一行链路",
    ]
    if extended:
        files.extend([
            "⑤ SettlementServiceImpl.java — 异地费 remoteFee 计算",
            "⑥ FinanceExportServiceImpl.java — XSSFWorkbook 手写导出",
            "⑦ StaffPickupServiceImpl.java — 取车确认 status 2",
            "⑧ AdminDashboardServiceImpl.java — 订单分页 LIMIT",
        ])
    else:
        files.extend([
            "⑤ StaffPickupServiceImpl.java",
            "⑥ SettlementServiceImpl.java",
            "⑦ FinanceExportServiceImpl.java",
            "⑧ AdminDashboardServiceImpl.java",
        ])
    add_bullets(doc, files)

    add_heading(doc, "代码讲解脚本（配合 FE Demo 逐步讲）", level=2)
    add_code_block(doc, [
        "// TenantOrderServiceImpl.java — BE 讲解创建订单",
        "public OrderDto createOrder(CreateOrderRequest req) {",
        "    dictService.ensureOrderStatusExists(\"0\");  // 与 PO 字典联动",
        "    // INSERT ae_order SET order_status='0', total_amount=...",
        "    return toDto(inserted);",
        "}",
    ])
    add_code_block(doc, [
        "// TenantOrderPaymentServiceImpl.java — BE 讲解 @Transactional",
        "@Transactional",
        "public void pay(Long orderId, Long userId) {",
        "    Order row = orderRepo.findByIdForUpdate(orderId);",
        "    if (!\"0\".equals(row.getOrderStatus())) throw new BusinessException(...);",
        "    orderRepo.updateStatus(orderId, \"1\");",
        "    financeRepo.upsertByOrderId(...);",
        "}",
    ])
    if extended:
        add_code_block(doc, [
            "// SettlementServiceImpl — 异地费（BE 技术亮点）",
            "remoteFee = distanceKm * dictService.getRemoteFeePrice();",
            "totalDue = rentAmount + remoteFee + damageFee;",
            "// FinanceExportServiceImpl — XSSFWorkbook 手写，符合课程红线",
        ])

    add_heading(doc, "演示动作（每步切 IDE）", level=2)
    demos = [
        "FE 下单后 → BE 打开 TenantOrderServiceImpl 指 INSERT 与 status='0'",
        "FE 点支付 → BE 打开 TenantOrderPaymentServiceImpl 指 @Transactional",
    ]
    if extended:
        demos.extend([
            "/staff 取车确认 → ReturnRequest 处理 → POST return-settlement",
            "/admin 财务导出，打开 xlsx 说明 POI 表头与 ae_finance 对应",
        ])
    else:
        demos.extend([
            "与 FE 衔接：还车申请 → Staff process → 结算 → 导出（各约 1 分钟）",
        ])
    add_bullets(doc, demos)

    add_heading(doc, "预设问答", level=2)
    add_bullets(doc, [
        "Q：@Transactional 用在哪？A：支付、结算等多表更新场景，保证一致性。",
        "Q：分页如何实现？A：Admin 订单/财务 LIMIT offset, pageSize，返回 total。",
    ])


def add_timeline(doc: Document, ratio: str, total_parts: int) -> None:
    add_heading(doc, f"二、答辩陈述排期（比例 {ratio}，合计 {total_parts} 份）", level=1)
    if ratio == "1:1:2:3":
        parts = [1, 1, 2, 3]
        times = ["~1.7 min", "~1.7 min", "~3.4 min", "~5.1 min"]
        flow = [
            "0:00–0:30  PO+TL 开场：项目名 + Squad 分工 + 技术栈",
            "0:30–2:00  角色① PO：业务域 + 状态机 + SQL 字典",
            "2:00–3:30  角色② TL：架构 + 鉴权拦截器",
            "3:30–7:00  角色③ FE：租客端 Live Demo + 前端代码",
            "7:00–12:00 角色④ BE：店员/管理/结算/POI（最重份额）",
            "12:00–15:00 四人联调串讲 + Q&A",
        ]
    else:
        parts = [1, 1, 2, 2]
        times = ["~2 min", "~2 min", "~4 min", "~4 min"]
        flow = [
            "0:00–0:30  PO+TL 开场",
            "0:30–2:30  角色① PO（1 份）",
            "2:30–4:30  角色② TL（1 份）",
            "4:30–8:30  角色③ FE（2 份）— 租客端 + 部分店员 UI",
            "8:30–12:30 角色④ BE（2 份）— 店员/管理 API + 结算 POI",
            "12:30–15:00 联调串讲 + Q&A",
        ]

    doc.add_paragraph(
        "假设答辩总时长 15 分钟，纯陈述约 12 分钟。企业汇报习惯：PO/TL 先定上下文，"
        "FE/BE 做 Demo-driven 讲解，最后 TL 或 PO 做 30 秒 Summary。"
    )
    add_table(
        doc,
        ["角色", "企业岗位", "份额", "建议时长", "陈述形式"],
        [
            ("角色①", "产品负责人 PO", f"{parts[0]} 份", times[0], "SQL + DictService + Vue 映射"),
            ("角色②", "技术负责人 TL", f"{parts[1]} 份", times[1], "Interceptor + ApiResponse + yml"),
            ("角色③", "前端工程师 FE", f"{parts[2]} 份", times[2], "Demo 联动 BookingDialog 等"),
            ("角色④", "后端工程师 BE", f"{parts[3]} 份", times[3], "OrderService + Payment 事务"),
        ],
    )
    add_heading(doc, "时间轴", level=2)
    add_bullets(doc, flow)


def add_name_mapping(doc: Document) -> None:
    add_heading(doc, "三、小组成员映射表（填写后打印）", level=1)
    add_table(
        doc,
        ["答辩角色", "企业岗位", "姓名", "学号", "主要负责代码目录"],
        [
            ("角色① PO", "产品+规则代码", "________", "________", "51a_01.sql、DictServiceImpl、TenantOrdersView"),
            ("角色② TL", "架构+安全代码", "________", "________", "UserAuthInterceptor、ApiResponse、session.js"),
            ("角色③ FE", "Vue 前端", "________", "________", "BookingDialog、router/index.js"),
            ("角色④ BE", "Java 后端", "________", "________", "TenantOrder*、Settlement*、FinanceExport*"),
        ],
    )
    doc.add_paragraph()
    p = doc.add_paragraph()
    p.add_run("说明：").bold = True
    p.add_run(
        "答辩硬性要求：四人每人至少讲解 2 个代码文件（见文首「★ 硬性要求」表）。"
        "PO 不能只做 PPT；TL 不能只画架构图；FE/BE 不能只做页面/Postman 不讲源码。"
    )


def build_doc(ratio: str) -> Document:
    doc = Document()
    set_doc_fonts(doc)

    ratio_display = ratio.replace(":", " : ")
    add_title(doc, "叁零肆汽车租赁系统")
    add_title(doc, f"答辩分工方案 · 企业 Squad 模式（{ratio_display}）", size=16)
    p = doc.add_paragraph(f"生成日期：{date.today().isoformat()}  |  参考：互联网企业 Feature Squad 分工")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph()

    total = sum(int(x) for x in ratio.split(":"))
    add_mandatory_code_rule(doc)
    add_enterprise_team_model(doc)
    add_timeline(doc, ratio, total)
    add_name_mapping(doc)

    add_heading(doc, "四、分角色答辩脚本（含代码）", level=1)

    if ratio == "1:1:2:3":
        add_role_po(doc, "~1.7 分钟")
        add_role_tl(doc, "~1.7 分钟")
        add_role_fe(doc, "~3.4 分钟", "2 份")
        add_role_be(doc, "~5.1 分钟", "3 份", extended=True)
    else:
        add_role_po(doc, "~2 分钟")
        add_role_tl(doc, "~2 分钟")
        add_role_fe(doc, "~4 分钟", "2 份")
        add_role_be(doc, "~4 分钟", "2 份", extended=False)

    if ratio == "1:1:2:2":
        add_heading(doc, "五、1:1:2:2 模式下 FE/BE 协作边界", level=1)
        add_table(
            doc,
            ["环节", "FE 必讲代码", "BE 必讲代码"],
            [
                ("店员地图", "StaffDashboardView.vue — initMap", "StoreMapController.java"),
                ("取车确认", "StaffDashboard 取车按钮 @click", "StaffPickupServiceImpl.java"),
                ("还车结算", "（PO 讲状态）TenantOrdersView 还车按钮", "SettlementServiceImpl.java"),
                ("管理看板", "AdminDashboardView.vue — 分页表格", "AdminDashboardServiceImpl.java"),
                ("财务导出", "AdminDashboard 导出 @click", "FinanceExportServiceImpl.java — POI"),
            ],
        )

    add_checklist(doc)
    add_demo_accounts(doc)

    return doc


def main() -> None:
    desktop = os.path.join(os.environ.get("USERPROFILE", "."), "Desktop")
    os.makedirs(desktop, exist_ok=True)

    configs = [
        ("1:1:2:3", "叁零肆汽车租赁系统-答辩分工方案-企业Squad模式(1-1-2-3).docx"),
        ("1:1:2:2", "叁零肆汽车租赁系统-答辩分工方案-企业Squad模式(1-1-2-2).docx"),
    ]
    for ratio, filename in configs:
        path = os.path.join(desktop, filename)
        build_doc(ratio).save(path)
        print("Wrote:", path)


if __name__ == "__main__":
    main()
