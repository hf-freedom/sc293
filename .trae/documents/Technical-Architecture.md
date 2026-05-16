# 门店员工提成系统 - 技术架构文档

## 1. 架构设计

### 1.1 整体架构

```mermaid
graph TB
    subgraph Frontend
        A[Vue 3 + Vite]
        B[Vue Router]
        C[Pinia 状态管理]
        D[Axios HTTP客户端]
    end

    subgraph Backend
        E[SpringBoot 2.7.x]
        F[Java 8]
        G[内存数据存储]
        H[定时任务调度器]
    end

    A -->|HTTP REST| E
    B --> A
    C --> A
    D --> A
    F --> E
    G --> E
    H --> E

    style A fill:#e1f5fe
    style E fill:#fff3e0
    style G fill:#e8f5e9
```

### 1.2 技术栈

| 层级 | 技术选型 | 说明 |
|------|---------|------|
| 前端框架 | Vue 3 + Composition API | 现代响应式框架 |
| 构建工具 | Vite 5 | 快速开发体验 |
| 路由管理 | Vue Router 4 | SPA路由控制 |
| 状态管理 | Pinia | 轻量级状态管理 |
| HTTP客户端 | Axios | API调用封装 |
| UI框架 | Element Plus | Vue3组件库 |
| 后端框架 | SpringBoot 2.7.x | 成熟稳定 |
| Java版本 | Java 8 | Lambda表达式支持 |
| 数据存储 | ConcurrentHashMap | 内存数据存储 |
| 任务调度 | Spring @Scheduled | 定时任务 |

---

## 2. 后端设计

### 2.1 项目结构

```
backend/
├── src/main/java/com/store/commission/
│   ├── CommissionApplication.java
│   ├── config/
│   │   └── WebConfig.java
│   ├── controller/
│   │   ├── OrderController.java
│   │   ├── EmployeeController.java
│   │   ├── ProductController.java
│   │   ├── CommissionController.java
│   │   ├── ActivityController.java
│   │   └── ReportController.java
│   ├── service/
│   │   ├── OrderService.java
│   │   ├── CommissionService.java
│   │   ├── EmployeeService.java
│   │   ├── ProductService.java
│   │   ├── ActivityService.java
│   │   ├── SettlementService.java
│   │   └── ReportService.java
│   ├── model/
│   │   ├── Employee.java
│   │   ├── Product.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── ReturnOrder.java
│   │   ├── Commission.java
│   │   ├── Activity.java
│   │   └── CommissionRule.java
│   ├── repository/
│   │   └── InMemoryRepository.java
│   ├── scheduler/
│   │   └── CommissionScheduler.java
│   ├── dto/
│   │   └── ApiResponse.java
│   └── exception/
│       └── BusinessException.java
└── src/main/resources/
    └── application.yml
```

### 2.2 API接口设计

#### 订单管理
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/orders | GET | 查询订单列表 |
| /api/orders | POST | 创建销售订单 |
| /api/orders/{id} | GET | 获取订单详情 |
| /api/orders/{id}/complete | PUT | 完成订单 |
| /api/orders/{id}/cancel | PUT | 取消订单 |

#### 退货管理
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/returns | GET | 查询退货列表 |
| /api/returns | POST | 创建退货订单 |
| /api/returns/{id}/approve | PUT | 审核退货 |

#### 员工管理
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/employees | GET | 查询员工列表 |
| /api/employees | POST | 创建员工 |
| /api/employees/{id} | GET | 获取员工详情 |
| /api/employees/{id} | PUT | 更新员工信息 |
| /api/employees/{id}/resign | PUT | 办理离职 |

#### 商品管理
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/products | GET | 查询商品列表 |
| /api/products | POST | 创建商品 |
| /api/products/{id} | PUT | 更新商品信息 |
| /api/products/{id}/commission-rule | PUT | 设置商品提成比例 |

#### 提成管理
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/commissions | GET | 查询提成明细 |
| /api/commissions/pending | GET | 查询待确认提成 |
| /api/commissions/settle | POST | 执行结算 |

#### 报表
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/reports/daily | GET | 日业绩报表 |
| /api/reports/monthly | GET | 月度提成报表 |
| /api/reports/abnormal | GET | 异常订单报表 |

---

## 3. 数据模型

### 3.1 实体关系图

