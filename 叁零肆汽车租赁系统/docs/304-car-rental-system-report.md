# 叁零肆租车系统（304 Car Rental）系统报告与说明书

## 1. 项目概述

### 1.1 项目名称

叁零肆租车系统（304 Car Rental）

### 1.2 项目定位

本系统面向豪车租赁业务场景，围绕“租客端下单租车、店员端门店运营、管理员端综合管理”三类角色构建完整业务闭环。系统采用前后端分离架构，覆盖车辆展示、手机号登录即注册、订单创建、支付占位、还车结算、资产调度、财务导出与后台管理等核心能力。

### 1.3 建设目标

- 建设一套独立自研的租车业务系统
- 支持三端协同：租客端、店员端、管理员端
- 满足课程设计/项目答辩场景下的完整业务展示需求
- 为后续继续扩展支付、鉴权、审核、真实地图服务留出清晰接口

## 2. 开发红线落实说明

本系统严格遵守以下开发约束：

1. 前端使用 `Vue3 + Composition API + <script setup>`
2. 未使用第三方脚手架自带的前端皮肤、组件库封装或后端 Excel 工具类
3. 素材路径采用自定义目录，如 `r304-car-rental-web/src/assets/video/home.mp4`
4. 车辆状态、订单状态通过数据库字典表 `ae_dict` 维护
5. 财务导出与导入由 `Apache POI` 手写实现
6. 普通用户支持手机号“登录即注册”
7. 项目结构已按可提交到 `Gitee` 的方式整理
8. 数据库业务表超过 5 张，且存在清晰主外键/逻辑关联

## 3. 总体架构设计

### 3.1 架构模式

系统采用前后端分离架构：

- 前端：`Vue3 + Element Plus + Vite`
- 后端：`Spring Boot 3`
- 数据库：`MySQL 8.x`
- Excel 导出：`Apache POI`
- 地图能力：高德地图 Web 服务 API / JS API

### 3.2 目录结构

```text
db/                              数据库脚本
docs/                            系统报告与说明书
r304-car-rental-web/             Vue3 前端工程
r304-car-rental-server/          Spring Boot 后端（src、pom.xml）
README.md                        启动说明与接口概览
```

### 3.3 三端角色划分

#### 租客端

- 浏览车辆、筛选与对比
- 手机号注册/登录、演示短信验证码、找回密码
- 实名认证、车辆收藏（首页/详情/收藏页）
- 提交订单、模拟支付、待支付订单取消
- 我的订单：还车申请、罚金缴纳

#### 店员端

- 查看门店地图
- 查看门店库存
- 查看车辆状态
- 执行资产调度

#### 管理员端

- 查看运营总览
- 订单/财务管理（支持 `page`、`pageSize` 分页筛选）
- 查看并维护用户、门店、车辆
- 财务 Excel 导出/导入、派车/维保审批

## 4. 技术选型说明

### 4.1 前端技术

- `Vue 3`
- `Vue Router`
- `Element Plus`
- `Axios`
- `Vite`

选型原因：

- Vue3 组合式 API 适合当前中小型业务系统拆分逻辑
- Element Plus 能快速构建管理后台与弹窗交互
- Vite 启动快，适合课程项目快速开发

### 4.2 后端技术

- `Spring Boot 3.3.x`
- `Spring JDBC`
- `MySQL Connector`
- `Apache POI`
- `RestClient / WebFlux`

选型原因：

- Spring Boot 适合快速搭建 REST API
- Spring JDBC 足以支撑当前项目，结构简单，易于理解
- Apache POI 满足手写 Excel 导出要求

## 5. 数据库设计说明

### 5.1 核心业务表

系统已设计并实现以下核心表：

- `ae_dict`：字典表
- `ae_user`：用户表
- `ae_store`：门店表
- `ae_vehicle`：车辆表
- `ae_order`：订单表
- `ae_check`：核验单表
- `ae_finance`：财务表

### 5.2 字典设计

#### 车辆状态字典

- `0`：待租
- `1`：已租
- `2`：待调配
- `3`：回港中

#### 订单状态字典

- `0`：待支付
- `1`：待取车
- `2`：租赁中
- `3`：待核验
- `4`：已完成
- `5`：已取消

#### 其他字典

- `remote_fee_price`：异地还车每公里单价

### 5.3 表关系

- `ae_vehicle.store_id -> ae_store.id`
- `ae_order.user_id -> ae_user.id`
- `ae_order.vehicle_id -> ae_vehicle.id`
- `ae_order.pickup_store_id -> ae_store.id`
- `ae_order.return_store_id -> ae_store.id`
- `ae_check.order_id -> ae_order.id`
- `ae_finance.order_id -> ae_order.id`

