package com.store.commission.service;

import com.store.commission.model.*;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CommissionService {
    
    private final InMemoryRepository repository;
    private final ActivityService activityService;
    
    public CommissionService(InMemoryRepository repository, ActivityService activityService) {
        this.repository = repository;
        this.activityService = activityService;
    }
    
    public Commission calculateCommission(Order order) {
        Employee employee = repository.findEmployeeById(order.getEmployeeId()).orElse(null);
        if (employee == null) {
            return null;
        }
        
        BigDecimal baseAmount = calculateBaseCommission(order);
        BigDecimal activityBonus = calculateActivityBonus(order, baseAmount);
        BigDecimal tierBonus = calculateTierBonus(order, baseAmount);
        BigDecimal totalCommission = baseAmount.add(activityBonus).add(tierBonus);
        
        Commission commission = new Commission(
            null,
            order.getEmployeeId(),
            order.getId(),
            baseAmount,
            activityBonus,
            tierBonus,
            totalCommission
        );
        
        commission.setEmployee(employee);
        commission.setOrder(order);
        
        return repository.saveCommission(commission);
    }
    
    private BigDecimal calculateBaseCommission(Order order) {
        List<OrderItem> items = repository.findOrderItemsByOrderId(order.getId());
        BigDecimal totalCommission = BigDecimal.ZERO;
        
        for (OrderItem item : items) {
            Product product = repository.findProductById(item.getProductId()).orElse(null);
            if (product != null && product.getCommissionRate() != null) {
                BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                BigDecimal itemCommission = itemTotal.multiply(product.getCommissionRate());
                totalCommission = totalCommission.add(itemCommission);
                item.setCommission(itemCommission);
                repository.saveOrderItem(item);
            }
        }
        
        return totalCommission.setScale(2, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateActivityBonus(Order order, BigDecimal baseCommission) {
        LocalDate orderDate = order.getOrderTime().toLocalDate();
        List<Activity> activeActivities = activityService.getActiveActivities(orderDate);
        
        if (activeActivities.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal maxMultiplier = activeActivities.stream()
            .map(Activity::getBonusMultiplier)
            .max(BigDecimal::compareTo)
            .orElse(BigDecimal.ONE);
        
        if (maxMultiplier.compareTo(BigDecimal.ONE) > 0) {
            BigDecimal bonus = baseCommission.multiply(maxMultiplier.subtract(BigDecimal.ONE));
            return bonus.setScale(2, RoundingMode.HALF_UP);
        }
        
        return BigDecimal.ZERO;
    }
    
    private BigDecimal calculateTierBonus(Order order, BigDecimal baseCommission) {
        LocalDate today = order.getOrderTime().toLocalDate();
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());
        
        BigDecimal teamTotal = repository.calculateTeamTotalAmount(monthStart, monthEnd);
        List<CommissionRule> rules = repository.findCommissionRulesSorted();
        
        for (CommissionRule rule : rules) {
            if (teamTotal.compareTo(rule.getTeamTarget()) >= 0) {
                BigDecimal bonus = baseCommission.multiply(rule.getTierBonusRate());
                return bonus.setScale(2, RoundingMode.HALF_UP);
            }
        }
        
        return BigDecimal.ZERO;
    }
    
    public Optional<Commission> getCommissionById(Long id) {
        return repository.findCommissionById(id);
    }
    
    public List<Commission> getAllCommissions() {
        return repository.findAllCommissions();
    }
    
    public List<Commission> getCommissionsByEmployeeId(Long employeeId) {
        return repository.findCommissionsByEmployeeId(employeeId);
    }
    
    public List<Commission> getPendingCommissions() {
        return repository.findCommissionsByStatus("PENDING");
    }
    
    public List<Commission> getSettledCommissions() {
        return repository.findCommissionsByStatus("SETTLED");
    }
    
    public Commission settleCommission(Long commissionId) {
        Optional<Commission> optCommission = repository.findCommissionById(commissionId);
        if (optCommission.isPresent()) {
            Commission commission = optCommission.get();
            commission.setStatus("SETTLED");
            commission.setSettleTime(java.time.LocalDateTime.now());
            return repository.saveCommission(commission);
        }
        return null;
    }
    
    public BigDecimal getEmployeeTotalCommission(Long employeeId) {
        return repository.findCommissionsByEmployeeId(employeeId).stream()
            .filter(c -> "SETTLED".equals(c.getStatus()))
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public BigDecimal getEmployeePendingCommission(Long employeeId) {
        return repository.findCommissionsByEmployeeId(employeeId).stream()
            .filter(c -> "PENDING".equals(c.getStatus()))
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
