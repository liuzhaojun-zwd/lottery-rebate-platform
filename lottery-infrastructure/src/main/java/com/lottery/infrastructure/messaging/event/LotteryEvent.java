package com.lottery.infrastructure.messaging.event;

/**
 * Kafka 事件基类 — 所有事件统一格式
 */
public class LotteryEvent {

    private String eventId;       // 幂等ID (UUID)
    private String eventType;     // 事件类型
    private String userId;        // 用户ID
    private String sourceId;      // 来源ID
    private Object payload;       // 事件载荷 (JSON)
    private Long timestamp;

    public LotteryEvent() {}

    public LotteryEvent(String eventId, String eventType, String userId, String sourceId, Object payload) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.userId = userId;
        this.sourceId = sourceId;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public Object getPayload() { return payload; }
    public void setPayload(Object payload) { this.payload = payload; }
    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
}