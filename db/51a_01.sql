-- =====================================================
-- 304 Car Rental / 叁零肆租车系统
-- 数据库唯一初始化脚本（可重复执行）
--
-- 数据库：MySQL 8.x，库名 51a_01，字符集 utf8mb4
--
-- 本文件为项目唯一 SQL 脚本，已整合以下历史文件的全部内容：
--   migrate_production_auth.sql   登录 Token / ae_dispatch_log / staff_checker_id
--   migrate_vehicle_favorite.sql  租客收藏表 ae_vehicle_favorite
--   migrate_store_close.sql       门店关店 closed_at / close_reason
--   seed_tenant_passwords.sql     演示租客密码 Staff@123
--   fix_ae_dict_value_500.sql     ae_dict.value VARCHAR(500)（Logo/站点 URL）
-- 重复执行会先 DROP DATABASE 再重建（所有业务数据清空）。
--
-- 执行方式：
--   PowerShell:  .\tools\init-database.ps1
--   MySQL 客户端:  source 本文件路径;  （先 SET NAMES utf8mb4）
--   命令行:  mysql -u root -p --default-character-set=utf8mb4 < db/51a_01.sql
--
-- 若已有库中文乱码，建议直接重新执行本脚本（会清空数据）或联系维护人员。
-- =====================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS `51a_01`;
CREATE DATABASE `51a_01` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `51a_01`;

SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================
-- 表清理
-- =====================================================
DROP TABLE IF EXISTS `ae_finance`;
DROP TABLE IF EXISTS `ae_vehicle_favorite`;
DROP TABLE IF EXISTS `ae_notice`;
DROP TABLE IF EXISTS `ae_return_request`;
DROP TABLE IF EXISTS `ae_dispatch_request`;
DROP TABLE IF EXISTS `ae_maintenance_request`;
DROP TABLE IF EXISTS `ae_vehicle_cost`;
DROP TABLE IF EXISTS `ae_store_business_log`;
DROP TABLE IF EXISTS `ae_dispatch_log`;
DROP TABLE IF EXISTS `ae_check`;
DROP TABLE IF EXISTS `ae_order`;
DROP TABLE IF EXISTS `ae_vehicle`;
DROP TABLE IF EXISTS `ae_staff`;
DROP TABLE IF EXISTS `ae_store`;
DROP TABLE IF EXISTS `ae_user`;
DROP TABLE IF EXISTS `ae_dict`;

-- =====================================================
-- 1. ae_dict 字典表
-- 维护车辆状态、订单状态等业务字典
-- 唯一约束：同一 type 下 value 不可重复
-- =====================================================
CREATE TABLE `ae_dict` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `type` VARCHAR(50) NOT NULL COMMENT '字典类型，如 vehicle_status / order_status',
  `label` VARCHAR(100) NOT NULL COMMENT '字典标签',
  `value` VARCHAR(500) NOT NULL COMMENT '字典值（状态码/URL/配置项等）',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_dict_type_value` (`type`, `value`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典表';

-- =====================================================
-- 2. ae_user 用户表
-- role：admin / user
-- 支持手机号登录即注册
-- =====================================================
CREATE TABLE `ae_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role` VARCHAR(20) NOT NULL COMMENT '角色：admin/user',
  `admin_type` VARCHAR(20) NOT NULL DEFAULT 'SYSTEM' COMMENT '管理员类型：SYSTEM/STORE',
  `store_id` BIGINT DEFAULT NULL COMMENT '门店管理员绑定门店ID',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号，登录账号',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `real_name_status` TINYINT NOT NULL DEFAULT 0 COMMENT '实名状态：0-未实名，1-已实名',
  `id_card` VARCHAR(30) DEFAULT NULL COMMENT '身份证号',
  `password_hash` VARCHAR(255) DEFAULT NULL COMMENT '密码哈希，短信登录可为空',
  `login_token` VARCHAR(64) DEFAULT NULL COMMENT '当前会话令牌',
  `login_token_expires_at` DATETIME DEFAULT NULL COMMENT '令牌绝对过期时间',
  `last_active_time` DATETIME DEFAULT NULL COMMENT '最后活动时间（30天未活动失效）',
  `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '账号状态：1-正常，0-禁用',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_user_phone_role` (`phone`, `role`),
  KEY `idx_ae_user_role` (`role`),
  KEY `idx_ae_user_admin_type` (`admin_type`),
  KEY `idx_ae_user_store_id` (`store_id`),
  KEY `idx_ae_user_real_name_status` (`real_name_status`),
  KEY `idx_ae_user_login_token` (`login_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================================================
