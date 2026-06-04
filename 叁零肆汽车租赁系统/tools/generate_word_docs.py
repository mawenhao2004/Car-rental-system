# -*- coding: utf-8 -*-
"""Generate (2) DB+SQL doc and (3) API doc on user Desktop."""
import os
from datetime import date

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.shared import Pt, RGBColor


def set_doc_fonts(doc: Document) -> None:
    style = doc.styles["Normal"]
    style.font.name = "Microsoft YaHei"
    style._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")
    style.font.size = Pt(11)


def add_title(doc: Document, text: str) -> None:
    p = doc.add_paragraph()
    r = p.add_run(text)
    r.bold = True
    r.font.size = Pt(18)
    r.font.name = "Microsoft YaHei"
    r._element.rPr.rFonts.set(qn("w:eastAsia"), "Microsoft YaHei")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER


def add_heading(doc: Document, text: str, level: int = 1) -> None:
    doc.add_heading(text, level=level)


def build_db_doc() -> Document:
    doc = Document()
    set_doc_fonts(doc)

    add_title(doc, "叁零肆汽车租赁系统")
    doc.add_paragraph("（2）数据库表与 SQL 文件说明").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph(f"生成日期：{date.today().isoformat()}").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph()

    add_heading(doc, "1. 项目中的 SQL 文件", level=1)
    doc.add_paragraph(
        "全量建库、建表及初始化数据均集中在项目目录下的单一脚本中，可直接纳入版本库与交付物。"
    )
    p = doc.add_paragraph()
    p.add_run("相对路径：").bold = True
    p.add_run("db/51a_01.sql")
    p = doc.add_paragraph()
    p.add_run("绝对路径（本机项目）：").bold = True
    p.add_run(r"d:\大三\叁零肆汽车租赁系统\db\51a_01.sql")

    add_heading(doc, "2. 数据库与运行说明", level=1)
    bullets = [
        "目标数据库名：51a_01",
        "MySQL 建议版本：8.x；字符集 utf8mb4；排序规则 utf8mb4_unicode_ci；存储引擎 InnoDB。",
        "脚本开头包含 CREATE DATABASE IF NOT EXISTS `51a_01` …，若库不存在会自动创建（需账号具备 CREATE 权限）。",
        "脚本会先 DROP 再 CREATE 业务表，并写入字典、演示用户、门店、店员、车辆、订单等种子数据。执行前请备份生产数据。",
        "Spring Boot 连接配置见 src/main/resources/application.yml 中的 spring.datasource.url（库名须为 51a_01）。",
        "Docker 本地初始化：docker-compose.yml 挂载同一文件至容器初始化目录。",
    ]
    for b in bullets:
        doc.add_paragraph(b, style="List Bullet")

    add_heading(doc, "3. 数据表一览", level=1)
    doc.add_paragraph("下表为脚本中定义的业务表与用途说明（与 ae_ 前缀命名一致）。")

    table = doc.add_table(rows=1, cols=3)
    table.style = "Table Grid"
    hdr = table.rows[0].cells
    hdr[0].text = "序号"
    hdr[1].text = "表名"
    hdr[2].text = "说明"

    rows = [
        ("1", "ae_dict", "业务字典（车辆状态、订单状态、公告状态、异地费单价、系统维护等）"),
        ("2", "ae_user", "用户（管理员/租客），手机号+角色唯一，支持门店管理员绑定"),
        ("3", "ae_store", "门店信息、地址与经纬度"),
        ("4", "ae_staff", "店员账号（一店一员），BCrypt 密码"),
        ("5", "ae_vehicle", "车辆档案，可未绑定门店；品牌 logo、封面、日租金等"),
        ("6", "ae_order", "租赁订单，取还车门店、金额快照、状态"),
        ("7", "ae_check", "取还车核验单（里程、定损等）"),
        ("8", "ae_finance", "订单财务记录（应收实收、支付方式等）"),
        ("9", "ae_vehicle_cost", "车辆成本台账"),
        ("10", "ae_store_business_log", "门店营业/暂停操作日志"),
        ("11", "ae_dispatch_request", "门店向总部派车申请与审核"),
        ("12", "ae_maintenance_request", "维保/事故维修申请与审核"),
        ("13", "ae_return_request", "租客还车申请流程（同城/异地、进度日志）"),
        ("14", "ae_notice", "门户公告"),
    ]
    for seq, name, desc in rows:
        row = table.add_row().cells
        row[0].text = seq
        row[1].text = name
        row[2].text = desc

    add_heading(doc, "4. 主要表关系（逻辑）", level=1)
    relations = [
        "ae_order.user_id → ae_user.id；ae_order.vehicle_id → ae_vehicle.id",
        "ae_order.pickup_store_id / return_store_id → ae_store.id",
        "ae_vehicle.store_id → ae_store.id（可为 NULL）",
        "ae_finance.order_id → ae_order.id；ae_check.order_id → ae_order.id",
        "ae_staff.store_id → ae_store.id；ae_dispatch_request / ae_maintenance_request / ae_vehicle_cost 等与门店、车辆关联",
    ]
    for r in relations:
        doc.add_paragraph(r, style="List Bullet")

    add_heading(doc, "5. 与 SQL 文件的对应关系", level=1)
    doc.add_paragraph(
        "每张表的 CREATE TABLE、索引、外键及 INSERT 初始化语句均包含在 db/51a_01.sql 中。"
        "交付或答辩时可将该文件作为「数据库设计实现」的附件，与本文档一并归档。"
    )

    doc.add_paragraph()
    note = doc.add_paragraph()
    note.add_run("注：").bold = True
    note.add_run("完整 DDL 与 DML 篇幅较长，Word 中不重复粘贴全文；以项目内 db/51a_01.sql 为准。")

    return doc