### 5.4 数据库脚本位置

- `db/51a_01.sql`

## 6. 核心业务流程说明

### 6.1 手机号登录即注册

流程说明：

1. 用户在租客端输入手机号
2. 前端请求 `/api/auth/phone-login`
3. 后端查询 `ae_user`
4. 若手机号不存在，则自动插入一条 `role=user` 的普通用户记录
5. 返回用户基础信息给前端，并在前端本地持久化会话

实现位置：

- 后端：[AuthController.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/controller/AuthController.java)
- 服务：[AuthServiceImpl.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/AuthServiceImpl.java)

### 6.2 租客下单流程

流程说明：

1. 租客浏览车辆列表
2. 点击“立即预订”打开下单弹窗
3. 输入取车时间、还车时间、还车门店、租赁天数等信息
4. 前端调用 `/api/tenant/vehicles/orders`
5. 后端生成订单号并写入 `ae_order`
6. 订单初始状态设为 `待支付`

实现位置：

- 前端：[BookingDialog.vue](/D:/大三/豪车租赁管理系统/r304-car-rental-web/src/components/BookingDialog.vue)
- 后端：[TenantOrderServiceImpl.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/TenantOrderServiceImpl.java)

### 6.3 支付占位流程

流程说明：

1. 租客在“我的订单”中查看 `待支付` 订单
2. 点击“立即支付”
3. 前端请求 `/api/tenant/vehicles/orders/{orderId}/pay`
4. 后端将订单状态更新为 `待取车`
5. 同时写入或更新 `ae_finance`

说明：

当前为模拟支付流程，主要用于打通业务闭环，后续可替换为真实支付渠道。

### 6.4 还车结算流程

流程说明：

1. 店员/系统对订单执行还车结算
2. 判断是否异地还车
3. 若异地还车，则调用高德路线服务或模拟距离算法
4. 根据字典中的异地费单价计算 `remote_fee`
5. 累加定损金额
6. 更新订单应收金额、财务信息和核验单
7. 将车辆状态切换为 `待调配`

实现位置：

- [SettlementServiceImpl.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/SettlementServiceImpl.java)

### 6.5 资产调度流程

支持两种调度动作：

- `STAY`：车辆留在当前/目标门店，状态更新为 `待调配`
- `RETURN`：车辆不立即入库，标记为 `回港中`

实现位置：

- [AssetDispatchServiceImpl.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/AssetDispatchServiceImpl.java)

## 7. 前端页面说明

### 7.1 角色入口页

页面位置：

- [PortalHomeView.vue](/D:/大三/豪车租赁管理系统/r304-car-rental-web/src/views/PortalHomeView.vue)

功能：

- 统一展示三端入口
- 支持进入租客端、店员端、管理员端
- 配合本地会话实现基础角色路由控制

### 7.2 租客首页

页面位置：

- [TenantHomeView.vue](/D:/大三/豪车租赁管理系统/r304-car-rental-web/src/views/TenantHomeView.vue)

特点：

- 全屏视频背景
- 右上角透明登录按钮
- 车辆卡片展示
- 对比篮子悬浮组件
- 多车对比弹窗
- 立即预订弹窗

### 7.3 租客订单页

页面位置：

- [TenantOrdersView.vue](/D:/大三/豪车租赁管理系统/r304-car-rental-web/src/views/TenantOrdersView.vue)

功能：

- 查看当前用户订单
- 显示订单状态、门店、金额、租赁时间
- 对待支付订单发起支付占位流程

### 7.4 店员端首页

页面位置：

- [StaffDashboardView.vue](/D:/大三/豪车租赁管理系统/r304-car-rental-web/src/views/StaffDashboardView.vue)

特点：

- 深色科技风设计
- 高德地图 JS API Marker 渲染
- 门店库存展示
- 车辆状态筛选
- 调度弹窗入口

### 7.5 管理员端首页

页面位置：

- [AdminDashboardView.vue](/D:/大三/豪车租赁管理系统/r304-car-rental-web/src/views/AdminDashboardView.vue)

功能：

- 运营总览看板
- 订单管理
- 财务管理
- 用户管理
- 门店管理
- 车辆管理
- 财务导出入口

## 8. 后端接口说明

### 8.1 认证与租客能力

- `POST /api/auth/phone-login`
- `GET /api/tenant/vehicles`
- `POST /api/tenant/vehicles/orders`
- `GET /api/tenant/vehicles/orders/{userId}`
- `POST /api/tenant/vehicles/orders/{orderId}/pay`

### 8.2 店员能力

