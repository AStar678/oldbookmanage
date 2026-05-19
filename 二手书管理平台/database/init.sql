-- 二手书管理平台数据库初始化脚本
-- 数据库: secondhand_book

CREATE DATABASE IF NOT EXISTS secondhand_book CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE secondhand_book;

-- 1. 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'staff' COMMENT '角色: admin-管理员, manager-经理, staff-员工',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 2. 代理表
CREATE TABLE IF NOT EXISTS agent (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '代理名称',
    contact VARCHAR(50) COMMENT '联系人',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(255) COMMENT '地址',
    remark TEXT COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代理表';

-- 3. 仓库货架表
CREATE TABLE IF NOT EXISTS warehouse_shelf (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    warehouse_code VARCHAR(20) NOT NULL COMMENT '仓库编码',
    warehouse_name VARCHAR(50) NOT NULL COMMENT '仓库名称',
    shelf_code VARCHAR(20) NOT NULL COMMENT '货架编码',
    shelf_name VARCHAR(50) NOT NULL COMMENT '货架名称',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_warehouse_shelf (warehouse_code, shelf_code),
    INDEX idx_warehouse (warehouse_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库货架表';

-- 4. 书籍信息/价格配置表
CREATE TABLE IF NOT EXISTS book_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    isbn VARCHAR(20) COMMENT 'ISBN号',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    category VARCHAR(50) COMMENT '分类',
    purchase_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '收购价',
    sale_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '出售价',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_isbn (isbn),
    INDEX idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='书籍信息及价格配置表';

-- 5. 库存表（每本书一条记录）
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '识别码: 仓库-货架-编号',
    book_info_id BIGINT NOT NULL COMMENT '关联书籍信息ID',
    agent_id BIGINT COMMENT '关联代理ID',
    quality TINYINT NOT NULL COMMENT '品质: 1-优, 2-良, 3-一般',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-在库, 1-已上架, 2-已售出, 3-已退货',
    cost DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本/收购价',
    sale_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际销售价',
    warehouse_code VARCHAR(20) COMMENT '仓库编码',
    shelf_code VARCHAR(20) COMMENT '货架编码',
    location VARCHAR(100) COMMENT '位置描述',
    creator_id BIGINT COMMENT '录入人ID',
    remark TEXT COMMENT '内容标注/备注',
    inbound_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_code (code),
    INDEX idx_book (book_info_id),
    INDEX idx_status (status),
    INDEX idx_quality (quality),
    INDEX idx_agent (agent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 6. 销售订单表
CREATE TABLE IF NOT EXISTS sales_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    buyer_name VARCHAR(100) NOT NULL COMMENT '买家名称',
    buyer_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    buyer_address VARCHAR(255) COMMENT '送货地址',
    transaction_code VARCHAR(50) COMMENT '交易码',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '订单总金额',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待付款, 1-已付款, 2-待发货, 3-已发货, 4-已完成, 5-已取消',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    pay_time DATETIME COMMENT '付款时间',
    ship_time DATETIME COMMENT '发货时间',
    complete_time DATETIME COMMENT '完成时间',
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_buyer_phone (buyer_phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- 7. 销售订单明细表
CREATE TABLE IF NOT EXISTS sales_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '关联订单ID',
    inventory_id BIGINT NOT NULL COMMENT '关联库存ID',
    book_title VARCHAR(200) NOT NULL COMMENT '书名快照',
    quality TINYINT NOT NULL COMMENT '品质快照',
    code VARCHAR(50) NOT NULL COMMENT '识别码快照',
    sale_price DECIMAL(10,2) DEFAULT 0.00 COMMENT '销售价',
    quantity INT DEFAULT 1 COMMENT '数量',
    amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '小计金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_inventory_id (inventory_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细表';

-- 8. 换货记录表
CREATE TABLE IF NOT EXISTS exchange_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '关联原订单ID',
    old_inventory_id BIGINT COMMENT '退回的旧书库存ID',
    new_inventory_id BIGINT COMMENT '换出的新书库存ID',
    reason VARCHAR(255) COMMENT '换货原因',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待处理, 1-已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='换货记录表';

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '管理员', 'admin', 1);

-- 插入示例仓库货架
INSERT INTO warehouse_shelf (warehouse_code, warehouse_name, shelf_code, shelf_name) VALUES
('A', 'A仓库', '01', '01号货架'),
('A', 'A仓库', '02', '02号货架'),
('A', 'A仓库', '03', '03号货架'),
('B', 'B仓库', '01', '01号货架'),
('B', 'B仓库', '02', '02号货架');
