package com.store.commission.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Activity {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal bonusMultiplier;
    private String status;
    
    public Activity() {}
    
    public Activity(Long id, String name, LocalDate startDate, LocalDate endDate, BigDecimal bonusMultiplier) {
        this.id = id;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.bonusMultiplier = bonusMultiplier;
        this.status = "ACTIVE";
    }
    
    public boolean isActive(LocalDate date) {
        return "ACTIVE".equals(status) && 
               !date.isBefore(startDate) && 
               !date.isAfter(endDate);
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getBonusMultiplier() { return bonusMultiplier; }
    public void setBonusMultiplier(BigDecimal bonusMultiplier) { this.bonusMultiplier = bonusMultiplier; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