- `GET /api/staff/stores/map`
- `POST /api/vehicles/{vehicleId}/asset-location`
- `POST /api/orders/{orderId}/return-settlement`

### 8.3 管理员能力

- `GET /api/admin/dashboard`
- `GET /api/admin/dashboard/orders`
- `GET /api/admin/dashboard/finances`
- `GET /api/admin/dashboard/users`
- `GET /api/admin/dashboard/stores`
- `GET /api/admin/dashboard/vehicles`
- `POST /api/admin/dashboard/users`
- `POST /api/admin/dashboard/users/{userId}/status`
- `POST /api/admin/dashboard/stores`
- `POST /api/admin/dashboard/vehicles`

### 8.4 财务导出

- `GET /api/finances/export`

## 9. Excel 导出与导入说明

系统按要求手写实现了财务导出功能。

实现位置：

- [FinanceExportServiceImpl.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/FinanceExportServiceImpl.java)
- [FinanceImportServiceImpl.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/FinanceImportServiceImpl.java)

实现特点：

- 直接使用 `Apache POI`
- 手动创建 `Workbook`
- 手动创建表头、样式与数据行
- 导入按「财务 ID」回写已存在记录，并与导出表头对齐校验
- 未调用任何第三方脚手架附带的 Excel 工具类

## 10. 高德地图能力说明

### 10.1 后端结算距离

后端异地结算优先调用高德驾驶路线服务，若未配置 key 或接口失败，则自动回退为经纬度模拟距离算法。

实现位置：

- [AmapDistanceService.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/AmapDistanceService.java)
- [MockAmapDistanceService.java](/D:/大三/豪车租赁管理系统/r304-car-rental-server/src/main/java/com/r304/carrental/service/impl/MockAmapDistanceService.java)

### 10.2 前端地图展示

店员端通过高德地图 JS API 加载地图，并根据后端返回的门店经纬度渲染 Marker。

## 11. 登录态与权限控制说明

系统采用**前后端协同鉴权**：

- 登录成功后后端签发 `login_token`，前端以 `Authorization: Bearer <token>` 访问受保护接口
- `UserAuthInterceptor` 校验租客/管理员 Token 与账号状态
- 前端 `sessionStorage` 保存会话，`Vue Router` 做路由级角色校验
- 租客订单、收藏等页面需登录；店员/管理端接口按角色隔离
- 接口限流：登录、短信、注册、找回密码等路径按 IP/手机号限频（HTTP 429）

演示账号见项目根目录 `README.md`。

## 12. 项目亮点总结

### 12.1 业务完整度较高

本系统并非单纯做页面展示，而是贯通了：

- 登录注册
- 看车与对比
- 下单
- 支付占位
- 还车结算
- 资产调度
- 财务入账
- Excel 导出与导入
- 三端角色管理

### 12.2 技术栈独立

- 命名与包结构围绕租车业务域
- 管理端为深色主题自研样式
- 财务报表导出与导入均为手写 POI 逻辑

### 12.3 可扩展性明确

当前代码结构已具备后续扩展空间，可继续添加：

- 真实短信网关与支付渠道（当前为演示短信 + 模拟支付）
- 验证码持久化（Redis/数据库，当前为内存 Map）
- 用户/车辆/门店全量列表分页（订单、财务已分页）
- 管理员实名审核工作流
- 多图核验与操作审计日志

## 13. 当前已知限制

1. 支付为模拟流程，未接微信/支付宝等第三方
2. 短信为演示模式，验证码存在服务端内存，重启后失效
3. 管理端用户/车辆等列表仍为全量加载；订单、财务已支持分页
4. 部分首页视频、车辆图为演示素材，可按需替换
5. `uploads/` 上传资源需随部署一并备份

## 14. 后续优化建议

### 14.1 短期优化

- 管理端用户/车辆列表分页与表单校验增强
- 验证码落 Redis 或数据库，避免重启丢失
- 同步更新答辩 PPT 与演示脚本（账号、主流程）

### 14.2 中期优化

- 接入真实支付与短信（按课程/上线要求）
- 管理员实名审核、订单风控规则
- 高德 Key 环境化配置与运维文档

### 14.3 长期优化

- 操作审计、多图核验、调度中心大屏
- 自动化接口测试与 CI 构建

## 15. 结论

叁零肆租车系统目前已完成一个具备完整展示与业务闭环能力的三端租车平台雏形。系统遵循既定开发红线，技术选型清晰，数据库结构完整，前后端职责明确，业务链路覆盖了租赁系统的关键核心过程，具备课程设计展示、功能演示与后续继续深化开发的良好基础。
