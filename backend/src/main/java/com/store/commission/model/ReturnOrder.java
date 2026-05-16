package com.store.commission.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReturnOrder {
    private Long id;
    private String returnNo;
    private Long originalOrderId;
    private LocalDateTime returnTime;
    private BigDecimal returnAmount;
    private String status;
    private Boolean commissionReversed;
    private String reason;
    
    public ReturnOrder() {}
    
    public ReturnOrder(Long id, Long originalOrderId, LocalDateTime returnTime, BigDecimal returnAmount) {
        this.id = id;
        this.returnNo = "RET" + String.format("%06d", id);
        this.originalOrderId = originalOrderId;
        this.returnTime = returnTime;
        this.returnAmount = returnAmount;
        this.status = "PENDING";
        this.commissionReversed = false;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReturnNo() { return returnNo; }
    public void setReturnNo(String returnNo) { this.returnNo = returnNo; }
    public Long getOriginalOrderId() { return originalOrderId; }
    public void setOriginalOrderId(Long originalOrderId) { this.originalOrderId = originalOrderId; }
    public LocalDateTime getReturnTime() { return returnTime; }
    public void setReturnTime(LocalDateTime returnTime) { this.returnTime = returnTime; }
    public BigDecimal getReturnAmount() { return returnAmount; }
    public void setReturnAmount(BigDecimal returnAmount) { this.returnAmount = returnAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getCommissionReversed() { return commissionReversed; }
    public void setCommissionReversed(Boolean commissionReversed) { this.commissionReversed = commissionReversed; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