-- 3. ae_store 门店表
-- 含地址与经纬度字段，用于地图选店和异地还车
-- =====================================================
CREATE TABLE `ae_store` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_name` VARCHAR(100) NOT NULL COMMENT '门店名称',
  `contact_name` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `province` VARCHAR(50) DEFAULT NULL COMMENT '省',
  `city` VARCHAR(50) DEFAULT NULL COMMENT '市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区',
  `address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `lng` DECIMAL(10,7) NOT NULL COMMENT '经度',
  `lat` DECIMAL(10,7) NOT NULL COMMENT '纬度',
  `business_hours` VARCHAR(100) DEFAULT NULL COMMENT '营业时间',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '门店状态：1-营业，0-停用/暂停，2-已永久关闭',
  `closed_at` DATETIME DEFAULT NULL COMMENT '永久关闭时间',
  `close_reason` VARCHAR(500) DEFAULT NULL COMMENT '关闭原因',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_ae_store_status` (`status`),
  KEY `idx_ae_store_city` (`city`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店表';

-- =====================================================
-- 3b. ae_staff 店员账号（一店一员，由管理员分配，不参与租客注册）
-- =====================================================
CREATE TABLE `ae_staff` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` BIGINT DEFAULT NULL COMMENT '所属门店ID，可为空表示未发放',
  `username` VARCHAR(50) NOT NULL COMMENT '店员登录账号',
  `password_hash` VARCHAR(255) NOT NULL COMMENT 'BCrypt 密码哈希',
  `login_token` VARCHAR(64) DEFAULT NULL COMMENT '当前会话令牌',
  `login_token_expires_at` DATETIME DEFAULT NULL COMMENT '令牌过期时间',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1-正常，0-禁用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_staff_store_id` (`store_id`),
  UNIQUE KEY `uk_ae_staff_username` (`username`),
  CONSTRAINT `fk_ae_staff_store_id` FOREIGN KEY (`store_id`) REFERENCES `ae_store` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店员账号表';

-- =====================================================
-- 3c. ae_dispatch_log 店员调度记录
-- =====================================================
CREATE TABLE `ae_dispatch_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` BIGINT NOT NULL COMMENT '所属门店ID',
  `staff_id` BIGINT DEFAULT NULL COMMENT '操作店员ID',
  `vehicle_id` BIGINT DEFAULT NULL COMMENT '车辆ID',
  `plate_no` VARCHAR(20) DEFAULT NULL COMMENT '车牌号',
  `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
  `model_name` VARCHAR(100) DEFAULT NULL COMMENT '车型',
  `action_text` VARCHAR(100) DEFAULT NULL COMMENT '调度动作描述',
  `target_store_id` BIGINT DEFAULT NULL COMMENT '目标门店ID',
  `target_store_name` VARCHAR(100) DEFAULT NULL COMMENT '目标门店名称',
  `order_id` BIGINT DEFAULT NULL COMMENT '关联订单ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  PRIMARY KEY (`id`),
  KEY `idx_ae_dispatch_log_store_time` (`store_id`, `create_time`),
  KEY `idx_ae_dispatch_log_staff_id` (`staff_id`),
  CONSTRAINT `fk_ae_dispatch_log_store_id`
    FOREIGN KEY (`store_id`) REFERENCES `ae_store` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_ae_dispatch_log_staff_id`
    FOREIGN KEY (`staff_id`) REFERENCES `ae_staff` (`id`)
    ON UPDATE RESTRICT ON DELETE SET NULL,
  CONSTRAINT `fk_ae_dispatch_log_vehicle_id`
    FOREIGN KEY (`vehicle_id`) REFERENCES `ae_vehicle` (`id`)
    ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店员调度记录';

-- =====================================================
-- 4. ae_vehicle 车辆表
-- 关联门店 ae_store.id
-- status 对应字典 ae_dict.type = vehicle_status
-- 字典值：
-- 0-待租, 1-已租, 2-待调配, 3-回港中
-- =====================================================
CREATE TABLE `ae_vehicle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vehicle_no` VARCHAR(50) NOT NULL COMMENT '车辆编号/内部编码',
  `plate_no` VARCHAR(20) NOT NULL COMMENT '车牌号',
  `brand` VARCHAR(50) NOT NULL COMMENT '品牌',
  `series` VARCHAR(50) DEFAULT NULL COMMENT '车系',
  `model_name` VARCHAR(100) NOT NULL COMMENT '车型名称',
  `color` VARCHAR(30) DEFAULT NULL COMMENT '颜色',
  `seat_count` INT DEFAULT NULL COMMENT '座位数',
  `transmission` VARCHAR(20) DEFAULT NULL COMMENT '变速箱类型',
  `fuel_type` VARCHAR(20) DEFAULT NULL COMMENT '能源类型',
  `daily_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '日租金',
  `deposit_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '押金',
  `store_id` BIGINT DEFAULT NULL COMMENT '所属门店ID，可为空表示未发放',
  `status` VARCHAR(50) NOT NULL COMMENT '车辆状态字典值',
  `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '车辆封面图路径',
  `brand_logo` VARCHAR(255) DEFAULT NULL COMMENT '品牌logo：预设slug(mercedes等)或上传URL',
  `mileage_total` DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计里程(km)',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_vehicle_vehicle_no` (`vehicle_no`),
  UNIQUE KEY `uk_ae_vehicle_plate_no` (`plate_no`),
  KEY `idx_ae_vehicle_store_id` (`store_id`),
  KEY `idx_ae_vehicle_status` (`status`),
  KEY `idx_ae_vehicle_store_status` (`store_id`, `status`),
  CONSTRAINT `fk_ae_vehicle_store_id`
    FOREIGN KEY (`store_id`) REFERENCES `ae_store` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆表';

