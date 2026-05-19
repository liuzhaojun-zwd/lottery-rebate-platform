-- ============================================================
-- 抽奖返利平台 — 数据库 DDL
-- Phase 1: 单 MySQL 实例 + 读写分离
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `user_id`    VARCHAR(64)  NOT NULL PRIMARY KEY COMMENT '用户ID',
    `nickname`   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    `phone`      VARCHAR(20)  NOT NULL DEFAULT '' COMMENT '手机号',
    `status`     TINYINT      NOT NULL DEFAULT 0  COMMENT '0-正常 1-冻结',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 积分账户表
CREATE TABLE IF NOT EXISTS `account` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id`    VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `balance`    BIGINT       NOT NULL DEFAULT 0 COMMENT '积分余额',
    `version`    BIGINT       NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分账户表';

-- 积分流水表（按月分区）
CREATE TABLE IF NOT EXISTS `account_tx_log` (
    `tx_id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`       VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `amount`        BIGINT       NOT NULL COMMENT '变动金额(正增负减)',
    `type`          VARCHAR(32)  NOT NULL COMMENT 'SIGN_IN/LOTTERY_COST/LOTTERY_RETURN/REBATE_IN/REBATE_REFUND/EXCHANGE_COST',
    `source_id`     VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '来源ID',
    `event_id`      VARCHAR(128) NOT NULL DEFAULT '' COMMENT '幂等ID',
    `balance_before` BIGINT      NOT NULL DEFAULT 0,
    `balance_after`  BIGINT      NOT NULL DEFAULT 0,
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`tx_id`, `created_at`),
    KEY `idx_user_id` (`user_id`, `created_at`),
    UNIQUE KEY `uk_event_id` (`event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水表'
PARTITION BY RANGE (TO_DAYS(`created_at`)) (
    PARTITION p202601 VALUES LESS THAN (TO_DAYS('2026-02-01')),
    PARTITION p202602 VALUES LESS THAN (TO_DAYS('2026-03-01')),
    PARTITION p202603 VALUES LESS THAN (TO_DAYS('2026-04-01')),
    PARTITION p202604 VALUES LESS THAN (TO_DAYS('2026-05-01')),
    PARTITION p202605 VALUES LESS THAN (TO_DAYS('2026-06-01')),
    PARTITION p202606 VALUES LESS THAN (TO_DAYS('2026-07-01')),
    PARTITION p202607 VALUES LESS THAN (TO_DAYS('2026-08-01')),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);

