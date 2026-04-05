-- ============================================================
-- Seata 完整数据库初始化脚本
-- 
-- 说明：包含 Seata Server 表 + 各业务库 undo_log 表
-- 执行方式：逐条执行或整体执行
-- ============================================================

-- ============================================================
-- 第一部分：Seata Server 专用数据库
-- ============================================================

-- 创建 seata 数据库
CREATE DATABASE IF NOT EXISTS seata DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE seata;

-- 全局事务表
CREATE TABLE IF NOT EXISTS `global_table` (
    `xid` VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `transaction_id` BIGINT COMMENT '事务ID',
    `status` TINYINT NOT NULL COMMENT '事务状态',
    `application_id` VARCHAR(32) COMMENT '应用ID',
    `transaction_service_group` VARCHAR(32) COMMENT '事务分组名称',
    `transaction_name` VARCHAR(128) COMMENT '事务名称',
    `timeout` INT COMMENT '超时时间（毫秒）',
    `begin_time` BIGINT COMMENT '事务开始时间戳',
    `application_data` VARCHAR(2000) COMMENT '应用附加数据',
    `gmt_create` DATETIME COMMENT '创建时间',
    `gmt_modified` DATETIME COMMENT '修改时间',
    PRIMARY KEY (`xid`),
    KEY `idx_status_gmt_modified` (`status`, `gmt_modified`),
    KEY `idx_transaction_id` (`transaction_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '全局事务表';

-- 分支事务表
CREATE TABLE IF NOT EXISTS `branch_table` (
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(128) NOT NULL COMMENT '所属全局事务ID',
    `transaction_id` BIGINT COMMENT '事务ID',
    `resource_group_id` VARCHAR(32) COMMENT '资源组ID',
    `resource_id` VARCHAR(256) COMMENT '资源ID',
    `branch_type` VARCHAR(8) COMMENT '分支类型：AT、TCC、SAGA、XA',
    `status` TINYINT COMMENT '分支状态',
    `client_id` VARCHAR(64) COMMENT '客户端ID',
    `application_data` VARCHAR(2000) COMMENT '应用附加数据',
    `gmt_create` DATETIME COMMENT '创建时间',
    `gmt_modified` DATETIME COMMENT '修改时间',
    PRIMARY KEY (`branch_id`),
    KEY `idx_xid` (`xid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '分支事务表';

-- 全局锁表
CREATE TABLE IF NOT EXISTS `lock_table` (
    `row_key` VARCHAR(128) NOT NULL COMMENT '行锁Key',
    `xid` VARCHAR(128) COMMENT '持有锁的全局事务ID',
    `transaction_id` BIGINT COMMENT '事务ID',
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `resource_id` VARCHAR(256) COMMENT '资源ID',
    `table_name` VARCHAR(32) COMMENT '表名',
    `pk` VARCHAR(36) COMMENT '主键值',
    `status` TINYINT NOT NULL DEFAULT '0' COMMENT '锁状态',
    `gmt_create` DATETIME COMMENT '创建时间',
    `gmt_modified` DATETIME COMMENT '修改时间',
    PRIMARY KEY (`row_key`),
    KEY `idx_status` (`status`),
    KEY `idx_branch_id` (`branch_id`),
    KEY `idx_xid_and_branch_id` (`xid`, `branch_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '全局锁表';

-- 分布式锁表
CREATE TABLE IF NOT EXISTS `distributed_lock` (
    `lock_key` VARCHAR(20) NOT NULL COMMENT '锁Key',
    `lock_value` VARCHAR(20) NOT NULL COMMENT '锁Value',
    `expire` BIGINT COMMENT '过期时间戳',
    PRIMARY KEY (`lock_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '分布式锁表';

-- 事务分组映射表
CREATE TABLE IF NOT EXISTS `vgroup_table` (
    `vgroup` VARCHAR(64) NOT NULL COMMENT '事务分组名称',
    `namespace` VARCHAR(64) NOT NULL DEFAULT 'public' COMMENT '命名空间',
    `cluster` VARCHAR(64) NOT NULL COMMENT 'Seata Server 集群名',
    PRIMARY KEY (`vgroup`, `namespace`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '事务分组表';

-- 插入默认事务分组映射
INSERT INTO `vgroup_table` (`vgroup`, `namespace`, `cluster`) VALUES ('default_tx_group', 'public', 'default') ON DUPLICATE KEY UPDATE cluster = 'default';

-- ============================================================
-- 第二部分：各业务数据库的 undo_log 表
-- ============================================================

-- 用户服务数据库
USE spring_cloud_demo_user;
CREATE TABLE IF NOT EXISTS `undo_log` (
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context` VARCHAR(128) NOT NULL COMMENT '上下文信息',
    `rollback_info` LONGBLOB NOT NULL COMMENT '回滚信息',
    `log_status` INT NOT NULL COMMENT '日志状态',
    `log_created` DATETIME(6) NOT NULL COMMENT '创建时间',
    `log_modified` DATETIME(6) NOT NULL COMMENT '修改时间',
    PRIMARY KEY (`branch_id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AT模式回滚日志表';

-- 订单服务数据库
USE spring_cloud_demo_order;
CREATE TABLE IF NOT EXISTS `undo_log` (
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context` VARCHAR(128) NOT NULL COMMENT '上下文信息',
    `rollback_info` LONGBLOB NOT NULL COMMENT '回滚信息',
    `log_status` INT NOT NULL COMMENT '日志状态',
    `log_created` DATETIME(6) NOT NULL COMMENT '创建时间',
    `log_modified` DATETIME(6) NOT NULL COMMENT '修改时间',
    PRIMARY KEY (`branch_id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AT模式回滚日志表';

-- 账户服务数据库
USE spring_cloud_demo_account;
CREATE TABLE IF NOT EXISTS `undo_log` (
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context` VARCHAR(128) NOT NULL COMMENT '上下文信息',
    `rollback_info` LONGBLOB NOT NULL COMMENT '回滚信息',
    `log_status` INT NOT NULL COMMENT '日志状态',
    `log_created` DATETIME(6) NOT NULL COMMENT '创建时间',
    `log_modified` DATETIME(6) NOT NULL COMMENT '修改时间',
    PRIMARY KEY (`branch_id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AT模式回滚日志表';
