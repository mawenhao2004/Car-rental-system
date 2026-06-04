# 数据库脚本说明

## 唯一 SQL 文件

| 文件 | 用途 |
|------|------|
| **`51a_01.sql`** | 删库重建 `51a_01`，含全部表结构、演示数据与字符集校验，**可重复执行** |

已合并的历史脚本（无需再单独执行）：

- `migrate_production_auth.sql` — 登录 Token、`ae_dispatch_log`、`staff_checker_id`
- `migrate_vehicle_favorite.sql` — 租客收藏表
- `migrate_store_close.sql` — 门店关店字段
- `seed_tenant_passwords.sql` — 演示租客密码
- `fix_ae_dict_value_500.sql` — `ae_dict.value` 扩至 VARCHAR(500)
- `repair_encoding.sql` — 字符集校验（已作为附录并入主脚本末尾）

## 执行方式

### 推荐（Windows）

```powershell
cd 项目根目录
.\tools\init-database.ps1
```

### MySQL 客户端 / Navicat

1. 连接 MySQL（无需先选库）
2. 执行：

```sql
SET NAMES utf8mb4;
source D:/你的路径/叁零肆汽车租赁系统/db/51a_01.sql;
```

### 命令行

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/51a_01.sql
```

## 中文乱码

全新安装直接执行 `51a_01.sql` 即可（UTF-8 种子数据）。

若**已有库**出现乱码，建议重新执行 `51a_01.sql` 全量重建（会清空业务数据）。

## 演示账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | admin123456 |
| 租客 | 13900000001 | Staff@123 |
| 店员 | staff_pudu 等 | Staff@123 |
