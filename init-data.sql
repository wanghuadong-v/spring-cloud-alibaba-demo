-- ============================================
-- Spring Cloud Alibaba Demo 数据库初始化脚本
-- 包含：建库、建表、插入测试数据
-- ============================================

-- 创建用户服务数据库
CREATE DATABASE IF NOT EXISTS spring_cloud_demo_user 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 创建订单服务数据库
CREATE DATABASE IF NOT EXISTS spring_cloud_demo_order 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 创建账户服务数据库（用于学习分布式事务）
CREATE DATABASE IF NOT EXISTS spring_cloud_demo_account 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- ============================================
-- 用户服务数据库表结构及数据
-- ============================================
USE spring_cloud_demo_user;

-- 删除旧表（如果存在）
DROP TABLE IF EXISTS users;

-- 创建用户表
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    email VARCHAR(100) COMMENT '邮箱',
    age INT COMMENT '年龄',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入用户测试数据
INSERT INTO users (username, email, age) VALUES
('张三', 'zhangsan@example.com', 25),
('李四', 'lisi@example.com', 30),
('王五', 'wangwu@example.com', 28),
('赵六', 'zhaoliu@example.com', 35),
('孙七', 'sunqi@example.com', 22);

-- ============================================
-- 订单服务数据库表结构及数据
-- ============================================
USE spring_cloud_demo_order;

-- 删除旧表（如果存在）
DROP TABLE IF EXISTS orders;

-- 创建订单表
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    status INT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付, 1-已支付, 2-已发货, 3-已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 插入订单测试数据
INSERT INTO orders (user_id, product_name, amount, status, create_time) VALUES
(1, 'iPhone 15 Pro', 7999.00, 1, '2024-01-15 10:30:00'),
(1, 'MacBook Air', 8999.00, 2, '2024-01-20 14:20:00'),
(2, 'AirPods Pro', 1999.00, 0, '2024-02-01 09:15:00'),
(2, 'iPad Pro', 6999.00, 3, '2024-02-10 16:45:00'),
(3, 'Apple Watch', 2999.00, 1, '2024-02-15 11:30:00'),
(1, 'Magic Mouse', 699.00, 0, '2024-03-01 13:00:00'),
(4, 'iPhone 15', 5999.00, 2, '2024-03-05 10:00:00'),
(5, 'AirTag', 229.00, 3, '2024-03-10 15:30:00');

-- ============================================
-- 账户服务数据库表结构及数据（用于学习分布式事务）
-- ============================================
USE spring_cloud_demo_account;

-- 删除旧表（如果存在）
DROP TABLE IF EXISTS account;

-- 创建账户表
CREATE TABLE account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    frozen_balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_id (user_id) COMMENT '用户ID唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户表（用于学习分布式事务）';

-- 插入账户测试数据（给用户1-5初始化余额10000元）
INSERT INTO account (user_id, balance, frozen_balance) VALUES
(1, 10000.00, 0.00),
(2, 10000.00, 0.00),
(3, 10000.00, 0.00),
(4, 10000.00, 0.00),
(5, 10000.00, 0.00);

-- ============================================
-- 验证数据
-- ============================================

-- 查看用户数据
SELECT '用户表数据' AS description;
SELECT * FROM spring_cloud_demo_user.users;

-- 查看订单数据
SELECT '订单表数据' AS description;
SELECT * FROM spring_cloud_demo_order.orders;

-- 查看账户数据（用于学习分布式事务）
SELECT '账户表数据（分布式事务学习）' AS description;
SELECT * FROM spring_cloud_demo_account.account;

-- 统计信息
SELECT '统计信息' AS description;
SELECT 
    (SELECT COUNT(*) FROM spring_cloud_demo_user.users) AS user_count,
    (SELECT COUNT(*) FROM spring_cloud_demo_order.orders) AS order_count,
    (SELECT COUNT(*) FROM spring_cloud_demo_account.account) AS account_count;
