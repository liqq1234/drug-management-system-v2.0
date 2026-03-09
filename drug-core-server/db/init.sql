-- ---------------------------------------------------------
-- 药店管理系统数据库初始化脚本 (V2 整理版)
-- 包含：系统权限、药品基础、库存批次、业务订单
-- ---------------------------------------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 系统与权限模块 (RBAC)
-- ----------------------------

-- 系统用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT '加密密码',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `role` VARCHAR(20) DEFAULT 'ADMIN' COMMENT '角色：ADMIN-管理端, CUSTOMER-用户端',
  `status` TINYINT DEFAULT 1 COMMENT '状态：1正常, 0锁定',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_key` VARCHAR(50) UNIQUE NOT NULL COMMENT '权限标识',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `role_id` INT NOT NULL,
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';


-- ----------------------------
-- 2. 药品基础信息
-- ----------------------------

-- 药品分类表
CREATE TABLE IF NOT EXISTS `drug_type` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(50) NOT NULL COMMENT '类型名称',
  `icon` VARCHAR(100) COMMENT '图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品分类表';

-- 药品主表
CREATE TABLE IF NOT EXISTS `drug` (
  `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '药品名称',
  `code` VARCHAR(50) UNIQUE COMMENT '药品编码/条码',
  `type_id` INT COMMENT '药品类型ID',
  `unit` VARCHAR(20) COMMENT '单位',
  `specification` VARCHAR(100) COMMENT '规格',
  `description` TEXT COMMENT '药品描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 1正常, 0禁用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品主表';

-- 库位表
CREATE TABLE IF NOT EXISTS `location` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(50) NOT NULL COMMENT '库位名称',
  `code` VARCHAR(50) UNIQUE NOT NULL COMMENT '库位编码',
  `type` ENUM('STORAGE', 'ROOM') NOT NULL COMMENT '类型'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库位表';


-- ----------------------------
-- 3. 库存与批次
-- ----------------------------

-- 药品批次表
CREATE TABLE IF NOT EXISTS `drug_batch` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `drug_id` INT NOT NULL COMMENT '关联药品ID',
  `batch_no` VARCHAR(50) NOT NULL COMMENT '生产批号',
  `expiry_date` DATE NOT NULL COMMENT '有效期至',
  `purchase_price` DECIMAL(10, 2) NOT NULL COMMENT '进价',
  `retail_price` DECIMAL(10, 2) NOT NULL COMMENT '零售价',
  `supplier_id` INT COMMENT '供应商ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX `idx_expiry` (`expiry_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品批次表';

