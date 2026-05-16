package com.store.commission.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Commission {
    private Long id;
    private Long employeeId;
    private Long orderId;
    private BigDecimal baseAmount;
    private BigDecimal activityBonus;
    private BigDecimal tierBonus;
    private BigDecimal totalCommission;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime settleTime;
    private Employee employee;
    private Order order;
    
    public Commission() {}
    
    public Commission(Long id, Long employeeId, Long orderId, BigDecimal baseAmount,
                      BigDecimal activityBonus, BigDecimal tierBonus, BigDecimal totalCommission) {
        this.id = id;
        this.employeeId = employeeId;
        this.orderId = orderId;
        this.baseAmount = baseAmount;
        this.activityBonus = activityBonus != null ? activityBonus : BigDecimal.ZERO;
        this.tierBonus = tierBonus != null ? tierBonus : BigDecimal.ZERO;
        this.totalCommission = totalCommission;
        this.status = "PENDING";
        this.createTime = LocalDateTime.now();
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public void setBaseAmount(BigDecimal baseAmount) { this.baseAmount = baseAmount; }
    public BigDecimal getActivityBonus() { return activityBonus; }
    public void setActivityBonus(BigDecimal activityBonus) { this.activityBonus = activityBonus; }
    public BigDecimal getTierBonus() { return tierBonus; }
    public void setTierBonus(BigDecimal tierBonus) { this.tierBonus = tierBonus; }
    public BigDecimal getTotalCommission() { return totalCommission; }
    public void setTotalCommission(BigDecimal totalCommission) { this.totalCommission = totalCommission; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getSettleTime() { return settleTime; }
    public void setSettleTime(LocalDateTime settleTime) { this.settleTime = settleTime; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
}