-- 签到记录表
CREATE TABLE IF NOT EXISTS `sign_in_record` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id`          VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `sign_in_date`     DATE         NOT NULL COMMENT '签到日期',
    `consecutive_days` INT          NOT NULL DEFAULT 1 COMMENT '连续签到天数',
    `points_earned`    BIGINT       NOT NULL DEFAULT 0 COMMENT '获得积分',
    `bonus_applied`    TINYINT      NOT NULL DEFAULT 0 COMMENT '是否触发翻倍',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_user_date` (`user_id`, `sign_in_date`),
    KEY `idx_user_id` (`user_id`, `sign_in_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- 活动表
CREATE TABLE IF NOT EXISTS `activity` (
    `activity_id` VARCHAR(64)  NOT NULL PRIMARY KEY COMMENT '活动ID',
    `name`        VARCHAR(128) NOT NULL COMMENT '活动名称',
    `start_time`  DATETIME     NOT NULL COMMENT '开始时间',
    `end_time`    DATETIME     NOT NULL COMMENT '结束时间',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-草稿 1-进行中 2-已结束 3-已关闭',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 活动规则表
CREATE TABLE IF NOT EXISTS `activity_rule` (
    `rule_id`     BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `activity_id` VARCHAR(64)  NOT NULL COMMENT '活动ID',
    `rule_type`   VARCHAR(64)  NOT NULL COMMENT '规则类型',
    `params`      JSON         NOT NULL COMMENT '规则参数(JSON)',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-启用 1-停用',
    KEY `idx_activity` (`activity_id`, `rule_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动规则表';

-- 奖品表
CREATE TABLE IF NOT EXISTS `prize` (
    `prize_id`     VARCHAR(64)  NOT NULL PRIMARY KEY COMMENT '奖品ID',
    `activity_id`  VARCHAR(64)  NOT NULL COMMENT '所属活动ID',
    `name`         VARCHAR(128) NOT NULL COMMENT '奖品名称',
    `type`         VARCHAR(32)  NOT NULL COMMENT 'POINT_RETURN/THANKS/COUPON/PHYSICAL/GUARANTEE',
    `value`        BIGINT       NOT NULL DEFAULT 0 COMMENT '价值(积分值/面额)',
    `total_stock`  BIGINT       NOT NULL DEFAULT 0 COMMENT '总库存',
    `remain_stock` BIGINT       NOT NULL DEFAULT 0 COMMENT '剩余库存',
    `probability`  INT          NOT NULL DEFAULT 0 COMMENT '基准概率(万分比)',
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '0-启用 1-停用',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY `idx_activity` (`activity_id`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖品表';

-- 奖品池表
CREATE TABLE IF NOT EXISTS `prize_pool` (
    `pool_id`     BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `activity_id` VARCHAR(64)  NOT NULL COMMENT '活动ID',
    `version`     BIGINT       NOT NULL DEFAULT 0 COMMENT '版本号(热更新)',
    UNIQUE KEY `uk_activity` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖品池表';

-- 奖品解锁规则表
CREATE TABLE IF NOT EXISTS `prize_unlock_rule` (
    `id`              BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `activity_id`     VARCHAR(64) NOT NULL COMMENT '活动ID',
    `prize_id`        VARCHAR(64) NOT NULL COMMENT '奖品ID',
    `rule_type`       VARCHAR(32) NOT NULL COMMENT 'CONTINUOUS_DRAW / POINT_THRESHOLD',
    `required_count`  INT         NOT NULL DEFAULT 0 COMMENT '所需连续抽奖次数',
    `required_balance` BIGINT     NOT NULL DEFAULT 0 COMMENT '所需积分余额',
    KEY `idx_activity_prize` (`activity_id`, `prize_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖品解锁规则表';

-- 抽奖订单表
CREATE TABLE IF NOT EXISTS `draw_order` (
    `draw_id`          VARCHAR(64)  NOT NULL PRIMARY KEY COMMENT '抽奖ID',
    `user_id`          VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `activity_id`      VARCHAR(64)  NOT NULL COMMENT '活动ID',
    `cost_points`      BIGINT       NOT NULL DEFAULT 0 COMMENT '消耗积分',
    `result_prize_id`  VARCHAR(64)  DEFAULT NULL COMMENT '中奖奖品ID',
    `result_type`      VARCHAR(32)  NOT NULL DEFAULT 'THANKS' COMMENT '结果类型',
    `return_points`    BIGINT       NOT NULL DEFAULT 0 COMMENT '返还积分',
    `is_guarantee_hit` TINYINT      NOT NULL DEFAULT 0 COMMENT '是否触发保底',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY `idx_user_id` (`user_id`, `created_at`),
    KEY `idx_activity` (`activity_id`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抽奖订单表';

-- 保底计数器表
CREATE TABLE IF NOT EXISTS `guarantee_counter` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id`       VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `activity_id`   VARCHAR(64)  NOT NULL COMMENT '活动ID',
    `current_count` INT          NOT NULL DEFAULT 0 COMMENT '当前已累计次数',
    `last_draw_at`  DATETIME     DEFAULT NULL COMMENT '最近抽奖时间',
    UNIQUE KEY `uk_user_activity` (`user_id`, `activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保底计数器表';

-- 抽奖事务日志表（降级兜底用）
CREATE TABLE IF NOT EXISTS `lottery_draw_tx_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `draw_id`     VARCHAR(64)  NOT NULL COMMENT '抽奖ID',
    `user_id`     VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `cost_points` BIGINT       NOT NULL COMMENT '预扣积分',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-待处理 1-已完成 2-已回滚',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_draw_id` (`draw_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抽奖事务日志表';

-- 黑名单记录表
CREATE TABLE IF NOT EXISTS `blacklist_entry` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `user_id`     VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `reason`      VARCHAR(256) NOT NULL DEFAULT '' COMMENT '原因',
    `detected_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '检测时间',
    `expires_at`  DATETIME     DEFAULT NULL COMMENT '过期时间',
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='黑名单表';

-- 返利订单表
CREATE TABLE IF NOT EXISTS `rebate_order` (
    `order_id`   VARCHAR(64)  NOT NULL PRIMARY KEY COMMENT '订单ID',
    `user_id`    VARCHAR(64)  NOT NULL COMMENT '用户ID',
    `amount`     BIGINT       NOT NULL COMMENT '返利积分',
    `status`     VARCHAR(32)  NOT NULL DEFAULT 'PENDING_AUDIT' COMMENT 'PENDING_AUDIT/APPROVED/REJECTED/TIMEOUT_REFUNDED/DELIVERED',
    `remark`     VARCHAR(256) DEFAULT '' COMMENT '备注',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='返利订单表';

-- 审核记录表
CREATE TABLE IF NOT EXISTS `audit_task` (
    `task_id`    BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `order_id`   VARCHAR(64)  NOT NULL COMMENT '返利订单ID',
    `auditor_id` VARCHAR(64)  NOT NULL COMMENT '审核人ID',
    `result`     VARCHAR(32)  NOT NULL COMMENT 'APPROVED/REJECTED',
    `remark`     VARCHAR(256) DEFAULT '' COMMENT '审核意见',
    `audit_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

-- Kafka 待发送事件日志表（降级兜底）
CREATE TABLE IF NOT EXISTS `pending_event_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    `event_type`  VARCHAR(64)  NOT NULL COMMENT '事件类型',
    `payload`     JSON         NOT NULL COMMENT '事件内容',
    `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '0-待发送 1-已发送 2-发送失败',
    `retry_count` INT          NOT NULL DEFAULT 0 COMMENT '重试次数',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY `idx_status` (`status`, `created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='待发送事件表';