```mermaid
erDiagram
    Employee ||--o{ Order : "创建"
    Employee {
        String id PK
        String name
        String phone
        String position
        LocalDate joinDate
        LocalDate resignDate
        String status
    }
    
    Product ||--o{ OrderItem : "包含"
    Product {
        String id PK
        String name
        String category
        BigDecimal costPrice
        BigDecimal sellPrice
        BigDecimal commissionRate
    }
    
    Order ||--o{ OrderItem : "包含"
    Order ||--o{ ReturnOrder : "关联"
    Order {
        String id PK
        String employeeId FK
        LocalDateTime orderTime
        BigDecimal totalAmount
        String status
        Boolean isAbnormal
        String abnormalReason
    }
    
    OrderItem {
        String id PK
        String orderId FK
        String productId FK
        Integer quantity
        BigDecimal unitPrice
        BigDecimal commission
    }
    
    ReturnOrder {
        String id PK
        String originalOrderId FK
        LocalDateTime returnTime
        BigDecimal returnAmount
        String status
        BigDecimal commissionReversed
    }
    
    Commission {
        String id PK
        String employeeId FK
        String orderId FK
        BigDecimal baseAmount
        BigDecimal activityBonus
        BigDecimal tierBonus
        BigDecimal totalCommission
        String status
        LocalDateTime createTime
        LocalDateTime settleTime
    }
    
    Activity ||--o{ Order : "适用"
    Activity {
        String id PK
        String name
        LocalDate startDate
        LocalDate endDate
        BigDecimal bonusMultiplier
        String status
    }
    
    CommissionRule {
        String id PK
        BigDecimal teamTarget
        BigDecimal achievementRate
        BigDecimal tierBonusRate
        Integer tierLevel
    }
```

---

## 4. 前端设计

### 4.1 项目结构

```
frontend/
├── src/
│   ├── main.js
│   ├── App.vue
│   ├── router/
│   │   └── index.js
│   ├── stores/
│   │   ├── auth.js
│   │   ├── order.js
│   │   ├── employee.js
│   │   └── commission.js
│   ├── api/
│   │   └── index.js
│   ├── views/
│   │   ├── Login.vue
│   │   ├── Dashboard.vue
│   │   ├── orders/
│   │   │   ├── OrderList.vue
│   │   │   └── OrderCreate.vue
│   │   ├── returns/
│   │   │   └── ReturnList.vue
│   │   ├── employees/
│   │   │   ├── EmployeeList.vue
│   │   │   └── EmployeeDetail.vue
│   │   ├── products/
│   │   │   └── ProductList.vue
│   │   ├── commissions/
│   │   │   ├── CommissionDetail.vue
│   │   │   └── CommissionSettle.vue
│   │   └── reports/
│   │       ├── DailyReport.vue
│   │       ├── MonthlyReport.vue
│   │       └── AbnormalReport.vue
│   ├── components/
│   │   ├── Layout.vue
│   │   ├── Sidebar.vue
│   │   └── Header.vue
│   └── assets/
│       └── styles/
│           └── main.css
├── index.html
├── package.json
└── vite.config.js
```

### 4.2 路由配置

| 路径 | 组件 | 说明 |
|------|------|------|
| / | Dashboard | 首页仪表盘 |
| /login | Login | 登录页 |
| /orders | OrderList | 订单列表 |
| /orders/create | OrderCreate | 创建订单 |
| /returns | ReturnList | 退货管理 |
| /employees | EmployeeList | 员工列表 |
| /employees/:id | EmployeeDetail | 员工详情 |
| /products | ProductList | 商品管理 |
| /commissions | CommissionDetail | 提成明细 |
| /commissions/settle | CommissionSettle | 提成结算 |
| /reports/daily | DailyReport | 日报表 |
| /reports/monthly | MonthlyReport | 月报表 |
| /reports/abnormal | AbnormalReport | 异常订单 |

---

## 5. 定时任务

### 5.1 任务列表

| 任务名称 | 执行时间 | 说明 |
|---------|---------|------|
| 日业绩汇总 | 每日 00:05 | 生成前一天的业绩数据 |
| 异常订单检测 | 每小时 | 检测新增异常订单 |
| 月底提成结算 | 每月最后一天 23:59 | 自动结算当月提成 |
| 月度数据归档 | 每月 1号 00:30 | 生成上月汇总报表 |

---

## 6. 端口配置

| 服务 | 端口 | 说明 |
|------|------|------|
| 后端服务 | 8006 | SpringBoot 应用端口 |
| 前端服务 | 3006 | Vite 开发服务器端口 |
| API基础路径 | /api | REST API 前缀 |

---

## 7. 内存数据结构

### 7.1 数据存储设计

使用 `ConcurrentHashMap` 存储各类业务数据：

```java
@Component
public class InMemoryRepository {
    
    // 员工数据
    private Map<String, Employee> employees = new ConcurrentHashMap<>();
    
    // 商品数据
    private Map<String, Product> products = new ConcurrentHashMap<>();
    
    // 销售订单
    private Map<String, Order> orders = new ConcurrentHashMap<>();
    
    // 退货订单
    private Map<String, ReturnOrder> returnOrders = new ConcurrentHashMap<>();
    
    // 提成记录
    private Map<String, Commission> commissions = new ConcurrentHashMap<>();
    
    // 活动数据
    private Map<String, Activity> activities = new ConcurrentHashMap<>();
    
    // 提成规则
    private List<CommissionRule> commissionRules = new CopyOnWriteArrayList<>();
}
```

### 7.2 初始数据

系统启动时初始化以下示例数据：
- 3名员工（含在职和离职状态）
- 10种商品（不同提成比例）
- 2个促销活动
- 3个阶梯提成规则
- 若干历史订单数据
