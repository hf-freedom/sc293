package com.store.commission.model;

import java.math.BigDecimal;

public class CommissionRule {
    private Long id;
    private BigDecimal teamTarget;
    private BigDecimal achievementRate;
    private BigDecimal tierBonusRate;
    private Integer tierLevel;
    
    public CommissionRule() {}
    
    public CommissionRule(Long id, BigDecimal teamTarget, BigDecimal achievementRate, 
                         BigDecimal tierBonusRate, Integer tierLevel) {
        this.id = id;
        this.teamTarget = teamTarget;
        this.achievementRate = achievementRate;
        this.tierBonusRate = tierBonusRate;
        this.tierLevel = tierLevel;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getTeamTarget() { return teamTarget; }
    public void setTeamTarget(BigDecimal teamTarget) { this.teamTarget = teamTarget; }
    public BigDecimal getAchievementRate() { return achievementRate; }
    public void setAchievementRate(BigDecimal achievementRate) { this.achievementRate = achievementRate; }
    public BigDecimal getTierBonusRate() { return tierBonusRate; }
    public void setTierBonusRate(BigDecimal tierBonusRate) { this.tierBonusRate = tierBonusRate; }
    public Integer getTierLevel() { return tierLevel; }
    public void setTierLevel(Integer tierLevel) { this.tierLevel = tierLevel; }
}
