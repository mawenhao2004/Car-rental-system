# 304 Car Rental / 叁零肆租车系统

Spring Boot 后端 + Vue3 前端 + MySQL（库名固定为 **`51a_01`**）。

## 目录结构

| 路径 | 说明 |
|------|------|
| `db/51a_01.sql` | **唯一**初始化脚本（可重复执行，会先删库再建） |
| `db/README.md` | 数据库脚本说明 |
| `tools/init-database.ps1` | Windows 一键执行 `51a_01.sql`；`-RepairOnly` 仅修编码 |
| `r304-car-rental-server/` | Spring Boot 后端（`mvn spring-boot:run`） |
| `r304-car-rental-web/` | Vue3 前端（租客 / 店员 / 管理端） |

> 若仓库中仍存在旧的 `frontend/` 目录，请关闭 Vite 与 IDE 占用后手动删除，统一使用 `r304-car-rental-web/`。

## 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.x
- Node.js 18+（前端）

默认数据库连接见 `r304-car-rental-server/src/main/resources/application.yml`（可按本机修改用户名密码）。

## 快速启动

### 1. 初始化数据库

```powershell
.\tools\init-database.ps1
```

或在 MySQL 中执行 `db/51a_01.sql`（请先 `SET NAMES utf8mb4`）。脚本会先 `DROP DATABASE` 再重建，**本地数据会清空**。

**已有库仅乱码、不想删数据**：`.\tools\init-database.ps1 -RepairOnly`（见 `db/legacy/`）。

历史增量脚本已并入 `51a_01.sql`，见 `db/legacy/`。

### 2. 启动后端

```bash
cd r304-car-rental-server
mvn spring-boot:run
```

默认：`http://localhost:8080`

### 3. 启动前端

```bash
cd r304-car-rental-web
npm install
npm run dev
```

默认：`http://localhost:5173`

## 演示账号

| 角色 | 账号 | 密码 | 入口 |
|------|------|------|------|
| 租客 | `13900000001` | `Staff@123` | `/tenant` → 登录/注册 |
| 管理员 | `admin` | `admin123456` | `/admin` |
| 店员 | `staff_pudu` 等 | `Staff@123` | `/staff` |

短信验证码为**演示模式**：注册/找回密码接口会返回 `demoCode`（配置见 `r304.sms.provider: demo`）。

## 前端路由

| 路径 | 说明 |
|------|------|
| `/` | 三端入口 |
| `/tenant` | 租客首页（车辆列表） |
| `/tenant/vehicles/:id` | 车辆详情（含收藏星标） |
| `/tenant/favorites` | 我的收藏（需登录） |
| `/tenant/orders` | 我的订单（需登录） |
| `/staff` | 店员工作台 |
| `/admin` | 管理后台 |

## 鉴权说明

- 租客、管理员接口使用 **Bearer Token**（登录后返回 `token`，前端保存在 `sessionStorage`）。
- 请求头：`Authorization: Bearer <token>`。
- 受保护示例：`/api/tenant/**`（除公开浏览车辆等）、`/api/admin/**`。
- 旧版 `X-Admin-User-Id` 头已废弃。

## 高德地图（可选）

**后端**异地费距离（`r304-car-rental-server/src/main/resources/application.yml`）：

```yml
r304:
  amap:
    enabled: true
    key: 你的高德Web服务Key
```

**前端**店员地图（`r304-car-rental-web/.env`）：

```env
VITE_AMAP_JS_KEY=你的高德JSAPIKey
```

未配置时后端使用经纬度模拟距离。

## 已实现能力（摘要）

### 租客端

- 手机号注册/登录、实名认证、演示短信验证码、找回密码
- 车辆筛选、对比、收藏（首页/详情/收藏页）、下单、模拟支付
- **待支付订单可取消**
- 我的订单：支付、申请还车、缴纳罚金

### 店员端

- 门店地图、库存、取车确认、还车审核、结算、资产调度（日志入库）

### 管理端

- 运营看板、用户/门店/车辆/订单/财务 CRUD、Excel 导出
- 订单/财务列表支持分页（`page`、`pageSize`，默认每页 20 条）

## 常用 API

### 认证

- `POST /api/auth/phone-login` — 租客登录
- `POST /api/auth/phone-register` — 注册（需短信码）
- `POST /api/auth/sms/send` — 发送注册验证码（演示返回 `demoCode`）
- `POST /api/auth/sms/send-for-reset` — 找回密码验证码
- `POST /api/auth/password-reset` — 重置密码
- `POST /api/auth/admin-login` — 管理员登录
- `POST /api/auth/staff-login` — 店员登录

### 租客

- `GET /api/tenant/vehicles` — 车辆列表
- `GET /api/tenant/vehicles/item/{id}` — 车辆详情
- `GET /api/tenant/favorites/vehicles` — 收藏车辆列表
- `POST /api/tenant/favorites/{vehicleId}/toggle` — 收藏/取消
- `POST /api/tenant/vehicles/orders` — 创建订单
- `GET /api/tenant/vehicles/orders/me` — 我的订单
- `POST /api/tenant/vehicles/orders/{orderId}/pay` — 模拟支付
- `POST /api/tenant/vehicles/orders/{orderId}/cancel` — 取消待支付订单

### 管理 / 店员

- `GET /api/admin/dashboard/orders?page=1&pageSize=20` — 订单分页（返回 `items/total/page/pageSize`）
- `GET /api/admin/dashboard/finances?page=1&pageSize=20` — 财务分页
- `GET /api/admin/dashboard` — 看板
- `GET /api/staff/stores/map` — 门店地图数据
- `POST /api/orders/{orderId}/return-settlement` — 还车结算

完整接口以各 `*Controller.java` 为准。

## 上传与备份

车辆封面、品牌 Logo 等位于项目根目录 `uploads/`（后端从 `r304-car-rental-server` 运行时通过 `../uploads` 访问），换机部署时请一并备份。

## 协作

代码可推送到 Gitee：`git remote add origin <仓库地址>` 后 `git push`。
