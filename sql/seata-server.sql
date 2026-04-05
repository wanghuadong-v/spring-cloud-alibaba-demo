-- ============================================================
-- Seata Server 数据库初始化脚本
-- 
-- 用途：创建 Seata 分布式事务协调器所需的数据库表
-- 执行方式：在 MySQL 中创建 seata 数据库后执行此脚本
-- ============================================================

-- 创建 seata 数据库
CREATE DATABASE IF NOT EXISTS seata DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE seata;

-- ============================================================
-- 全局事务表：记录全局事务信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `global_table` (
    `xid` VARCHAR(128) NOT NULL COMMENT '全局事务ID，唯一标识一个分布式事务',
    `transaction_id` BIGINT COMMENT '事务ID',
    `status` TINYINT NOT NULL COMMENT '事务状态：1-Begin，2-Committing，3-Committed，4-Rollbacking，5-RolledBack，6-CommitRetryTimeout，7-RollbackRetryTimeout，8-RollbackRetrying，9-CommitRetrying',
    `application_id` VARCHAR(32) COMMENT '应用ID，发起全局事务的应用名称',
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

-- ============================================================
-- 分支事务表：记录分支事务信息
-- ============================================================
CREATE TABLE IF NOT EXISTS `branch_table` (
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(128) NOT NULL COMMENT '所属全局事务ID',
    `transaction_id` BIGINT COMMENT '事务ID',
    `resource_group_id` VARCHAR(32) COMMENT '资源组ID',
    `resource_id` VARCHAR(256) COMMENT '资源ID，通常是数据库连接信息',
    `branch_type` VARCHAR(8) COMMENT '分支类型：AT、TCC、SAGA、XA',
    `status` TINYINT COMMENT '分支状态：1-Registered，2-PhaseOne_Done，3-PhaseOne_Failed，4-PhaseOne_Timeout，5-PhaseTwo_Committed，6-PhaseTwo_CommitFailed_Retryable，7-PhaseTwo_CommitFailed_Unretryable，8-PhaseTwo_Rollbacked，9-PhaseTwo_RollbackFailed_Retryable，10-PhaseTwo_RollbackFailed_Unretryable',
    `client_id` VARCHAR(64) COMMENT '客户端ID',
    `application_data` VARCHAR(2000) COMMENT '应用附加数据',
    `gmt_create` DATETIME COMMENT '创建时间',
    `gmt_modified` DATETIME COMMENT '修改时间',
    PRIMARY KEY (`branch_id`),
    KEY `idx_xid` (`xid`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '分支事务表';

-- ============================================================
-- 全局锁表：实现全局事务隔离
-- ============================================================
CREATE TABLE IF NOT EXISTS `lock_table` (
    `row_key` VARCHAR(128) NOT NULL COMMENT '行锁Key，格式：资源ID + 表名 + 主键值',
    `xid` VARCHAR(128) COMMENT '持有锁的全局事务ID',
    `transaction_id` BIGINT COMMENT '事务ID',
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `resource_id` VARCHAR(256) COMMENT '资源ID',
    `table_name` VARCHAR(32) COMMENT '表名',
    `pk` VARCHAR(36) COMMENT '主键值',
    `status` TINYINT NOT NULL DEFAULT '0' COMMENT '锁状态：0-未锁定，1-已锁定',
    `gmt_create` DATETIME COMMENT '创建时间',
    `gmt_modified` DATETIME COMMENT '修改时间',
    PRIMARY KEY (`row_key`),
    KEY `idx_status` (`status`),
    KEY `idx_branch_id` (`branch_id`),
    KEY `idx_xid_and_branch_id` (`xid`, `branch_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '全局锁表';

-- ============================================================
-- 分布式锁表：防止并发冲突
-- ============================================================
CREATE TABLE IF NOT EXISTS `distributed_lock` (
    `lock_key` VARCHAR(20) NOT NULL COMMENT '锁Key',
    `lock_value` VARCHAR(20) NOT NULL COMMENT '锁Value',
    `expire` BIGINT COMMENT '过期时间戳',
    PRIMARY KEY (`lock_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '分布式锁表';

-- ============================================================
-- 事务分组表：记录事务分组与服务集群的映射关系
-- ============================================================
CREATE TABLE IF NOT EXISTS `vgroup_table` (
    `vgroup` VARCHAR(64) NOT NULL COMMENT '事务分组名称',
    `namespace` VARCHAR(64) NOT NULL DEFAULT 'public' COMMENT '命名空间',
    `cluster` VARCHAR(64) NOT NULL COMMENT 'Seata Server 集群名',
    PRIMARY KEY (`vgroup`, `namespace`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '事务分组表';

-- 插入默认的事务分组映射
-- 说明：default_tx_group 是事务分组名，default 是 Seata Server 集群名
INSERT INTO `vgroup_table` (`vgroup`, `namespace`, `cluster`) VALUES ('default_tx_group', 'public', 'default');