-- =====================================================
-- 4b. ae_vehicle_favorite 租客收藏
-- =====================================================
CREATE TABLE `ae_vehicle_favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '租客用户ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_vehicle_favorite_user_vehicle` (`user_id`, `vehicle_id`),
  KEY `idx_ae_vehicle_favorite_user_id` (`user_id`),
  KEY `idx_ae_vehicle_favorite_vehicle_id` (`vehicle_id`),
  CONSTRAINT `fk_ae_vehicle_favorite_user_id`
    FOREIGN KEY (`user_id`) REFERENCES `ae_user` (`id`)
    ON UPDATE RESTRICT ON DELETE CASCADE,
  CONSTRAINT `fk_ae_vehicle_favorite_vehicle_id`
    FOREIGN KEY (`vehicle_id`) REFERENCES `ae_vehicle` (`id`)
    ON UPDATE RESTRICT ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租客车辆收藏';

-- =====================================================
-- 5. ae_order 订单表
-- 关联：
-- user_id -> ae_user.id
-- vehicle_id -> ae_vehicle.id
-- pickup_store_id -> ae_store.id
-- return_store_id -> ae_store.id
-- order_status 对应字典 ae_dict.type = order_status
-- =====================================================
CREATE TABLE `ae_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(50) NOT NULL COMMENT '订单编号',
  `user_id` BIGINT NOT NULL COMMENT '下单用户ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `pickup_store_id` BIGINT NOT NULL COMMENT '取车门店ID',
  `return_store_id` BIGINT NOT NULL COMMENT '还车门店ID',
  `order_status` VARCHAR(50) NOT NULL COMMENT '订单状态字典值',
  `pickup_time` DATETIME NOT NULL COMMENT '预计取车时间',
  `return_time` DATETIME NOT NULL COMMENT '预计还车时间',
  `actual_pickup_time` DATETIME DEFAULT NULL COMMENT '实际取车时间',
  `actual_return_time` DATETIME DEFAULT NULL COMMENT '实际还车时间',
  `rent_days` INT NOT NULL DEFAULT 1 COMMENT '租赁天数',
  `daily_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '下单时日租金快照',
  `base_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '基础租金',
  `remote_fee` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '异地费',
  `deposit_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '押金',
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  `damage_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '定损金额',
  `payable_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '应收金额',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '订单备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_order_order_no` (`order_no`),
  KEY `idx_ae_order_user_id` (`user_id`),
  KEY `idx_ae_order_vehicle_id` (`vehicle_id`),
  KEY `idx_ae_order_pickup_store_id` (`pickup_store_id`),
  KEY `idx_ae_order_return_store_id` (`return_store_id`),
  KEY `idx_ae_order_status` (`order_status`),
  KEY `idx_ae_order_user_create_time` (`user_id`, `create_time`),
  KEY `idx_ae_order_vehicle_time` (`vehicle_id`, `pickup_time`, `return_time`),
  KEY `idx_ae_order_pickup_store_time` (`pickup_store_id`, `pickup_time`),
  KEY `idx_ae_order_return_store_time` (`return_store_id`, `return_time`),
  KEY `idx_ae_order_status_create_time` (`order_status`, `create_time`),
  CONSTRAINT `fk_ae_order_user_id`
    FOREIGN KEY (`user_id`) REFERENCES `ae_user` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_ae_order_vehicle_id`
    FOREIGN KEY (`vehicle_id`) REFERENCES `ae_vehicle` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_ae_order_pickup_store_id`
    FOREIGN KEY (`pickup_store_id`) REFERENCES `ae_store` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_ae_order_return_store_id`
    FOREIGN KEY (`return_store_id`) REFERENCES `ae_store` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- =====================================================
-- 6. ae_check 核验单
-- 关联订单和核验人
-- 当前按一单一张最终核验单设计
-- =====================================================
CREATE TABLE `ae_check` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `check_type` VARCHAR(20) NOT NULL DEFAULT 'return' COMMENT '核验类型：pickup/return',
  `start_mileage` DECIMAL(10,2) DEFAULT 0.00 COMMENT '取车时里程(km)',
  `end_mileage` DECIMAL(10,2) DEFAULT 0.00 COMMENT '还车时里程(km)',
  `damage_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '定损金额',
  `damage_desc` VARCHAR(500) DEFAULT NULL COMMENT '损毁描述',
  `damage_image_path` VARCHAR(255) DEFAULT NULL COMMENT '损毁图片路径',
  `staff_checker_id` BIGINT DEFAULT NULL COMMENT '核验店员ID',
  `check_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '核验时间',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_check_order_id` (`order_id`),
  KEY `idx_ae_check_staff_checker_id` (`staff_checker_id`),
  KEY `idx_ae_check_check_time` (`check_time`),
  CONSTRAINT `fk_ae_check_order_id`
    FOREIGN KEY (`order_id`) REFERENCES `ae_order` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_ae_check_staff_checker_id`
    FOREIGN KEY (`staff_checker_id`) REFERENCES `ae_staff` (`id`)
    ON UPDATE RESTRICT ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='核验单表';

-- =====================================================
-- 7. ae_finance 财务表
-- 一笔订单一条财务记录
-- 用于后续导出财务报表
-- =====================================================
CREATE TABLE `ae_finance` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `receivable_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '应收金额',
  `received_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '最终实收金额',
  `refund_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '退款金额',
  `payment_method` VARCHAR(30) DEFAULT NULL COMMENT '支付方式：wechat/alipay/cash/bank',
  `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
  `invoice_status` TINYINT NOT NULL DEFAULT 0 COMMENT '开票状态：0-未开票，1-已开票',
  `finance_status` TINYINT NOT NULL DEFAULT 1 COMMENT '财务状态：1-已入账，0-待确认',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ae_finance_order_id` (`order_id`),
  KEY `idx_ae_finance_payment_time` (`payment_time`),
  KEY `idx_ae_finance_finance_status` (`finance_status`),
  CONSTRAINT `fk_ae_finance_order_id`
    FOREIGN KEY (`order_id`) REFERENCES `ae_order` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='财务表';

