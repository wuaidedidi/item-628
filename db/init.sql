-- 仓储管理系统数据库初始化脚本
-- 设置字符集防止中文乱码
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 使用数据库 (由Docker自动创建)
USE warehouse;

-- =============================================
-- 1. 用户表
-- =============================================
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `nickname` VARCHAR(50) COMMENT '昵称',
    `email` VARCHAR(100) COMMENT '邮箱',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `role` TINYINT DEFAULT 0 COMMENT '角色: 0-普通用户, 1-管理员',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_username` (`username`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 2. 仓库表
-- =============================================
CREATE TABLE IF NOT EXISTS `warehouse` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '仓库ID',
    `name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
    `code` VARCHAR(50) NOT NULL UNIQUE COMMENT '仓库编码',
    `address` VARCHAR(255) COMMENT '仓库地址',
    `manager` VARCHAR(50) COMMENT '负责人',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `capacity` INT DEFAULT 0 COMMENT '仓库容量',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_code` (`code`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库表';

-- =============================================
-- 3. 商品分类表
-- =============================================
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_parent_id` (`parent_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- =============================================
-- 4. 商品表
-- =============================================
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `code` VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
    `category_id` BIGINT COMMENT '分类ID',
    `unit` VARCHAR(20) COMMENT '计量单位',
    `spec` VARCHAR(100) COMMENT '规格型号',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '参考价格',
    `warning_stock` INT DEFAULT 10 COMMENT '预警库存',
    `image` VARCHAR(255) COMMENT '商品图片',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_code` (`code`),
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- =============================================
-- 5. 库存表
-- =============================================
CREATE TABLE IF NOT EXISTS `inventory` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT DEFAULT 0 COMMENT '库存数量',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY `uk_warehouse_product` (`warehouse_id`, `product_id`),
    INDEX `idx_warehouse_id` (`warehouse_id`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存表';

-- =============================================
-- 6. 入库单表
-- =============================================
CREATE TABLE IF NOT EXISTS `stock_in` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '入库单ID',
    `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `type` TINYINT DEFAULT 1 COMMENT '入库类型: 1-采购入库, 2-退货入库, 3-调拨入库',
    `supplier` VARCHAR(100) COMMENT '供应商',
    `operator_id` BIGINT COMMENT '操作员ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-已完成, 2-已取消',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_warehouse_id` (`warehouse_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库单表';

-- =============================================
-- 7. 入库单明细表
-- =============================================
CREATE TABLE IF NOT EXISTS `stock_in_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    `stock_in_id` BIGINT NOT NULL COMMENT '入库单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT NOT NULL COMMENT '入库数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '入库单价',
    INDEX `idx_stock_in_id` (`stock_in_id`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入库单明细表';

-- =============================================
-- 8. 出库单表
-- =============================================
CREATE TABLE IF NOT EXISTS `stock_out` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '出库单ID',
    `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `type` TINYINT DEFAULT 1 COMMENT '出库类型: 1-销售出库, 2-领用出库, 3-调拨出库',
    `customer` VARCHAR(100) COMMENT '客户',
    `operator_id` BIGINT COMMENT '操作员ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核, 1-已完成, 2-已取消',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_warehouse_id` (`warehouse_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库单表';

-- =============================================
-- 9. 出库单明细表
-- =============================================
CREATE TABLE IF NOT EXISTS `stock_out_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    `stock_out_id` BIGINT NOT NULL COMMENT '出库单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `quantity` INT NOT NULL COMMENT '出库数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '出库单价',
    INDEX `idx_stock_out_id` (`stock_out_id`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库单明细表';

-- =============================================
-- 10. 库存盘点表
-- =============================================
CREATE TABLE IF NOT EXISTS `stock_check` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '盘点单ID',
    `check_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '盘点单号',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `operator_id` BIGINT COMMENT '操作员ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-盘点中, 1-已完成, 2-已取消',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_check_no` (`check_no`),
    INDEX `idx_warehouse_id` (`warehouse_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存盘点表';

-- =============================================
-- 11. 库存盘点明细表
-- =============================================
CREATE TABLE IF NOT EXISTS `stock_check_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    `stock_check_id` BIGINT NOT NULL COMMENT '盘点单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `system_quantity` INT DEFAULT 0 COMMENT '系统库存',
    `actual_quantity` INT DEFAULT 0 COMMENT '实际库存',
    `diff_quantity` INT DEFAULT 0 COMMENT '差异数量',
    `remark` VARCHAR(255) COMMENT '备注',
    INDEX `idx_stock_check_id` (`stock_check_id`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存盘点明细表';

-- =============================================
-- 12. 操作日志表
-- =============================================
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    `user_id` BIGINT COMMENT '用户ID',
    `username` VARCHAR(50) COMMENT '用户名',
    `module` VARCHAR(50) COMMENT '操作模块',
    `operation` VARCHAR(50) COMMENT '操作类型',
    `method` VARCHAR(200) COMMENT '请求方法',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败, 1-成功',
    `error_msg` TEXT COMMENT '错误信息',
    `cost_time` BIGINT DEFAULT 0 COMMENT '耗时(毫秒)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_module` (`module`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化管理员用户 (密码: 123456, BCrypt加密)
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `phone`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmhJQPTiY9l6RqKnf3YOU8Y/h4FHLGzoJ6vgQeGBlGQ0D1.3pXK', '系统管理员', 'admin@warehouse.com', '13800000001', 1, 1),
('user', '$2a$10$N.zmhJQPTiY9l6RqKnf3YOU8Y/h4FHLGzoJ6vgQeGBlGQ0D1.3pXK', '普通用户', 'user@warehouse.com', '13800000002', 0, 1);

-- 初始化仓库
INSERT INTO `warehouse` (`name`, `code`, `address`, `manager`, `phone`, `capacity`, `status`, `remark`) VALUES
('主仓库', 'WH001', '工业大道123号A栋', '张明', '13800000010', 10000, 1, '主要存储设施'),
('东区分仓', 'WH002', '商业街456号B区', '李娜', '13800000011', 5000, 1, '东区分支仓库'),
('西区分仓', 'WH003', '物流路789号C区', '王强', '13800000012', 5000, 1, '西区分支仓库');

-- 初始化商品分类
INSERT INTO `category` (`id`, `name`, `parent_id`, `sort`, `status`) VALUES
(1, '电子产品', 0, 1, 1),
(2, '办公用品', 0, 2, 1),
(3, '机械零件', 0, 3, 1),
(4, '电脑', 1, 1, 1),
(5, '移动设备', 1, 2, 1),
(6, '音频设备', 1, 3, 1),
(7, '纸制品', 2, 1, 1),
(8, '书写工具', 2, 2, 1),
(9, '轴承', 3, 1, 1),
(10, '齿轮', 3, 2, 1);

-- 初始化商品
INSERT INTO `product` (`name`, `code`, `category_id`, `unit`, `spec`, `price`, `warning_stock`, `status`, `remark`) VALUES
('i7台式电脑', 'P001', 4, '台', 'Intel i7/16GB/512GB固态硬盘', 5999.00, 20, 1, '高性能台式机'),
('笔记本电脑 Pro 15', 'P002', 4, '台', 'Intel i5/8GB/256GB固态硬盘', 4599.00, 30, 1, '商务笔记本'),
('智能手机 X1', 'P003', 5, '部', '6.5英寸/128GB', 2999.00, 50, 1, '旗舰智能手机'),
('无线降噪耳机 BT5', 'P004', 6, '副', '蓝牙5.0/主动降噪', 599.00, 100, 1, '主动降噪耳机'),
('A4复印纸', 'P005', 7, '箱', '500张/箱', 35.00, 200, 1, '70g白色复印纸'),
('圆珠笔套装', 'P006', 8, '箱', '12支/箱', 28.00, 150, 1, '蓝色墨水'),
('精密轴承 6205', 'P007', 9, '个', '25x52x15mm', 45.00, 500, 1, '深沟球轴承'),
('工业齿轮 G32', 'P008', 10, '个', '模2/32齿', 120.00, 200, 1, '淬硬钢材质');

-- 初始化库存
INSERT INTO `inventory` (`warehouse_id`, `product_id`, `quantity`) VALUES
(1, 1, 50), (1, 2, 80), (1, 3, 120), (1, 4, 200),
(1, 5, 500), (1, 6, 300), (1, 7, 1000), (1, 8, 500),
(2, 1, 30), (2, 2, 50), (2, 3, 80), (2, 4, 150),
(3, 5, 300), (3, 6, 200), (3, 7, 600), (3, 8, 300);

-- 初始化入库单示例
INSERT INTO `stock_in` (`order_no`, `warehouse_id`, `type`, `supplier`, `operator_id`, `status`, `remark`) VALUES
('IN202601250001', 1, 1, '科技供应有限公司', 1, 1, '初始库存采购'),
('IN202601250002', 1, 1, '电子批发有限公司', 1, 1, '常规补货'),
('IN202601250003', 2, 1, '办公世界有限公司', 1, 0, '待审核');

INSERT INTO `stock_in_item` (`stock_in_id`, `product_id`, `quantity`, `price`) VALUES
(1, 1, 20, 5200.00), (1, 2, 30, 4000.00), (1, 3, 50, 2600.00),
(2, 4, 100, 500.00), (2, 5, 200, 30.00), (2, 6, 150, 25.00),
(3, 1, 10, 5200.00), (3, 2, 20, 4000.00);

-- 初始化出库单示例
INSERT INTO `stock_out` (`order_no`, `warehouse_id`, `type`, `customer`, `operator_id`, `status`, `remark`) VALUES
('OUT202601250001', 1, 1, '华联科技有限公司', 1, 1, '月度订单'),
('OUT202601250002', 2, 1, '东方贸易有限公司', 1, 1, '紧急发货'),
('OUT202601250003', 1, 1, '环球贸易有限公司', 1, 0, '待发货');

INSERT INTO `stock_out_item` (`stock_out_id`, `product_id`, `quantity`, `price`) VALUES
(1, 1, 5, 5999.00), (1, 2, 10, 4599.00),
(2, 3, 20, 2999.00), (2, 4, 30, 599.00),
(3, 5, 50, 35.00), (3, 6, 30, 28.00);

-- 初始化盘点单示例
INSERT INTO `stock_check` (`check_no`, `warehouse_id`, `operator_id`, `status`, `remark`) VALUES
('CK202601250001', 1, 1, 1, '月度库存盘点');

INSERT INTO `stock_check_item` (`stock_check_id`, `product_id`, `system_quantity`, `actual_quantity`, `diff_quantity`, `remark`) VALUES
(1, 1, 50, 50, 0, '一致'),
(1, 2, 80, 79, -1, '轻微差异'),
(1, 3, 120, 120, 0, '一致'),
(1, 4, 200, 198, -2, '可能损坏');
