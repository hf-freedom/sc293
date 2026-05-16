package com.store.commission.model;

import java.math.BigDecimal;

public class Product {
    private Long id;
    private String name;
    private String category;
    private BigDecimal costPrice;
    private BigDecimal sellPrice;
    private BigDecimal commissionRate;
    private String status;
    
    public Product() {}
    
    public Product(Long id, String name, String category, BigDecimal costPrice, 
                   BigDecimal sellPrice, BigDecimal commissionRate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.commissionRate = commissionRate;
        this.status = "ACTIVE";
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }
    public BigDecimal getSellPrice() { return sellPrice; }
    public void setSellPrice(BigDecimal sellPrice) { this.sellPrice = sellPrice; }
    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
