package com.lottery.common.constant;

/**
 * 系统通用常量
 */
public interface LotteryConstants {

    String SYSTEM_NAME = "lottery-rebate-platform";

    // ---- Redis Key 前缀 ----
    String REDIS_KEY_PREFIX = "lottery:";
    String REDIS_ACCOUNT_BALANCE = REDIS_KEY_PREFIX + "account:balance:";
    String REDIS_GUARANTEE_COUNTER = REDIS_KEY_PREFIX + "guarantee:counter:";
    String REDIS_BLACKLIST = REDIS_KEY_PREFIX + "blacklist:";
    String REDIS_RATE_LIMIT = REDIS_KEY_PREFIX + "ratelimit:";
    String REDIS_LOTTERY_TX_LOG = REDIS_KEY_PREFIX + "txlog:";
    String REDIS_PRIZE_STOCK = REDIS_KEY_PREFIX + "prize:stock:";
    String REDIS_ACTIVITY_POOL = REDIS_KEY_PREFIX + "activity:pool:";
    String REDIS_SIGNIN_LOCK = REDIS_KEY_PREFIX + "signin:lock:";

    // ---- Kafka Topic ----
    String TOPIC_SIGN_IN = "lottery-sign-in-event";
    String TOPIC_DRAW_COST = "lottery-draw-cost";
    String TOPIC_DRAW_RETURN = "lottery-draw-return";
    String TOPIC_PRIZE_DELIVERY = "lottery-prize-delivery";
    String TOPIC_REBATE_APPROVED = "lottery-rebate-approved";
    String TOPIC_REBATE_REFUND = "lottery-rebate-refund";
    String TOPIC_BLACKLIST_DETECTED = "lottery-blacklist-detected";
    String TOPIC_ACTIVITY_CONFIG_CHANGE = "lottery-activity-config-change";

    // ---- 积分事务类型 ----
    String TX_TYPE_SIGN_IN = "SIGN_IN";
    String TX_TYPE_LOTTERY_COST = "LOTTERY_COST";
    String TX_TYPE_LOTTERY_RETURN = "LOTTERY_RETURN";
    String TX_TYPE_REBATE_IN = "REBATE_IN";
    String TX_TYPE_REBATE_REFUND = "REBATE_REFUND";
    String TX_TYPE_EXCHANGE_COST = "EXCHANGE_COST";

    // ---- 奖品类型 ----
    String PRIZE_TYPE_POINT_RETURN = "POINT_RETURN";
    String PRIZE_TYPE_THANKS = "THANKS";
    String PRIZE_TYPE_COUPON = "COUPON";
    String PRIZE_TYPE_PHYSICAL = "PHYSICAL";
    String PRIZE_TYPE_GUARANTEE = "GUARANTEE";
}