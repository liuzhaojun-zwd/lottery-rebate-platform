package com.lottery.domain.rebate.model;

import java.time.LocalDateTime;

/**
 * 审核记录
 */
public class AuditTask {

    private Long taskId;
    private String orderId;
    private String auditorId;
    private String result;            // APPROVED / REJECTED
    private String remark;
    private LocalDateTime auditAt;

    public AuditTask() {}

    public AuditTask(String orderId, String auditorId, String result, String remark) {
        this.orderId = orderId;
        this.auditorId = auditorId;
        this.result = result;
        this.remark = remark;
        this.auditAt = LocalDateTime.now();
    }

    // ---- getters/setters ----
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getAuditorId() { return auditorId; }
    public void setAuditorId(String auditorId) { this.auditorId = auditorId; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getAuditAt() { return auditAt; }
    public void setAuditAt(LocalDateTime auditAt) { this.auditAt = auditAt; }
}