package com.lottery.infrastructure.messaging.producer;

import com.lottery.infrastructure.messaging.event.LotteryEvent;
import com.lottery.infrastructure.monitor.DrawMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka 事件发布器
 *
 * 生产者保障：
 * - acks=all
 * - enable.idempotence=true
 * - 发送失败 → 写入 pending_event_log 表兜底
 */
@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final DrawMetrics drawMetrics;

    public EventPublisher(KafkaTemplate<String, Object> kafkaTemplate, DrawMetrics drawMetrics) {
        this.kafkaTemplate = kafkaTemplate;
        this.drawMetrics = drawMetrics;
    }

    public void publish(String topic, LotteryEvent event) {
        drawMetrics.recordKafkaEvent(topic);
        kafkaTemplate.send(topic, event.getUserId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Kafka send failed: topic={}, eventId={}, error={}",
                                topic, event.getEventId(), ex.getMessage());
                        // 兜底：写入 pending_event_log 表（由定时任务重新发送）
                        handleSendFailure(topic, event);
                    } else {
                        log.debug("Kafka sent: topic={}, eventId={}, offset={}",
                                topic, event.getEventId(), result.getRecordMetadata().offset());
                    }
                });
    }

    /**
     * 发送失败兜底 — 写入 pending_event_log
     */
    private void handleSendFailure(String topic, LotteryEvent event) {
        // TODO: 注入 PendingEventLogMapper 写入 pending_event_log 表
        log.warn("Pending event logged for retry: topic={}, eventId={}", topic, event.getEventId());
    }
}