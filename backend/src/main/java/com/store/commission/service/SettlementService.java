package com.store.commission.service;

import com.store.commission.model.Commission;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SettlementService {
    
    private final InMemoryRepository repository;
    private final CommissionService commissionService;
    
    public SettlementService(InMemoryRepository repository, CommissionService commissionService) {
        this.repository = repository;
        this.commissionService = commissionService;
    }
    
    public SettlementResult monthlySettlement(LocalDate settlementDate) {
        LocalDate monthStart = settlementDate.withDayOfMonth(1);
        LocalDate monthEnd = settlementDate.withDayOfMonth(settlementDate.lengthOfMonth());
        
        SettlementResult result = new SettlementResult();
        result.setSettlementDate(settlementDate);
        result.setMonthStart(monthStart);
        result.setMonthEnd(monthEnd);
        
        List<Commission> pendingCommissions = commissionService.getPendingCommissions();
        
        for (Commission commission : pendingCommissions) {
            if (commission.getOrder() != null) {
                LocalDate orderDate = commission.getOrder().getOrderTime().toLocalDate();
                if (!orderDate.isBefore(monthStart) && !orderDate.isAfter(monthEnd)) {
                    commissionService.settleCommission(commission.getId());
                    result.incrementSettledCount();
                    result.addSettledAmount(commission.getTotalCommission());
                }
            }
        }
        
        return result;
    }
    
    public List<Commission> getSettlementReport(LocalDate startDate, LocalDate endDate) {
        return commissionService.getAllCommissions().stream()
            .filter(c -> "SETTLED".equals(c.getStatus()))
            .filter(c -> c.getSettleTime() != null)
            .filter(c -> {
                LocalDate settleDate = c.getSettleTime().toLocalDate();
                return !settleDate.isBefore(startDate) && !settleDate.isAfter(endDate);
            })
            .collect(Collectors.toList());
    }
    
    public BigDecimal getTotalSettledAmount(LocalDate startDate, LocalDate endDate) {
        return getSettlementReport(startDate, endDate).stream()
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public static class SettlementResult {
        private LocalDate settlementDate;
        private LocalDate monthStart;
        private LocalDate monthEnd;
        private int settledCount;
        private BigDecimal settledAmount = BigDecimal.ZERO;
        
        public void incrementSettledCount() {
            this.settledCount++;
        }
        
        public void addSettledAmount(BigDecimal amount) {
            this.settledAmount = this.settledAmount.add(amount);
        }
        
        public LocalDate getSettlementDate() {
            return settlementDate;
        }
        
        public void setSettlementDate(LocalDate settlementDate) {
            this.settlementDate = settlementDate;
        }
        
        public LocalDate getMonthStart() {
            return monthStart;
        }
        
        public void setMonthStart(LocalDate monthStart) {
            this.monthStart = monthStart;
        }
        
        public LocalDate getMonthEnd() {
            return monthEnd;
        }
        
        public void setMonthEnd(LocalDate monthEnd) {
            this.monthEnd = monthEnd;
        }
        
        public int getSettledCount() {
            return settledCount;
        }
        
        public void setSettledCount(int settledCount) {
            this.settledCount = settledCount;
        }
        
        public BigDecimal getSettledAmount() {
            return settledAmount;
        }
        
        public void setSettledAmount(BigDecimal settledAmount) {
            this.settledAmount = settledAmount;
        }
    }
}