-- =====================================================
-- 8. ae_vehicle_cost 车辆成本台账
-- =====================================================
CREATE TABLE `ae_vehicle_cost` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `store_id` BIGINT NOT NULL COMMENT '门店ID',
  `cost_type` VARCHAR(30) NOT NULL COMMENT '成本类型：MAINTAIN/ACCIDENT/OTHER',
  `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '金额',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `cost_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_ae_vehicle_cost_vehicle_id` (`vehicle_id`),
  KEY `idx_ae_vehicle_cost_store_id` (`store_id`),
  KEY `idx_ae_vehicle_cost_cost_time` (`cost_time`),
  CONSTRAINT `fk_ae_vehicle_cost_vehicle_id`
    FOREIGN KEY (`vehicle_id`) REFERENCES `ae_vehicle` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT,
  CONSTRAINT `fk_ae_vehicle_cost_store_id`
    FOREIGN KEY (`store_id`) REFERENCES `ae_store` (`id`)
    ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='车辆成本台账';

-- =====================================================
-- 9. ae_store_business_log 门店营业状态变更日志
-- =====================================================
CREATE TABLE `ae_store_business_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` BIGINT NOT NULL COMMENT '门店ID',
  `staff_id` BIGINT DEFAULT NULL COMMENT '操作店员ID',
  `action` VARCHAR(20) NOT NULL COMMENT '动作：OPEN/PAUSE',
  `action_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '动作时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_store_business_log_store_id` (`store_id`),
  KEY `idx_store_business_log_action_time` (`action_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店营业状态变更日志';

-- =====================================================
-- 10. ae_dispatch_request 门店派车申请表
-- =====================================================
CREATE TABLE `ae_dispatch_request` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` BIGINT NOT NULL COMMENT '申请门店ID',
  `requester_admin_id` BIGINT NOT NULL COMMENT '申请人管理员ID',
  `target_model_name` VARCHAR(120) NOT NULL COMMENT '目标车型关键字',
  `desired_count` INT NOT NULL DEFAULT 1 COMMENT '期望数量',
  `urgency_level` TINYINT NOT NULL DEFAULT 2 COMMENT '紧急程度：1低/2中/3高',
  `reason` VARCHAR(500) NOT NULL COMMENT '申请原因',
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
  `reviewer_admin_id` BIGINT DEFAULT NULL COMMENT '审核人管理员ID',
  `vehicle_id` BIGINT DEFAULT NULL COMMENT '派发车辆ID',
  `reviewer_note` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_dispatch_request_store_id` (`store_id`),
  KEY `idx_dispatch_request_status` (`status`),
  KEY `idx_dispatch_request_create_time` (`create_time`),
  CONSTRAINT `fk_dispatch_request_store_id` FOREIGN KEY (`store_id`) REFERENCES `ae_store` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店派车申请表';

-- =====================================================
-- 11. ae_maintenance_request 维保申请表
-- =====================================================
CREATE TABLE `ae_maintenance_request` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `store_id` BIGINT NOT NULL COMMENT '申请门店ID',
  `requester_admin_id` BIGINT NOT NULL COMMENT '申请人管理员ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `cost_type` VARCHAR(30) NOT NULL COMMENT '类型：MAINTAIN/ACCIDENT/OTHER',
  `issue_desc` VARCHAR(500) NOT NULL COMMENT '问题描述',
  `estimated_cost` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '预估费用',
  `occurred_time` DATETIME NOT NULL COMMENT '发生时间',
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/APPROVED/REJECTED',
  `reviewer_admin_id` BIGINT DEFAULT NULL COMMENT '审核人管理员ID',
  `actual_cost` DECIMAL(10,2) DEFAULT NULL COMMENT '实际费用',
  `reviewer_note` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_maintenance_request_store_id` (`store_id`),
  KEY `idx_maintenance_request_vehicle_id` (`vehicle_id`),
  KEY `idx_maintenance_request_status` (`status`),
  KEY `idx_maintenance_request_create_time` (`create_time`),
  CONSTRAINT `fk_maintenance_request_store_id` FOREIGN KEY (`store_id`) REFERENCES `ae_store` (`id`),
  CONSTRAINT `fk_maintenance_request_vehicle_id` FOREIGN KEY (`vehicle_id`) REFERENCES `ae_vehicle` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='维保申请表';

-- =====================================================
-- 12. ae_return_request 租客还车申请流程表
-- =====================================================
CREATE TABLE `ae_return_request` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `user_id` BIGINT NOT NULL COMMENT '租客ID',
  `pickup_store_id` BIGINT NOT NULL COMMENT '租车门店ID(A店)',
  `target_store_id` BIGINT DEFAULT NULL COMMENT '目标还车门店ID(B店，可为空)',
  `return_type` VARCHAR(20) NOT NULL COMMENT 'LOCAL/REMOTE',
  `desired_city` VARCHAR(64) DEFAULT NULL COMMENT '租客期望还车城市',
  `desired_address` VARCHAR(255) DEFAULT NULL COMMENT '租客期望还车详细地址',
  `status` VARCHAR(50) NOT NULL COMMENT '还车流程状态',
  `tenant_remark` VARCHAR(255) DEFAULT NULL COMMENT '租客申请备注',
  `staff_remark` VARCHAR(255) DEFAULT NULL COMMENT '店员处理备注',
  `progress_log` TEXT DEFAULT NULL COMMENT '全程进展日志',
  `a_staff_id` BIGINT DEFAULT NULL COMMENT 'A店处理店员ID',
  `b_staff_id` BIGINT DEFAULT NULL COMMENT 'B店确认店员ID',
  `completed_time` DATETIME DEFAULT NULL COMMENT '流程完成时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_return_request_order` (`order_id`),
  KEY `idx_return_request_user` (`user_id`),
  KEY `idx_return_request_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='租客还车申请流程表';

-- =====================================================
-- 13. ae_notice 公告表
-- 首页公告与更新内容维护
-- =====================================================
CREATE TABLE `ae_notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
  `content` VARCHAR(500) NOT NULL COMMENT '公告内容',
  `status` VARCHAR(50) NOT NULL COMMENT '公告状态字典值',
  `sort_no` INT NOT NULL DEFAULT 0 COMMENT '排序号',
  `publish_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_ae_notice_status` (`status`),
  KEY `idx_ae_notice_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- =====================================================
-- 初始化字典数据
-- =====================================================
INSERT INTO `ae_dict` (`type`, `label`, `value`, `sort_no`, `remark`) VALUES
('vehicle_status', '待租', '0', 1, '车辆可租'),
('vehicle_status', '已租', '1', 2, '车辆租出中'),
('vehicle_status', '待调配', '2', 3, '等待调拨'),
('vehicle_status', '回港中', '3', 4, '车辆返店途中'),
('vehicle_status', '保养中', '4', 5, '内部保养状态，仅管理端可见'),
('vehicle_status', '事故待修', '5', 6, '内部事故维修状态，仅管理端可见'),
('vehicle_status', '停运', '6', 7, '内部停运状态，仅管理端可见'),
('remote_fee_price', '异地还车每公里单价(元)', '2.50', 1, '结算时按公里数计算'),
('order_status', '待支付', '0', 1, '下单未支付'),
('order_status', '待取车', '1', 2, '已支付待取车'),
('order_status', '租赁中', '2', 3, '用户已取车'),
('order_status', '待核验', '3', 4, '还车后待验车'),
('order_status', '已完成', '4', 5, '订单完成'),
('order_status', '已取消', '5', 6, '订单取消'),
('notice_status', '启用', '1', 1, '首页公告可见'),
('notice_status', '停用', '0', 2, '首页公告不可见'),
('portal_notice_limit', '首页公告显示条数', '6', 1, '首页默认展示 6 条公告（管理端可调 5-7）'),
('system_maintenance_status', '系统维护状态', '0', 1, '0-运行中,1-维护中');

-- =====================================================
-- 初始化用户数据
-- =====================================================
INSERT INTO `ae_user`
(`role`, `phone`, `nickname`, `real_name`, `real_name_status`, `id_card`, `password_hash`, `avatar`, `status`, `last_login_time`)
VALUES
('admin', 'admin', '系统管理员', '张管理员', 1, '310101199001011111', NULL, 'assets/avatar/admin.png', 1, NOW()),
('user', '13900000001', '阿泽', '王泽', 1, '310101199701011234', '$2b$10$F3rky8aBHhNsVk5k7Aw/feaQKWftt.dP8/dqSxYOJlX4Rjj1gZZDO', 'assets/avatar/user1.png', 1, NOW()),
('user', '13900000002', '小林', NULL, 0, NULL, '$2b$10$F3rky8aBHhNsVk5k7Aw/feaQKWftt.dP8/dqSxYOJlX4Rjj1gZZDO', 'assets/avatar/user2.png', 1, NOW());

-- =====================================================
-- 初始化门店数据
-- =====================================================
INSERT INTO `ae_store`
(`store_name`, `contact_name`, `contact_phone`, `province`, `city`, `district`, `address`, `lng`, `lat`, `business_hours`, `status`)
VALUES
('浦东旗舰店', '李店长', '021-88880001', '上海市', '上海市', '浦东新区', '上海市浦东新区世纪大道100号', 121.5063790, 31.2454140, '09:00-21:00', 1),
('虹桥机场店', '赵店长', '021-88880002', '上海市', '上海市', '闵行区', '上海市闵行区虹桥机场T2航站楼旁', 121.3275090, 31.2008120, '07:00-23:00', 1),
('杭州西湖店', '陈店长', '0571-88880003', '浙江省', '杭州市', '西湖区', '杭州市西湖区曙光路88号', 120.1431410, 30.2526820, '09:00-20:30', 1);

-- 店员演示账号（密码均为 Staff@123，BCrypt）
INSERT INTO `ae_staff` (`store_id`, `username`, `password_hash`, `status`)
VALUES
(1, 'staff_pudu', '$2b$10$F3rky8aBHhNsVk5k7Aw/feaQKWftt.dP8/dqSxYOJlX4Rjj1gZZDO', 1),
(2, 'staff_hongqiao', '$2b$10$F3rky8aBHhNsVk5k7Aw/feaQKWftt.dP8/dqSxYOJlX4Rjj1gZZDO', 1),
(3, 'staff_xihu', '$2b$10$F3rky8aBHhNsVk5k7Aw/feaQKWftt.dP8/dqSxYOJlX4Rjj1gZZDO', 1);

-- =====================================================
-- 初始化车辆数据
-- status 对应 vehicle_status 字典
-- =====================================================
INSERT INTO `ae_vehicle`
(`vehicle_no`, `plate_no`, `brand`, `series`, `model_name`, `color`, `seat_count`, `transmission`, `fuel_type`, `daily_price`, `deposit_amount`, `store_id`, `status`, `cover_image`, `brand_logo`, `mileage_total`, `remark`)
VALUES
('VH202604001', '沪A30401', '奔驰', 'E级', '奔驰 E300L', '黑色', 5, 'AT', '汽油', 899.00, 5000.00, 1, '0', 'assets/vehicle/e300l-black.png', NULL, 12800.50, '商务热门车型'),
('VH202604002', '沪A30402', '宝马', '5系', '宝马 530Li', '白色', 5, 'AT', '汽油', 999.00, 5000.00, 1, '1', NULL, NULL, 8600.00, '当前已有订单占用'),
('VH202604003', '沪A30403', '奥迪', 'A6L', '奥迪 A6L 45TFSI', '灰色', 5, 'AT', '汽油', 799.00, 4000.00, 2, '0', 'assets/vehicle/a6l-gray.png', NULL, 15200.00, '机场门店可租'),
('VH202604004', '浙A30404', '保时捷', 'Cayenne', '保时捷 Cayenne', '墨绿色', 5, 'AT', '汽油', 1888.00, 10000.00, 3, '2', 'assets/vehicle/cayenne-green.png', NULL, 9800.00, '待调配'),
('VH202604005', '沪A30405', '特斯拉', 'Model Y', '特斯拉 Model Y 长续航', '银色', 5, 'AT', '纯电', 688.00, 3000.00, 2, '3', 'assets/vehicle/modely-silver.png', NULL, 23000.00, '回港途中');

-- =====================================================
-- 初始化订单数据
-- order_status 对应 order_status 字典
-- =====================================================
INSERT INTO `ae_order`
(`order_no`, `user_id`, `vehicle_id`, `pickup_store_id`, `return_store_id`, `order_status`,
 `pickup_time`, `return_time`, `actual_pickup_time`, `actual_return_time`,
 `rent_days`, `daily_price`, `base_amount`, `remote_fee`, `deposit_amount`,
 `discount_amount`, `damage_amount`, `payable_amount`, `remark`)
VALUES
('AE202604240001', 2, 2, 1, 2, '2',
 '2026-04-23 10:00:00', '2026-04-25 10:00:00', '2026-04-23 10:15:00', NULL,
 2, 999.00, 1998.00, 200.00, 5000.00,
 100.00, 0.00, 2098.00, '异地还车订单，正在租赁中'),
('AE202604240002', 3, 3, 2, 2, '4',
 '2026-04-20 09:00:00', '2026-04-21 09:00:00', '2026-04-20 09:05:00', '2026-04-21 08:50:00',
 1, 799.00, 799.00, 0.00, 4000.00,
 0.00, 300.00, 1099.00, '已完成并有轻微剐蹭');

-- =====================================================
-- 初始化核验单数据
-- =====================================================
INSERT INTO `ae_check`
(`order_id`, `check_type`, `start_mileage`, `end_mileage`, `damage_amount`, `damage_desc`, `damage_image_path`, `staff_checker_id`, `check_time`, `remark`)
VALUES
(2, 'return', 15200.00, 15436.50, 300.00, '右后门轻微划痕', 'assets/check/damage/order_2_1.jpg', 1, '2026-04-21 09:10:00', '已完成归还核验');

-- =====================================================
-- 初始化财务数据
-- =====================================================
INSERT INTO `ae_finance`
(`order_id`, `receivable_amount`, `received_amount`, `refund_amount`, `payment_method`, `payment_time`, `invoice_status`, `finance_status`, `remark`)
VALUES
(1, 2098.00, 2098.00, 0.00, 'alipay', '2026-04-23 09:55:00', 0, 1, '租赁中订单，已收款'),
(2, 1099.00, 1099.00, 0.00, 'wechat', '2026-04-20 08:45:00', 1, 1, '已完成订单财务入账');

-- =====================================================
-- 初始化公告数据
-- =====================================================
INSERT INTO `ae_notice`
(`title`, `content`, `status`, `sort_no`, `publish_time`)
VALUES
('首页视觉优化已上线', '已完成首页入口卡片交互动效与浏览器适配优化。', '1', 1, '2026-04-24 21:00:00'),
('店员地图联动功能可用', '店员端已接入高德地图 JS API，支持门店点位与库存联动展示。', '1', 2, '2026-04-24 21:10:00'),
('公告维护功能开放', '管理员可在后台新增、编辑、启停公告并控制首页展示条数。', '1', 3, '2026-04-24 21:20:00'),
('公告管理交互优化', '公告支持勾选展示、展示条数自动递增，列表已优化为紧凑布局。', '1', 4, '2026-04-27 01:58:00');

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 关系说明
-- =====================================================
-- ae_vehicle.store_id -> ae_store.id
-- ae_order.user_id -> ae_user.id
-- ae_order.vehicle_id -> ae_vehicle.id
-- ae_order.pickup_store_id -> ae_store.id
-- ae_order.return_store_id -> ae_store.id
-- ae_check.order_id -> ae_order.id
-- ae_check.staff_checker_id -> ae_staff.id
-- ae_finance.order_id -> ae_order.id
--
-- 状态字典说明：
-- ae_vehicle.status <-> ae_dict(type='vehicle_status', value)
-- ae_order.order_status <-> ae_dict(type='order_status', value)
--
-- 车辆状态：
-- 0-待租, 1-已租, 2-待调配, 3-回港中
--
-- 订单状态：
-- 0-待支付, 1-待取车, 2-租赁中, 3-待核验, 4-已完成, 5-已取消
-- =====================================================

-- =====================================================
-- 附录：字符集校验（新库执行完上文后运行无害；勿单独用于升级旧库）
-- =====================================================
ALTER DATABASE `51a_01` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

ALTER TABLE `ae_dict` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_user` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_store` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_staff` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_vehicle` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_order` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_check` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_finance` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_vehicle_cost` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_store_business_log` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_dispatch_request` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_maintenance_request` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_return_request` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_notice` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_vehicle_favorite` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE `ae_dispatch_log` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

SELECT '51a_01 init complete' AS message;
