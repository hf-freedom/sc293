package com.store.commission.controller;

import com.store.commission.model.Order;
import com.store.commission.model.OrderItem;
import com.store.commission.model.ReturnOrder;
import com.store.commission.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Long employeeId = Long.valueOf(request.get("employeeId").toString());
            Long activityId = request.get("activityId") != null ? 
                Long.valueOf(request.get("activityId").toString()) : null;
            String customerName = request.get("customerName") != null ? 
                request.get("customerName").toString() : "";
            String customerPhone = request.get("customerPhone") != null ? 
                request.get("customerPhone").toString() : "";
            String remark = request.get("remark") != null ? 
                request.get("remark").toString() : "";
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> itemsData = (List<Map<String, Object>>) request.get("items");
            
            Order created = orderService.createOrder(employeeId, activityId, customerName, 
                customerPhone, itemsData, remark);
            
            response.put("success", true);
            response.put("message", "订单创建成功");
            response.put("data", created);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "订单创建失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String status) {
        
        List<Order> orders;
        if (employeeId != null) {
            orders = orderService.getOrdersByEmployeeId(employeeId);
        } else if (status != null) {
            orders = orderService.getOrdersByStatus(status);
        } else {
            orders = orderService.getAllOrders();
        }
        
        int total = orders.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        
        List<Order> pagedOrders = start < total 
            ? orders.subList(start, end) 
            : new java.util.ArrayList<>();
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", pagedOrders);
        response.put("total", total);
        response.put("page", page);
        response.put("pageSize", pageSize);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/items")
    public ResponseEntity<List<OrderItem>> getOrderItems(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderItems(id));
    }
    
    @GetMapping("/abnormal")
    public ResponseEntity<List<Order>> getAbnormalOrders() {
        return ResponseEntity.ok(orderService.getAbnormalOrders());
    }
    
    @PostMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeOrder(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Order completed = orderService.completeOrder(id);
            response.put("success", true);
            response.put("message", "订单完成成功");
            response.put("data", completed);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<Order> approveAbnormalOrder(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            String note = body != null ? body.get("note") : null;
            Order approved = orderService.approveAbnormalOrder(id, note);
            return ResponseEntity.ok(approved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PostMapping("/return")
    public ResponseEntity<ReturnOrder> createReturnOrder(@RequestBody Map<String, Object> request) {
        try {
            Long originalOrderId = Long.valueOf(request.get("originalOrderId").toString());
            BigDecimal returnAmount = new BigDecimal(request.get("returnAmount").toString());
            ReturnOrder returnOrder = orderService.createReturnOrder(originalOrderId, returnAmount);
            return ResponseEntity.ok(returnOrder);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/employee/{employeeId}/daily")
    public ResponseEntity<BigDecimal> getEmployeeDailySales(
            @PathVariable Long employeeId,
            @RequestParam(required = false) String date) {
        java.time.LocalDate queryDate = date != null ? 
            java.time.LocalDate.parse(date) : 
            java.time.LocalDate.now();
        BigDecimal sales = orderService.getEmployeeDailySales(employeeId, queryDate);
        return ResponseEntity.ok(sales);
    }
}