-- 库存实时表
CREATE TABLE IF NOT EXISTS `inventory` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `location_id` INT NOT NULL COMMENT '库位ID',
  `batch_id` INT NOT NULL COMMENT '批次ID',
  `stock_num` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY `unique_stock` (`location_id`, `batch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存实时表';


-- ----------------------------
-- 4. 业务流水表
-- ----------------------------

-- 调拨单
CREATE TABLE IF NOT EXISTS `transfer_order` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(50) UNIQUE NOT NULL,
  `from_location_id` INT NOT NULL,
  `to_location_id` INT NOT NULL,
  `status` ENUM('PENDING', 'COMPLETED', 'REJECTED') DEFAULT 'PENDING',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调拨订单表';

-- 调拨明细
CREATE TABLE IF NOT EXISTS `transfer_item` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_id` INT NOT NULL,
  `batch_id` INT NOT NULL,
  `num` INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调拨明细表';

-- 管理端销售单
CREATE TABLE IF NOT EXISTS `sales_order` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(50) UNIQUE NOT NULL,
  `total_amount` DECIMAL(10, 2) NOT NULL,
  `status` ENUM('DRAFT', 'PAID', 'CANCELLED') DEFAULT 'DRAFT',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- 管理端销售明细
CREATE TABLE IF NOT EXISTS `sales_item` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_id` INT NOT NULL,
  `batch_id` INT NOT NULL,
  `num` INT NOT NULL,
  `unit_price` DECIMAL(10, 2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售明细表';

-- 用户端订单表
CREATE TABLE IF NOT EXISTS `customer_order` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_no` VARCHAR(50) UNIQUE NOT NULL,
  `user_id` INT NOT NULL,
  `total_amount` DECIMAL(10, 2) NOT NULL,
  `status` ENUM('PENDING','CONFIRMED','COMPLETED','CANCELLED') DEFAULT 'PENDING',
  `address` VARCHAR(255),
  `phone` VARCHAR(20),
  `remark` VARCHAR(500),
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='顾客订单表';

-- 用户端订单明细
CREATE TABLE IF NOT EXISTS `customer_order_item` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_id` INT NOT NULL,
  `drug_id` INT NOT NULL,
  `drug_name` VARCHAR(100) NOT NULL,
  `specification` VARCHAR(100),
  `price` DECIMAL(10, 2) NOT NULL,
  `num` INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='顾客订单明细表';


-- ----------------------------
-- 5. 初始化基础数据
-- ----------------------------

-- 初始化系统角色
INSERT IGNORE INTO `sys_role` (`id`, `role_name`, `role_key`) VALUES 
(1, '系统管理员', 'ADMIN'),
(2, '仓库管理员', 'STORAGE_MGR'),
(3, '药剂师', 'PHARMACIST');

-- 初始化库位
INSERT IGNORE INTO `location` (`id`, `name`, `code`, `type`) VALUES 
(1, '主库房', 'MAIN_STORAGE', 'STORAGE'),
(2, '中心药房', 'CENTER_ROOM', 'ROOM');

-- 初始化药品分类
INSERT IGNORE INTO `drug_type` (`id`, `name`, `sort_order`) VALUES
(1, '感冒用药', 1),
(2, '消炎抗菌', 2),
(3, '止痛退烧', 3),
(4, '肠胃用药', 4),
(5, '心脑血管', 5),
(6, '维生素保健', 6),
(7, '皮肤外用', 7),
(8, '中成药', 8);

-- ----------------------------
-- 6. 模拟测试数据 (覆盖全部 8 个分类)
-- ----------------------------

-- 初始化测试用户 (密码均为 123456 的加密串)
INSERT IGNORE INTO `sys_user` (`id`, `username`, `password`, `real_name`, `role`, `status`) VALUES 
(1, 'admin', '$2a$10$7P3f9n.0.7hM8v9.v3H8OeZ1XpS.U/s1B6pS1Z.T.v3H8OeZ1XpS.', '超级管理员', 'ADMIN', 1),
(2, 'user1', '$2a$10$7P3f9n.0.7hM8v9.v3H8OeZ1XpS.U/s1B6pS1Z.T.v3H8OeZ1XpS.', '普通顾客', 'CUSTOMER', 1);

-- 初始化测试药品 (扩充至 15 种)
INSERT IGNORE INTO `drug` (`id`, `name`, `code`, `type_id`, `unit`, `specification`, `status`) VALUES 
-- 1. 感冒用药
(1, '999感冒灵颗粒', 'D0001', 1, '盒', '10g*9袋', 1),
(2, '连花清瘟胶囊', 'D0002', 1, '盒', '0.35g*24粒', 1),
-- 2. 消炎抗菌
(3, '阿莫西林胶囊', 'D0003', 2, '盒', '0.25g*50粒', 1),
(6, '头孢克肟分散片', 'D0006', 2, '盒', '0.1g*12片', 1),
-- 3. 止痛退烧
(4, '布洛芬缓释胶囊', 'D0004', 3, '盒', '0.3g*22粒', 1),
(7, '对乙酰氨基酚片', 'D0007', 3, '盒', '0.5g*10片', 1),
-- 4. 肠胃用药
(8, '多潘立酮片(吗丁啉)', 'D0008', 4, '盒', '10mg*30片', 1),
(9, '蒙脱石散', 'D0009', 4, '盒', '3g*10袋', 1),
-- 5. 心脑血管
(10, '阿司匹林肠溶片', 'D0010', 5, '盒', '100mg*30片', 1),
(11, '复方丹参片', 'D0011', 5, '盒', '0.32g*60片', 1),
-- 6. 维生素保健
(12, '维生素C泡腾片', 'D0012', 6, '盒', '1g*10片', 1),
(13, '葡萄糖酸钙口服溶液', 'D0013', 6, '盒', '10ml*12支', 1),
-- 7. 皮肤外用
(14, '红霉素软膏', 'D0014', 7, '支', '10g:0.1g', 1),
-- 8. 中成药
(5, '草珊瑚含片', 'D0005', 8, '盒', '1.5g*12片', 1),
(15, '板蓝根颗粒', 'D0015', 8, '袋', '10g*20小袋', 1);

-- 初始化药检批次
INSERT IGNORE INTO `drug_batch` (`id`, `drug_id`, `batch_no`, `expiry_date`, `purchase_price`, `retail_price`) VALUES 
(1, 1, 'B20240101', '2026-01-01', 12.50, 18.00),
(2, 2, 'B20240215', '2026-02-15', 15.00, 25.00),
(3, 3, 'B20231201', '2025-12-01', 8.00, 12.00),
(4, 4, 'B20240320', '2026-03-20', 10.00, 22.50),
(5, 5, 'B20240510', '2026-05-10', 5.00, 9.90),
(6, 6, 'B20240110', '2026-01-10', 18.00, 28.50),
(7, 7, 'B20240220', '2026-02-20', 3.50, 8.00),
(8, 8, 'B20240315', '2026-03-15', 16.00, 22.00),
(9, 9, 'B20240401', '2026-04-01', 11.00, 15.50),
(10, 10, 'B20240105', '2027-01-05', 14.00, 19.80),
(11, 11, 'B20240225', '2026-08-25', 12.00, 16.50),
(12, 12, 'B20240310', '2025-09-10', 9.00, 15.00),
(13, 13, 'B20240201', '2026-02-01', 22.00, 32.00),
(14, 14, 'B20240410', '2026-10-10', 1.50, 4.50),
(15, 15, 'B20240112', '2026-01-12', 8.50, 13.00);

-- 初始化库存记录
INSERT IGNORE INTO `inventory` (`location_id`, `batch_id`, `stock_num`) VALUES 
(1, 1, 100), (2, 1, 20),
(1, 2, 80),  (2, 2, 30),
(1, 3, 200), (2, 3, 50),
(1, 4, 150), (2, 4, 40),
(1, 5, 300), (2, 5, 100),
(1, 6, 60),  (2, 6, 15),
(1, 7, 500), (2, 7, 80),
(1, 8, 120), (2, 8, 25),
(1, 9, 90),  (2, 9, 20),
(1, 10, 200),(2, 10, 40),
(1, 11, 180),(2, 11, 35),
(1, 12, 100),(2, 12, 50),
(1, 13, 70), (2, 13, 15),
(1, 14, 400),(2, 14, 80),
(1, 15, 250),(2, 15, 60);

SET FOREIGN_KEY_CHECKS = 1;
