-- ============================================================
-- 测试数据 — 抽奖返利平台
-- 创建活动、奖品、规则等测试数据
-- ============================================================

-- 1. 测试活动
INSERT INTO `activity` (`activity_id`, `name`, `start_time`, `end_time`, `status`)
VALUES ('ACT_TEST_001', '五一狂欢抽奖', '2026-01-01 00:00:00', '2027-12-31 23:59:59', 1)
ON DUPLICATE KEY UPDATE `name`=VALUES(`name`);

-- 2. 活动规则
INSERT INTO `activity_rule` (`activity_id`, `rule_type`, `params`, `status`)
VALUES ('ACT_TEST_001', 'DRAW_COST', '{"costPoints": 10}', 0)
ON DUPLICATE KEY UPDATE `rule_type`=VALUES(`rule_type`);

INSERT INTO `activity_rule` (`activity_id`, `rule_type`, `params`, `status`)
VALUES ('ACT_TEST_001', 'GUARANTEE_THRESHOLD', '{"mapping": {"0": 50, "100": 30, "500": 20}}', 0)
ON DUPLICATE KEY UPDATE `rule_type`=VALUES(`rule_type`);

INSERT INTO `activity_rule` (`activity_id`, `rule_type`, `params`, `status`)
VALUES ('ACT_TEST_001', 'SIGN_IN_BONUS', '{"basePoints": 10, "bonusDay": 5, "multiplier": 2}', 0)
ON DUPLICATE KEY UPDATE `rule_type`=VALUES(`rule_type`);

INSERT INTO `activity_rule` (`activity_id`, `rule_type`, `params`, `status`)
VALUES ('ACT_TEST_001', 'RATE_LIMIT', '{"maxPerSecond": 5}', 0)
ON DUPLICATE KEY UPDATE `rule_type`=VALUES(`rule_type`);

-- 3. 奖品池
INSERT INTO `prize_pool` (`activity_id`, `version`)
VALUES ('ACT_TEST_001', 1)
ON DUPLICATE KEY UPDATE `version`=VALUES(`version`);

-- 4. 奖品（概率为万分比）
INSERT INTO `prize` (`prize_id`, `activity_id`, `name`, `type`, `value`, `total_stock`, `remain_stock`, `probability`, `status`)
VALUES
('PZ_THANKS_001', 'ACT_TEST_001', '谢谢参与', 'THANKS', 0, 999999, 999999, 5000, 0),
('PZ_POINT_10', 'ACT_TEST_001', '10积分返还', 'POINT_RETURN', 10, 50000, 50000, 2000, 0),
('PZ_POINT_50', 'ACT_TEST_001', '50积分返还', 'POINT_RETURN', 50, 10000, 10000, 1500, 0),
('PZ_POINT_100', 'ACT_TEST_001', '100积分返还', 'POINT_RETURN', 100, 5000, 5000, 800, 0),
('PZ_COUPON_5', 'ACT_TEST_001', '5元优惠券', 'COUPON', 500, 2000, 2000, 400, 0),
('PZ_COUPON_10', 'ACT_TEST_001', '10元优惠券', 'COUPON', 1000, 1000, 1000, 200, 0),
('PZ_PHYSICAL_PHONE', 'ACT_TEST_001', '手机', 'PHYSICAL', 500000, 10, 10, 50, 0),
('PZ_PHYSICAL_WATCH', 'ACT_TEST_001', '手表', 'PHYSICAL', 200000, 20, 20, 30, 0),
('PZ_GUARANTEE_001', 'ACT_TEST_001', '保底积分50', 'GUARANTEE', 50, 99999, 99999, 0, 0)
ON DUPLICATE KEY UPDATE `name`=VALUES(`name`);