def build_api_doc() -> Document:
    doc = Document()
    set_doc_fonts(doc)

    add_title(doc, "叁零肆汽车租赁系统")
    doc.add_paragraph("（3）REST 接口说明文档").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph(f"生成日期：{date.today().isoformat()}").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph()

    add_heading(doc, "1. 概述", level=1)
    doc.add_paragraph(
        "后端为 Spring Boot，默认服务地址 http://localhost:8080 。"
        "JSON 统一封装为 ApiResponse：{ \"success\": boolean, \"message\": string, \"data\": object|null }。"
    )
    doc.add_paragraph(
        "店员端部分接口使用 Header：Authorization: Bearer <token>。"
        "文件上传类接口为 multipart/form-data。"
    )

    add_heading(doc, "2. 接口列表", level=1)

    endpoints = [
        ("系统", "GET", "/api/system/status", "系统状态/维护开关等"),
        ("认证", "POST", "/api/auth/sms/send", "发送短信验证码（演示返回 demoCode）"),
        ("认证", "POST", "/api/auth/phone-exists", "判断手机号是否已注册"),
        ("认证", "POST", "/api/auth/phone-login", "租客手机号登录（无则引导注册）"),
        ("认证", "POST", "/api/auth/admin-login", "管理员账号密码登录"),
        ("认证", "POST", "/api/auth/phone-register", "手机号注册"),
        ("认证", "POST", "/api/auth/real-name", "提交实名认证"),
        ("认证", "POST", "/api/auth/staff-login", "店员登录"),
        ("认证", "POST", "/api/auth/staff-logout", "店员登出（Bearer token）"),
        ("公告", "GET", "/api/notices/latest", "首页最新公告"),
        ("租客车辆", "GET", "/api/tenant/vehicles", "车辆列表/筛选"),
        ("租客车辆", "GET", "/api/tenant/vehicles/stores", "可选门店列表"),
        ("租客车辆", "GET", "/api/tenant/vehicles/theme-video", "主题视频配置"),
        ("租客车辆", "GET", "/api/tenant/vehicles/item/{id}", "车辆详情"),
        ("租客车辆", "POST", "/api/tenant/vehicles/orders", "创建订单"),
        ("租客车辆", "GET", "/api/tenant/vehicles/orders/{userId}", "用户订单列表"),
        ("租客车辆", "POST", "/api/tenant/vehicles/orders/{orderId}/pay", "订单支付"),
        ("租客车辆", "POST", "/api/tenant/vehicles/orders/{orderId}/penalty/pay", "违约金支付"),
        ("还车申请", "POST", "/api/tenant/vehicles/orders/{orderId}/return-request", "发起还车申请"),
        ("还车申请", "GET", "/api/tenant/vehicles/orders/{userId}/return-requests", "租客还车申请列表"),
        ("还车申请", "GET", "/api/staff/return-requests", "店员端还车申请列表"),
        ("还车申请", "POST", "/api/staff/return-requests/{requestId}/process", "店员处理还车申请"),
        ("还车申请", "GET", "/api/admin/dashboard/return-requests", "管理端还车申请列表"),
        ("财务导出", "GET", "/api/finances/export", "财务报表导出（查询参数同业务约定）"),
        ("订单结算", "POST", "/api/orders/{orderId}/return-settlement", "还车结算提交"),
        ("车辆资产", "POST", "/api/vehicles/{vehicleId}/asset-location", "更新车辆资产位置/状态"),
        ("店员-门店", "GET", "/api/staff/stores/map", "门店地图数据"),
        ("店员-门店", "GET", "/api/staff/stores/brands", "品牌列表"),
        ("店员-门店", "GET", "/api/staff/stores/business-status", "营业状态"),
        ("店员-门店", "POST", "/api/staff/stores/business-status", "更新营业状态"),
        ("店员-取车", "GET", "/api/staff/orders/wait-pickup", "待取车订单"),
        ("店员-取车", "POST", "/api/staff/orders/{orderId}/pickup-confirm", "确认取车"),
        ("店员-结算", "GET", "/api/staff/settlements", "待结算列表"),
        ("店员-结算", "POST", "/api/staff/settlements/{orderId}/submit", "提交结算"),
        ("店员-结算", "POST", "/api/staff/settlements/{orderId}/finalize", "完成结算"),
        ("店员-结算", "POST", "/api/staff/settlements/upload", "结算材料上传"),
        ("管理看板", "GET", "/api/admin/dashboard", "看板汇总指标"),
        ("管理看板", "GET", "/api/admin/dashboard/orders", "订单管理列表"),
        ("管理看板", "GET", "/api/admin/dashboard/finances", "财务列表"),
        ("管理看板", "GET", "/api/admin/dashboard/finances/export", "财务导出"),
        ("管理看板", "POST", "/api/admin/dashboard/finances/import", "财务导入（multipart）"),
        ("管理看板", "GET", "/api/admin/dashboard/store-revenue", "门店营收"),
        ("管理看板", "GET", "/api/admin/dashboard/stores/{storeId}/detail", "门店详情"),
        ("管理看板", "GET", "/api/admin/dashboard/trends/revenue", "营收趋势"),
        ("管理看板", "GET", "/api/admin/dashboard/costs", "成本列表"),
        ("管理看板", "POST", "/api/admin/dashboard/costs", "新增成本记录"),
        ("管理看板", "GET", "/api/admin/dashboard/users", "用户列表"),
        ("管理看板", "GET", "/api/admin/dashboard/store-users", "门店用户"),
        ("管理看板", "GET", "/api/admin/dashboard/stores", "门店列表"),
        ("管理看板", "GET", "/api/admin/dashboard/stores/{storeId}/business-logs", "门店营业日志"),
        ("管理看板", "GET", "/api/admin/dashboard/vehicles", "车辆管理列表"),
        ("管理看板", "GET", "/api/admin/dashboard/dispatch-requests", "派车申请列表"),
        ("管理看板", "POST", "/api/admin/dashboard/dispatch-requests", "提交派车申请"),
        ("管理看板", "POST", "/api/admin/dashboard/dispatch-requests/{requestId}/review", "审核派车申请"),
        ("管理看板", "GET", "/api/admin/dashboard/maintenance-requests", "维保申请列表"),
        ("管理看板", "POST", "/api/admin/dashboard/maintenance-requests", "提交维保申请"),
        ("管理看板", "POST", "/api/admin/dashboard/maintenance-requests/{requestId}/review", "审核维保申请"),
        ("管理看板", "GET", "/api/admin/dashboard/vehicles/brand-logos", "品牌 Logo 配置"),
        ("管理看板", "GET", "/api/admin/dashboard/notices", "公告列表"),
        ("管理看板", "GET", "/api/admin/dashboard/notices/display-limit", "公告展示条数配置"),
        ("管理看板", "GET", "/api/admin/dashboard/tenant-home-video", "租客首页视频配置"),
        ("管理看板", "POST", "/api/admin/dashboard/users", "新增用户"),
        ("管理看板", "POST", "/api/admin/dashboard/users/{userId}/status", "更新用户状态"),
        ("管理看板", "POST", "/api/admin/dashboard/stores", "新增门店"),
        ("管理看板", "POST", "/api/admin/dashboard/vehicles", "新增/保存车辆"),
        ("管理看板", "POST", "/api/admin/dashboard/vehicles/brand-logo/replace", "按品牌替换 Logo"),
        ("管理看板", "POST", "/api/admin/dashboard/vehicles/upload", "车辆图片上传"),
        ("管理看板", "POST", "/api/admin/dashboard/tenant-home-video/upload", "首页视频上传"),
        ("管理看板", "POST", "/api/admin/dashboard/notices", "新增/保存公告"),
        ("管理看板", "POST", "/api/admin/dashboard/notices/{noticeId}/status", "公告上下架"),
        ("管理看板", "POST", "/api/admin/dashboard/notices/display-limit", "设置公告展示条数"),
        ("管理看板", "POST", "/api/admin/dashboard/tenant-home-video", "保存首页视频配置"),
        ("管理看板", "GET", "/api/admin/dashboard/system-intro", "系统介绍文案"),
        ("管理看板", "POST", "/api/admin/dashboard/system-intro", "保存系统介绍"),
        ("管理看板", "POST", "/api/admin/dashboard/system/maintenance", "系统维护模式开关"),
    ]

    table = doc.add_table(rows=1, cols=4)
    table.style = "Table Grid"
    h = table.rows[0].cells
    h[0].text = "模块"
    h[1].text = "方法"
    h[2].text = "路径"
    h[3].text = "说明"
    for mod, method, path, desc in endpoints:
        row = table.add_row().cells
        row[0].text = mod
        row[1].text = method
        row[2].text = path
        row[3].text = desc

    add_heading(doc, "3. 请求与响应说明", level=1)
    doc.add_paragraph("Content-Type：除文件上传外，请求体一般为 application/json。", style="List Bullet")
    doc.add_paragraph("校验失败：HTTP 400，message 中返回字段错误说明。", style="List Bullet")
    doc.add_paragraph("业务异常：HTTP 400；未找到资源：HTTP 404；服务器错误：HTTP 500。", style="List Bullet")
    doc.add_paragraph("具体请求体字段名与类型以各 Controller 的 *Request 记录类及前端调用为准。", style="List Bullet")

    add_heading(doc, "4. 与代码的对应关系", level=1)
    doc.add_paragraph(
        "接口实现位于包 com.r304.carrental.controller 下各 *Controller.java；"
        "业务逻辑在 service.impl；数据访问在 repository。"
    )

    return doc


def main() -> None:
    desktop = os.path.join(os.environ.get("USERPROFILE", "."), "Desktop")
    os.makedirs(desktop, exist_ok=True)

    name_cn_db = "\u53c1\u96f6\u8086\u6c7d\u8f66\u79df\u8d41\u7cfb\u7edf\uff082\uff09\u6570\u636e\u5e93\u8868\u4e0eSQL\u8bf4\u660e.docx"
    name_cn_api = "\u53c1\u96f6\u8086\u6c7d\u8f66\u79df\u8d41\u7cfb\u7edf\uff083\uff09\u63a5\u53e3\u8bf4\u660e\u6587\u6863.docx"
    path_cn_db = os.path.join(desktop, name_cn_db)
    path_cn_api = os.path.join(desktop, name_cn_api)

    build_db_doc().save(path_cn_db)
    build_api_doc().save(path_cn_api)
    print("Wrote:", path_cn_db)
    print("Wrote:", path_cn_api)


if __name__ == "__main__":
    main()
