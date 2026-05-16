package com.store.commission.controller;

import com.store.commission.model.*;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/returns")
@CrossOrigin(origins = "*")
public class ReturnController {

    @Autowired
    private InMemoryRepository repository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping
    public ResponseEntity<Map<String, Object>> getReturns(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String returnNo) {
        
        List<ReturnOrder> allReturns = repository.findAllReturnOrders();
        
        if (status != null && !status.isEmpty()) {
            allReturns = allReturns.stream()
                .filter(r -> status.equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());
        }
        
        if (returnNo != null && !returnNo.isEmpty()) {
            allReturns = allReturns.stream()
                .filter(r -> r.getReturnNo() != null && r.getReturnNo().contains(returnNo))
                .collect(Collectors.toList());
        }
        
        int total = allReturns.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        
        List<ReturnOrder> pagedReturns = start < total 
            ? allReturns.subList(start, end) 
            : new java.util.ArrayList<>();
        
        List<Map<String, Object>> result = pagedReturns.stream()
            .map(this::convertToReturnDTO)
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", result);
        response.put("total", total);
        response.put("page", page);
        response.put("pageSize", pageSize);
        
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> convertToReturnDTO(ReturnOrder returnOrder) {
        Map<String, Object> dto = new HashMap<>();
        
        dto.put("id", returnOrder.getId());
        dto.put("return_no", returnOrder.getReturnNo());
        dto.put("return_amount", returnOrder.getReturnAmount());
        dto.put("status", returnOrder.getStatus().toLowerCase());
        dto.put("created_at", returnOrder.getReturnTime() != null ? 
            returnOrder.getReturnTime().format(DATE_FORMATTER) : "");
        dto.put("reason", returnOrder.getReason());
        dto.put("commission_deduct", returnOrder.getCommissionReversed() ? 
            calculateCommissionDeduct(returnOrder) : 0);
        
        Order originalOrder = repository.findOrderById(returnOrder.getOriginalOrderId()).orElse(null);
        if (originalOrder != null) {
            dto.put("order_no", "ORD" + String.format("%06d", originalOrder.getId()));
            dto.put("customer_name", originalOrder.getCustomerName() != null ? 
                originalOrder.getCustomerName() : "未知客户");
            dto.put("customer_phone", originalOrder.getCustomerPhone());
            
            Employee employee = repository.findEmployeeById(originalOrder.getEmployeeId()).orElse(null);
            dto.put("employee_name", employee != null ? employee.getName() : "未知员工");
            
            List<OrderItem> items = repository.findOrderItemsByOrderId(originalOrder.getId());
            if (!items.isEmpty()) {
                Product product = items.get(0).getProduct();
                dto.put("product_name", product != null ? product.getName() : "未知商品");
            } else {
                dto.put("product_name", "未知商品");
            }
        } else {
            dto.put("order_no", "原订单已删除");
            dto.put("customer_name", "未知客户");
            dto.put("customer_phone", "");
            dto.put("employee_name", "未知员工");
            dto.put("product_name", "未知商品");
        }
        
        return dto;
    }

    private BigDecimal calculateCommissionDeduct(ReturnOrder returnOrder) {
        Order originalOrder = repository.findOrderById(returnOrder.getOriginalOrderId()).orElse(null);
        if (originalOrder == null) {
            return BigDecimal.ZERO;
        }
        
        List<Commission> commissions = repository.findCommissionsByOrderId(originalOrder.getId());
        return commissions.stream()
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getReturnById(@PathVariable Long id) {
        return repository.findReturnOrderById(id)
            .map(this::convertToReturnDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createReturn(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long originalOrderId = Long.valueOf(request.get("originalOrderId").toString());
            BigDecimal returnAmount = new BigDecimal(request.get("returnAmount").toString());
            String reason = request.get("reason") != null ? request.get("reason").toString() : "";
            
            Order originalOrder = repository.findOrderById(originalOrderId)
                .orElse(null);
            
            if (originalOrder == null) {
                response.put("error", "原订单不存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (!"COMPLETED".equals(originalOrder.getStatus())) {
                response.put("error", "原订单未完成，无法退货");
                return ResponseEntity.badRequest().body(response);
            }
            
            ReturnOrder returnOrder = new ReturnOrder();
            returnOrder.setId(repository.generateReturnOrderId());
            returnOrder.setOriginalOrderId(originalOrderId);
            returnOrder.setReturnTime(LocalDateTime.now());
            returnOrder.setReturnAmount(returnAmount);
            returnOrder.setStatus("PENDING");
            returnOrder.setCommissionReversed(false);
            returnOrder.setReason(reason);
            returnOrder.setReturnNo("RET" + String.format("%06d", returnOrder.getId()));
            
            repository.saveReturnOrder(returnOrder);
            
            response.put("success", true);
            response.put("message", "退货申请创建成功");
            response.put("data", convertToReturnDTO(returnOrder));
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建退货申请失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveReturn(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        ReturnOrder returnOrder = repository.findReturnOrderById(id).orElse(null);
        if (returnOrder == null) {
            response.put("success", false);
            response.put("message", "退货订单不存在");
            return ResponseEntity.notFound().build();
        }
        
        if (!"PENDING".equals(returnOrder.getStatus())) {
            response.put("success", false);
            response.put("message", "该退货订单已处理");
            return ResponseEntity.badRequest().body(response);
        }
        
        returnOrder.setStatus("APPROVED");
        returnOrder.setCommissionReversed(true);
        repository.saveReturnOrder(returnOrder);
        
        Order originalOrder = repository.findOrderById(returnOrder.getOriginalOrderId()).orElse(null);
        if (originalOrder != null) {
            originalOrder.setStatus("RETURNED");
            repository.saveOrder(originalOrder);
        }
        
        List<Commission> commissions = repository.findCommissionsByOrderId(returnOrder.getOriginalOrderId());
        for (Commission commission : commissions) {
            commission.setStatus("REVERSED");
            repository.saveCommission(commission);
        }
        
        response.put("success", true);
        response.put("message", "退货申请已审核通过，提成已冲回");
        response.put("data", convertToReturnDTO(returnOrder));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectReturn(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        ReturnOrder returnOrder = repository.findReturnOrderById(id).orElse(null);
        if (returnOrder == null) {
            response.put("success", false);
            response.put("message", "退货订单不存在");
            return ResponseEntity.notFound().build();
        }
        
        if (!"PENDING".equals(returnOrder.getStatus())) {
            response.put("success", false);
            response.put("message", "该退货订单已处理");
            return ResponseEntity.badRequest().body(response);
        }
        
        returnOrder.setStatus("REJECTED");
        repository.saveReturnOrder(returnOrder);
        
        response.put("success", true);
        response.put("message", "退货申请已驳回");
        response.put("data", convertToReturnDTO(returnOrder));
        return ResponseEntity.ok(response);
    }
}
