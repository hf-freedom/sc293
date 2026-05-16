package com.store.commission.repository;

import com.store.commission.model.*;
import org.springframework.stereotype.Repository;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class InMemoryRepository {
    
    private final Map<Long, Employee> employees = new ConcurrentHashMap<>();
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    private final Map<Long, OrderItem> orderItems = new ConcurrentHashMap<>();
    private final Map<Long, ReturnOrder> returnOrders = new ConcurrentHashMap<>();
    private final Map<Long, Commission> commissions = new ConcurrentHashMap<>();
    private final Map<Long, Activity> activities = new ConcurrentHashMap<>();
    private final Map<Long, CommissionRule> commissionRules = new ConcurrentHashMap<>();
    
    private final AtomicLong employeeIdGenerator = new AtomicLong(1);
    private final AtomicLong productIdGenerator = new AtomicLong(1);
    private final AtomicLong orderIdGenerator = new AtomicLong(1);
    private final AtomicLong orderItemIdGenerator = new AtomicLong(1);
    private final AtomicLong returnOrderIdGenerator = new AtomicLong(1);
    private final AtomicLong commissionIdGenerator = new AtomicLong(1);
    private final AtomicLong activityIdGenerator = new AtomicLong(1);
    private final AtomicLong commissionRuleIdGenerator = new AtomicLong(1);
    
    @PostConstruct
    public void initSampleData() {
        initializeEmployees();
        initializeProducts();
        initializeActivities();
        initializeCommissionRules();
        initializeSampleOrders();
        initializeSampleCommissions();
        initializeSampleReturns();
    }
    
    private void initializeEmployees() {
        employees.put(1L, new Employee(1L, "张三", "13800138001", "销售顾问", LocalDate.of(2023, 1, 15)));
        employees.put(2L, new Employee(2L, "李四", "13800138002", "高级销售", LocalDate.of(2022, 6, 20)));
        employees.put(3L, new Employee(3L, "王五", "13800138003", "销售经理", LocalDate.of(2021, 3, 10)));
        employeeIdGenerator.set(4L);
    }
    
    private void initializeProducts() {
        products.put(1L, new Product(1L, "iPhone 15", "手机", new BigDecimal("5000"), new BigDecimal("6999"), new BigDecimal("0.05")));
        products.put(2L, new Product(2L, "MacBook Pro", "电脑", new BigDecimal("8000"), new BigDecimal("12999"), new BigDecimal("0.06")));
        products.put(3L, new Product(3L, "AirPods Pro", "配件", new BigDecimal("800"), new BigDecimal("1499"), new BigDecimal("0.08")));
        products.put(4L, new Product(4L, "iPad Air", "平板", new BigDecimal("2500"), new BigDecimal("4399"), new BigDecimal("0.05")));
        products.put(5L, new Product(5L, "Apple Watch", "手表", new BigDecimal("1500"), new BigDecimal("2999"), new BigDecimal("0.07")));
        products.put(6L, new Product(6L, "小米手机", "手机", new BigDecimal("1500"), new BigDecimal("2499"), new BigDecimal("0.04")));
        products.put(7L, new Product(7L, "华为平板", "平板", new BigDecimal("1800"), new BigDecimal("2999"), new BigDecimal("0.05")));
        products.put(8L, new Product(8L, "三星显示器", "电脑", new BigDecimal("1200"), new BigDecimal("1999"), new BigDecimal("0.04")));
        products.put(9L, new Product(9L, "罗技鼠标", "配件", new BigDecimal("100"), new BigDecimal("299"), new BigDecimal("0.10")));
        products.put(10L, new Product(10L, "机械键盘", "配件", new BigDecimal("300"), new BigDecimal("699"), new BigDecimal("0.08")));
        productIdGenerator.set(11L);
    }
    
    private void initializeActivities() {
        activities.put(1L, new Activity(1L, "国庆促销活动", 
            LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 7), new BigDecimal("1.5")));
        activities.put(2L, new Activity(2L, "新年特惠", 
            LocalDate.of(2026, 12, 25), LocalDate.of(2027, 1, 3), new BigDecimal("1.2")));
        activityIdGenerator.set(3L);
    }
    
    private void initializeCommissionRules() {
        commissionRules.put(1L, new CommissionRule(1L, new BigDecimal("100000"), new BigDecimal("0.8"), new BigDecimal("0.02"), 1));
        commissionRules.put(2L, new CommissionRule(2L, new BigDecimal("200000"), new BigDecimal("1.0"), new BigDecimal("0.05"), 2));
        commissionRules.put(3L, new CommissionRule(3L, new BigDecimal("500000"), new BigDecimal("1.5"), new BigDecimal("0.10"), 3));
        commissionRuleIdGenerator.set(4L);
    }
    
    private void initializeSampleOrders() {
        Order order1 = new Order(1L, 1L, LocalDateTime.now().minusDays(5));
        order1.setTotalAmount(new BigDecimal("8498"));
        order1.setStatus("COMPLETED");
        order1.setIsAbnormal(false);
        order1.setCustomerName("陈小明");
        order1.setCustomerPhone("13900139001");
        orders.put(1L, order1);
        
        OrderItem item1 = new OrderItem(1L, 1L, 4L, 1, new BigDecimal("4399"));
        item1.setProduct(products.get(4L));
        orderItems.put(1L, item1);
        
        OrderItem item2 = new OrderItem(2L, 1L, 5L, 1, new BigDecimal("2999"));
        item2.setProduct(products.get(5L));
        orderItems.put(2L, item2);
        
        Order order2 = new Order(2L, 2L, LocalDateTime.now().minusDays(3));
        order2.setTotalAmount(new BigDecimal("6999"));
        order2.setStatus("COMPLETED");
        order2.setIsAbnormal(false);
        order2.setCustomerName("王小红");
        order2.setCustomerPhone("13900139002");
        orders.put(2L, order2);
        
        OrderItem item3 = new OrderItem(3L, 2L, 1L, 1, new BigDecimal("6999"));
        item3.setProduct(products.get(1L));
        orderItems.put(3L, item3);
        
        Order order3 = new Order(3L, 1L, LocalDateTime.now().minusDays(1));
        order3.setTotalAmount(new BigDecimal("1798"));
        order3.setStatus("COMPLETED");
        order3.setIsAbnormal(false);
        order3.setCustomerName("李大明");
        order3.setCustomerPhone("13900139003");
        orders.put(3L, order3);
        
        OrderItem item4 = new OrderItem(4L, 3L, 3L, 1, new BigDecimal("1499"));
        item4.setProduct(products.get(3L));
        orderItems.put(4L, item4);
        
        orderIdGenerator.set(4L);
        orderItemIdGenerator.set(5L);
    }
    
    private void initializeSampleCommissions() {
        Commission commission1 = new Commission();
        commission1.setId(1L);
        commission1.setEmployeeId(1L);
        commission1.setOrderId(1L);
        commission1.setBaseAmount(new BigDecimal("424.90"));
        commission1.setActivityBonus(BigDecimal.ZERO);
        commission1.setTierBonus(new BigDecimal("8.50"));
        commission1.setTotalCommission(new BigDecimal("433.40"));
        commission1.setStatus("PENDING");
        commission1.setCreateTime(LocalDateTime.now().minusDays(5));
        commissions.put(1L, commission1);
        
        Commission commission2 = new Commission();
        commission2.setId(2L);
        commission2.setEmployeeId(2L);
        commission2.setOrderId(2L);
        commission2.setBaseAmount(new BigDecimal("349.95"));
        commission2.setActivityBonus(BigDecimal.ZERO);
        commission2.setTierBonus(new BigDecimal("7.00"));
        commission2.setTotalCommission(new BigDecimal("356.95"));
        commission2.setStatus("PENDING");
        commission2.setCreateTime(LocalDateTime.now().minusDays(3));
        commissions.put(2L, commission2);
        
        Commission commission3 = new Commission();
        commission3.setId(3L);
        commission3.setEmployeeId(1L);
        commission3.setOrderId(3L);
        commission3.setBaseAmount(new BigDecimal("119.84"));
        commission3.setActivityBonus(BigDecimal.ZERO);
        commission3.setTierBonus(new BigDecimal("2.40"));
        commission3.setTotalCommission(new BigDecimal("122.24"));
        commission3.setStatus("SETTLED");
        commission3.setCreateTime(LocalDateTime.now().minusDays(1));
        commission3.setSettleTime(LocalDateTime.now());
        commissions.put(3L, commission3);
        
        commissionIdGenerator.set(4L);
    }
    
    private void initializeSampleReturns() {
        ReturnOrder return1 = new ReturnOrder();
        return1.setId(1L);
        return1.setReturnNo("RET000001");
        return1.setOriginalOrderId(3L);
        return1.setReturnTime(LocalDateTime.now().minusHours(5));
        return1.setReturnAmount(new BigDecimal("1499"));
        return1.setStatus("PENDING");
        return1.setCommissionReversed(false);
        return1.setReason("商品质量问题");
        returnOrders.put(1L, return1);
        
        ReturnOrder return2 = new ReturnOrder();
        return2.setId(2L);
        return2.setReturnNo("RET000002");
        return2.setOriginalOrderId(2L);
        return2.setReturnTime(LocalDateTime.now().minusDays(2));
        return2.setReturnAmount(new BigDecimal("6999"));
        return2.setStatus("APPROVED");
        return2.setCommissionReversed(true);
        return2.setReason("客户改变主意");
        returnOrders.put(2L, return2);
        
        returnOrderIdGenerator.set(3L);
    }
    
    public Long generateEmployeeId() {
        return employeeIdGenerator.getAndIncrement();
    }
    
    public Long generateProductId() {
        return productIdGenerator.getAndIncrement();
    }
    
    public Long generateOrderId() {
        return orderIdGenerator.getAndIncrement();
    }
    
    public Long generateOrderItemId() {
        return orderItemIdGenerator.getAndIncrement();
    }
    
    public Long generateReturnOrderId() {
        return returnOrderIdGenerator.getAndIncrement();
    }
    
    public Long generateCommissionId() {
        return commissionIdGenerator.getAndIncrement();
    }
    
    public Long generateActivityId() {
        return activityIdGenerator.getAndIncrement();
    }
    
    public Long generateCommissionRuleId() {
        return commissionRuleIdGenerator.getAndIncrement();
    }
    
    public Employee saveEmployee(Employee employee) {
        if (employee.getId() == null) {
            employee.setId(generateEmployeeId());
        }
        employees.put(employee.getId(), employee);
        return employee;
    }
    
    public Optional<Employee> findEmployeeById(Long id) {
        return Optional.ofNullable(employees.get(id));
    }
    
    public Employee findEmployeeByName(String name) {
        return employees.values().stream()
            .filter(e -> e.getName().equals(name))
            .findFirst()
            .orElse(null);
    }
    
    public List<Employee> findAllEmployees() {
        return new ArrayList<>(employees.values());
    }
    
    public List<Employee> findActiveEmployees() {
        return employees.values().stream()
            .filter(e -> "ACTIVE".equals(e.getStatus()))
            .collect(Collectors.toList());
    }
    
    public void deleteEmployee(Long id) {
        employees.remove(id);
    }
    
    public Product saveProduct(Product product) {
        if (product.getId() == null) {
            product.setId(generateProductId());
        }
        products.put(product.getId(), product);
        return product;
    }
    
    public Optional<Product> findProductById(Long id) {
        return Optional.ofNullable(products.get(id));
    }
    
    public List<Product> findAllProducts() {
        return new ArrayList<>(products.values());
    }
    
    public void deleteProduct(Long id) {
        products.remove(id);
    }
    
    public Order saveOrder(Order order) {
        if (order.getId() == null) {
            order.setId(generateOrderId());
        }
        orders.put(order.getId(), order);
        return order;
    }
    
    public Optional<Order> findOrderById(Long id) {
        return Optional.ofNullable(orders.get(id));
    }
    
    public List<Order> findAllOrders() {
        return new ArrayList<>(orders.values());
    }
    
    public List<Order> findOrdersByEmployeeId(Long employeeId) {
        return orders.values().stream()
            .filter(o -> o.getEmployeeId().equals(employeeId))
            .collect(Collectors.toList());
    }
    
    public List<Order> findOrdersByStatus(String status) {
        return orders.values().stream()
            .filter(o -> status.equals(o.getStatus()))
            .collect(Collectors.toList());
    }
    
    public List<Order> findAbnormalOrders() {
        return orders.values().stream()
            .filter(o -> Boolean.TRUE.equals(o.getIsAbnormal()))
            .collect(Collectors.toList());
    }
    
    public OrderItem saveOrderItem(OrderItem item) {
        if (item.getId() == null) {
            item.setId(generateOrderItemId());
        }
        orderItems.put(item.getId(), item);
        return item;
    }
    
    public List<OrderItem> findOrderItemsByOrderId(Long orderId) {
        return orderItems.values().stream()
            .filter(i -> i.getOrderId().equals(orderId))
            .collect(Collectors.toList());
    }
    
    public ReturnOrder saveReturnOrder(ReturnOrder returnOrder) {
        if (returnOrder.getId() == null) {
            returnOrder.setId(generateReturnOrderId());
        }
        returnOrders.put(returnOrder.getId(), returnOrder);
        return returnOrder;
    }
    
    public Optional<ReturnOrder> findReturnOrderById(Long id) {
        return Optional.ofNullable(returnOrders.get(id));
    }
    
    public List<ReturnOrder> findAllReturnOrders() {
        return new ArrayList<>(returnOrders.values());
    }
    
    public Commission saveCommission(Commission commission) {
        if (commission.getId() == null) {
            commission.setId(generateCommissionId());
        }
        commissions.put(commission.getId(), commission);
        return commission;
    }
    
    public Optional<Commission> findCommissionById(Long id) {
        return Optional.ofNullable(commissions.get(id));
    }
    
    public List<Commission> findAllCommissions() {
        return new ArrayList<>(commissions.values());
    }
    
    public List<Commission> findCommissionsByEmployeeId(Long employeeId) {
        return commissions.values().stream()
            .filter(c -> c.getEmployeeId().equals(employeeId))
            .collect(Collectors.toList());
    }
    
    public List<Commission> findCommissionsByStatus(String status) {
        return commissions.values().stream()
            .filter(c -> status.equals(c.getStatus()))
            .collect(Collectors.toList());
    }
    
    public Activity saveActivity(Activity activity) {
        if (activity.getId() == null) {
            activity.setId(generateActivityId());
        }
        activities.put(activity.getId(), activity);
        return activity;
    }
    
    public Optional<Activity> findActivityById(Long id) {
        return Optional.ofNullable(activities.get(id));
    }
    
    public List<Activity> findAllActivities() {
        return new ArrayList<>(activities.values());
    }
    
    public List<Activity> findActiveActivities(LocalDate date) {
        return activities.values().stream()
            .filter(a -> a.isActive(date))
            .collect(Collectors.toList());
    }
    
    public CommissionRule saveCommissionRule(CommissionRule rule) {
        if (rule.getId() == null) {
            rule.setId(generateCommissionRuleId());
        }
        commissionRules.put(rule.getId(), rule);
        return rule;
    }
    
    public Optional<CommissionRule> findCommissionRuleById(Long id) {
        return Optional.ofNullable(commissionRules.get(id));
    }
    
    public List<CommissionRule> findAllCommissionRules() {
        return new ArrayList<>(commissionRules.values());
    }
    
    public List<CommissionRule> findCommissionRulesSorted() {
        return commissionRules.values().stream()
            .sorted(Comparator.comparing(CommissionRule::getTierLevel))
            .collect(Collectors.toList());
    }
    
    public BigDecimal calculateTeamTotalAmount(LocalDate startDate, LocalDate endDate) {
        return orders.values().stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .filter(o -> !o.getOrderTime().toLocalDate().isBefore(startDate))
            .filter(o -> !o.getOrderTime().toLocalDate().isAfter(endDate))
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
