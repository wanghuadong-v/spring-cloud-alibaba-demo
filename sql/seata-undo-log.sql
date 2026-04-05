-- ============================================================
-- Seata AT 模式 undo_log 表创建脚本
-- 
-- 用途：AT 模式下，每个参与分布式事务的数据库都需要此表
-- 原理：Seata 通过此表记录数据修改前后的镜像，实现自动回滚
-- 
-- 需要在以下数据库执行：
-- 1. spring_cloud_demo_user
-- 2. spring_cloud_demo_order  
-- 3. spring_cloud_demo_account
-- ============================================================

-- 注意：请在每个业务数据库中执行以下 SQL

CREATE TABLE IF NOT EXISTS `undo_log` (
    `branch_id` BIGINT NOT NULL COMMENT '分支事务ID',
    `xid` VARCHAR(128) NOT NULL COMMENT '全局事务ID',
    `context` VARCHAR(128) NOT NULL COMMENT '上下文信息，用于序列化',
    `rollback_info` LONGBLOB NOT NULL COMMENT '回滚信息，记录数据修改前后的镜像',
    `log_status` INT NOT NULL COMMENT '日志状态：0-正常，1-已回滚',
    `log_created` DATETIME(6) NOT NULL COMMENT '创建时间',
    `log_modified` DATETIME(6) NOT NULL COMMENT '修改时间',
    PRIMARY KEY (`branch_id`),
    UNIQUE KEY `ux_undo_log` (`xid`, `branch_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = 'AT 模式回滚日志表';

-- ============================================================
-- undo_log 工作原理说明：
-- 
-- 1. 执行 UPDATE user SET name='张三' WHERE id=1
-- 
-- 2. Seata 自动记录：
--    - 前镜像：id=1, name='李四'（修改前的数据）
--    - 后镜像：id=1, name='张三'（修改后的数据）
-- 
-- 3. 如果全局事务提交成功，删除 undo_log 记录
-- 
-- 4. 如果全局事务需要回滚：
--    - 根据 undo_log 中的前镜像，自动生成反向 SQL：
--      UPDATE user SET name='李四' WHERE id=1
-- ============================================================
