package com.store.commission.controller;

import com.store.commission.model.Commission;
import com.store.commission.service.CommissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commissions")
public class CommissionController {
    
    private final CommissionService commissionService;
    
    public CommissionController(CommissionService commissionService) {
        this.commissionService = commissionService;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Commission> getCommission(@PathVariable Long id) {
        return commissionService.getCommissionById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<List<Commission>> getAllCommissions(
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String status) {
        List<Commission> commissions;
        if (employeeId != null) {
            commissions = commissionService.getCommissionsByEmployeeId(employeeId);
        } else if (status != null) {
            if ("PENDING".equals(status)) {
                commissions = commissionService.getPendingCommissions();
            } else if ("SETTLED".equals(status)) {
                commissions = commissionService.getSettledCommissions();
            } else {
                commissions = commissionService.getAllCommissions();
            }
        } else {
            commissions = commissionService.getAllCommissions();
        }
        return ResponseEntity.ok(commissions);
    }
    
    @PostMapping("/{id}/settle")
    public ResponseEntity<Commission> settleCommission(@PathVariable Long id) {
        Commission settled = commissionService.settleCommission(id);
        if (settled != null) {
            return ResponseEntity.ok(settled);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/batch-settle")
    public ResponseEntity<Map<String, Object>> batchSettleCommissions(
            @RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> commissionIds = (List<Long>) request.get("commissionIds");
        int successCount = 0;
        for (Long id : commissionIds) {
            if (commissionService.settleCommission(id) != null) {
                successCount++;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("total", commissionIds.size());
        result.put("success", successCount);
        result.put("failed", commissionIds.size() - successCount);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/employee/{employeeId}/total")
    public ResponseEntity<Map<String, BigDecimal>> getEmployeeCommissionSummary(@PathVariable Long employeeId) {
        BigDecimal totalCommission = commissionService.getEmployeeTotalCommission(employeeId);
        BigDecimal pendingCommission = commissionService.getEmployeePendingCommission(employeeId);
        Map<String, BigDecimal> result = new HashMap<>();
        result.put("totalSettled", totalCommission);
        result.put("pending", pendingCommission);
        return ResponseEntity.ok(result);
    }
}
