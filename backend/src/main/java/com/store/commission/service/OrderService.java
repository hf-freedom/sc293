package com.store.commission.service;

import com.store.commission.model.*;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    private final InMemoryRepository repository;
    private final CommissionService commissionService;
    private final EmployeeService employeeService;
    
    public OrderService(InMemoryRepository repository, CommissionService commissionService, 
                        EmployeeService employeeService) {
        this.repository = repository;
        this.commissionService = commissionService;
        this.employeeService = employeeService;
    }
    
    public Order createOrder(Long employeeId, List<OrderItem> items) {
        Optional<Employee> optEmployee = repository.findEmployeeById(employeeId);
        if (!optEmployee.isPresent()) {
            throw new IllegalArgumentException("员工不存在");
        }
        
        Order order = new Order(null, employeeId, java.time.LocalDateTime.now());
        order = repository.saveOrder(order);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        boolean hasAbnormal = false;
        StringBuilder abnormalReasons = new StringBuilder();
        
        for (OrderItem item : items) {
            Optional<Product> optProduct = repository.findProductById(item.getProductId());
            if (!optProduct.isPresent()) {
                throw new IllegalArgumentException("商品不存在: " + item.getProductId());
            }
            
            Product product = optProduct.get();
            item.setOrderId(order.getId());
            item.setProduct(product);
            repository.saveOrderItem(item);
            
            BigDecimal itemTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            
            BigDecimal costThreshold = product.getCostPrice().multiply(new BigDecimal("0.8"));
            if (item.getUnitPrice().compareTo(costThreshold) < 0) {
                hasAbnormal = true;
                abnormalReasons.append(String.format("[%s: 单价%.2f低于成本价%.2f的80%%]", 
                    product.getName(), item.getUnitPrice(), product.getCostPrice()));
            }
        }
        
        order.setTotalAmount(totalAmount);
        order.setItems(repository.findOrderItemsByOrderId(order.getId()));
        
        if (hasAbnormal) {
            order.setIsAbnormal(true);
            order.setAbnormalReason(abnormalReasons.toString());
        }
        
        return repository.saveOrder(order);
    }
    
    public Order createOrder(Long employeeId, Long activityId, String customerName, 
            String customerPhone, List<Map<String, Object>> itemsData, String remark) {
        Optional<Employee> optEmployee = repository.findEmployeeById(employeeId);
        if (!optEmployee.isPresent()) {
            throw new IllegalArgumentException("员工不存在");
        }
        
        Order order = new Order(null, employeeId, java.time.LocalDateTime.now());
        order.setActivityId(activityId);
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setRemark(remark);
        order = repository.saveOrder(order);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        boolean hasAbnormal = false;
        StringBuilder abnormalReasons = new StringBuilder();
        
        for (Map<String, Object> itemData : itemsData) {
            Long productId = Long.valueOf(itemData.get("productId").toString());
            Integer quantity = Integer.valueOf(itemData.get("quantity").toString());
            BigDecimal unitPrice = new BigDecimal(itemData.get("unitPrice").toString());
            
            Optional<Product> optProduct = repository.findProductById(productId);
            if (!optProduct.isPresent()) {
                throw new IllegalArgumentException("商品不存在: " + productId);
            }
            
            Product product = optProduct.get();
            
            OrderItem item = new OrderItem();
            item.setId(repository.generateOrderItemId());
            item.setOrderId(order.getId());
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setUnitPrice(unitPrice);
            item.setProduct(product);
            
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(itemTotal);
            
            BigDecimal costThreshold = product.getCostPrice().multiply(new BigDecimal("0.8"));
            if (unitPrice.compareTo(costThreshold) < 0) {
                hasAbnormal = true;
                abnormalReasons.append(String.format("[%s: 单价%.2f低于成本价%.2f的80%%]", 
                    product.getName(), unitPrice, product.getCostPrice()));
            }
            
            repository.saveOrderItem(item);
        }
        
        order.setTotalAmount(totalAmount);
        order.setItems(repository.findOrderItemsByOrderId(order.getId()));
        
        if (hasAbnormal) {
            order.setIsAbnormal(true);
            order.setAbnormalReason(abnormalReasons.toString());
        }
        
        return repository.saveOrder(order);
    }
    
    public Order completeOrder(Long orderId) {
        Optional<Order> optOrder = repository.findOrderById(orderId);
        if (!optOrder.isPresent()) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        Order order = optOrder.get();
        
        if (!employeeService.isEmployeeActive(order.getEmployeeId(), order.getOrderTime().toLocalDate())) {
            throw new IllegalArgumentException("员工已离职，无法完成订单");
        }
        
        if (Boolean.TRUE.equals(order.getIsAbnormal())) {
            throw new IllegalArgumentException("异常订单需要审核后才能完成");
        }
        
        order.setStatus("COMPLETED");
        Order savedOrder = repository.saveOrder(order);
        
        commissionService.calculateCommission(savedOrder);
        
        return savedOrder;
    }
    
    public Order approveAbnormalOrder(Long orderId, String approvalNote) {
        Optional<Order> optOrder = repository.findOrderById(orderId);
        if (!optOrder.isPresent()) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        Order order = optOrder.get();
        if (!Boolean.TRUE.equals(order.getIsAbnormal())) {
            throw new IllegalArgumentException("订单不是异常订单");
        }
        
        order.setIsAbnormal(false);
        order.setAbnormalReason("已审核通过: " + (approvalNote != null ? approvalNote : ""));
        return repository.saveOrder(order);
    }
    
    public ReturnOrder createReturnOrder(Long originalOrderId, BigDecimal returnAmount) {
        Optional<Order> optOriginalOrder = repository.findOrderById(originalOrderId);
        if (!optOriginalOrder.isPresent()) {
            throw new IllegalArgumentException("原订单不存在");
        }
        
        Order originalOrder = optOriginalOrder.get();
        if (!"COMPLETED".equals(originalOrder.getStatus())) {
            throw new IllegalArgumentException("原订单未完成，无法退货");
        }
        
        ReturnOrder returnOrder = new ReturnOrder(null, originalOrderId, java.time.LocalDateTime.now(), returnAmount);
        returnOrder = repository.saveReturnOrder(returnOrder);
        
        List<Commission> commissions = repository.findCommissionsByEmployeeId(originalOrder.getEmployeeId())
            .stream()
            .filter(c -> c.getOrderId().equals(originalOrderId))
            .filter(c -> "SETTLED".equals(c.getStatus()))
            .collect(Collectors.toList());
        
        for (Commission commission : commissions) {
            commission.setStatus("REVERSED");
            repository.saveCommission(commission);
        }
        
        return returnOrder;
    }
    
    public Optional<Order> getOrderById(Long id) {
        return repository.findOrderById(id);
    }
    
    public List<Order> getAllOrders() {
        return repository.findAllOrders();
    }
    
    public List<Order> getOrdersByEmployeeId(Long employeeId) {
        return repository.findOrdersByEmployeeId(employeeId);
    }
    
    public List<Order> getOrdersByStatus(String status) {
        return repository.findOrdersByStatus(status);
    }
    
    public List<Order> getAbnormalOrders() {
        return repository.findAbnormalOrders();
    }
    
    public List<OrderItem> getOrderItems(Long orderId) {
        return repository.findOrderItemsByOrderId(orderId);
    }
    
    public BigDecimal getEmployeeDailySales(Long employeeId, LocalDate date) {
        return repository.findOrdersByEmployeeId(employeeId).stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .filter(o -> o.getOrderTime().toLocalDate().equals(date))
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public List<Order> getEmployeeOrdersInPeriod(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return repository.findOrdersByEmployeeId(employeeId).stream()
            .filter(o -> !o.getOrderTime().toLocalDate().isBefore(startDate))
            .filter(o -> !o.getOrderTime().toLocalDate().isAfter(endDate))
            .collect(Collectors.toList());
    }
}
