package com.store.commission.service;

import com.store.commission.model.*;
import com.store.commission.repository.InMemoryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    
    private final InMemoryRepository repository;
    private final CommissionService commissionService;
    
    public ReportService(InMemoryRepository repository, CommissionService commissionService) {
        this.repository = repository;
        this.commissionService = commissionService;
    }
    
    public DailyReport generateDailyReport(LocalDate date) {
        DailyReport report = new DailyReport();
        report.setReportDate(date);
        
        List<Order> todayOrders = repository.findAllOrders().stream()
            .filter(o -> o.getOrderTime().toLocalDate().equals(date))
            .collect(Collectors.toList());
        
        report.setTotalOrders(todayOrders.size());
        report.setCompletedOrders((int) todayOrders.stream().filter(o -> "COMPLETED".equals(o.getStatus())).count());
        report.setAbnormalOrders((int) todayOrders.stream().filter(o -> Boolean.TRUE.equals(o.getIsAbnormal())).count());
        
        BigDecimal totalSales = todayOrders.stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalSales(totalSales);
        
        Map<Long, BigDecimal> employeeSales = new HashMap<>();
        for (Order order : todayOrders) {
            if ("COMPLETED".equals(order.getStatus())) {
                employeeSales.merge(order.getEmployeeId(), order.getTotalAmount(), BigDecimal::add);
            }
        }
        report.setEmployeeSales(employeeSales);
        
        List<Commission> todayCommissions = repository.findAllCommissions().stream()
            .filter(c -> c.getCreateTime().toLocalDate().equals(date))
            .collect(Collectors.toList());
        
        BigDecimal totalCommission = todayCommissions.stream()
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalCommission(totalCommission);
        
        return report;
    }
    
    public MonthlyReport generateMonthlyReport(int year, int month) {
        MonthlyReport report = new MonthlyReport();
        report.setYear(year);
        report.setMonth(month);
        
        LocalDate monthStart = LocalDate.of(year, month, 1);
        LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
        
        List<Order> monthOrders = repository.findAllOrders().stream()
            .filter(o -> {
                LocalDate orderDate = o.getOrderTime().toLocalDate();
                return !orderDate.isBefore(monthStart) && !orderDate.isAfter(monthEnd);
            })
            .collect(Collectors.toList());
        
        report.setTotalOrders(monthOrders.size());
        report.setCompletedOrders((int) monthOrders.stream().filter(o -> "COMPLETED".equals(o.getStatus())).count());
        report.setAbnormalOrders((int) monthOrders.stream().filter(o -> Boolean.TRUE.equals(o.getIsAbnormal())).count());
        
        BigDecimal totalSales = monthOrders.stream()
            .filter(o -> "COMPLETED".equals(o.getStatus()))
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        report.setTotalSales(totalSales);
        
        List<Commission> monthCommissions = repository.findAllCommissions().stream()
            .filter(c -> {
                LocalDate createDate = c.getCreateTime().toLocalDate();
                return !createDate.isBefore(monthStart) && !createDate.isAfter(monthEnd);
            })
            .collect(Collectors.toList());
        
        report.setTotalCommission(monthCommissions.stream()
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        report.setPendingCommission(monthCommissions.stream()
            .filter(c -> "PENDING".equals(c.getStatus()))
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        report.setSettledCommission(monthCommissions.stream()
            .filter(c -> "SETTLED".equals(c.getStatus()))
            .map(Commission::getTotalCommission)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        
        Map<Long, EmployeePerformance> employeePerformances = new HashMap<>();
        for (Employee employee : repository.findAllEmployees()) {
            EmployeePerformance perf = new EmployeePerformance();
            perf.setEmployeeId(employee.getId());
            perf.setEmployeeName(employee.getName());
            
            List<Order> empOrders = monthOrders.stream()
                .filter(o -> o.getEmployeeId().equals(employee.getId()))
                .collect(Collectors.toList());
            perf.setOrderCount(empOrders.size());
            
            BigDecimal empSales = empOrders.stream()
                .filter(o -> "COMPLETED".equals(o.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            perf.setTotalSales(empSales);
            
            List<Commission> empCommissions = monthCommissions.stream()
                .filter(c -> c.getEmployeeId().equals(employee.getId()))
                .collect(Collectors.toList());
            perf.setTotalCommission(empCommissions.stream()
                .map(Commission::getTotalCommission)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
            
            employeePerformances.put(employee.getId(), perf);
        }
        report.setEmployeePerformances(employeePerformances);
        
        return report;
    }
    
    public EmployeeRanking generateEmployeeRanking(LocalDate startDate, LocalDate endDate) {
        EmployeeRanking ranking = new EmployeeRanking();
        ranking.setStartDate(startDate);
        ranking.setEndDate(endDate);
        
        Map<Long, BigDecimal> salesMap = new HashMap<>();
        for (Order order : repository.findAllOrders()) {
            LocalDate orderDate = order.getOrderTime().toLocalDate();
            if (!orderDate.isBefore(startDate) && !orderDate.isAfter(endDate) && "COMPLETED".equals(order.getStatus())) {
                salesMap.merge(order.getEmployeeId(), order.getTotalAmount(), BigDecimal::add);
            }
        }
        
        List<Map.Entry<Long, BigDecimal>> sortedEntries = salesMap.entrySet().stream()
            .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
            .collect(Collectors.toList());
        
        List<EmployeeRanking.RankingItem> rankingItems = new ArrayList<>();
        int rank = 1;
        for (Map.Entry<Long, BigDecimal> entry : sortedEntries) {
            EmployeeRanking.RankingItem item = new EmployeeRanking.RankingItem();
            item.setRank(rank++);
            item.setEmployeeId(entry.getKey());
            repository.findEmployeeById(entry.getKey()).ifPresent(e -> item.setEmployeeName(e.getName()));
            item.setSalesAmount(entry.getValue());
            rankingItems.add(item);
        }
        
        ranking.setRankings(rankingItems);
        return ranking;
    }
    
    public static class DailyReport {
        private LocalDate reportDate;
        private int totalOrders;
        private int completedOrders;
        private int abnormalOrders;
        private BigDecimal totalSales = BigDecimal.ZERO;
        private Map<Long, BigDecimal> employeeSales = new HashMap<>();
        private BigDecimal totalCommission = BigDecimal.ZERO;
        
        public LocalDate getReportDate() {
            return reportDate;
        }
        
        public void setReportDate(LocalDate reportDate) {
            this.reportDate = reportDate;
        }
        
        public int getTotalOrders() {
            return totalOrders;
        }
        
        public void setTotalOrders(int totalOrders) {
            this.totalOrders = totalOrders;
        }
        
        public int getCompletedOrders() {
            return completedOrders;
        }
        
        public void setCompletedOrders(int completedOrders) {
            this.completedOrders = completedOrders;
        }
        
        public int getAbnormalOrders() {
            return abnormalOrders;
        }
        
        public void setAbnormalOrders(int abnormalOrders) {
            this.abnormalOrders = abnormalOrders;
        }
        
        public BigDecimal getTotalSales() {
            return totalSales;
        }
        
        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }
        
        public Map<Long, BigDecimal> getEmployeeSales() {
            return employeeSales;
        }
        
        public void setEmployeeSales(Map<Long, BigDecimal> employeeSales) {
            this.employeeSales = employeeSales;
        }
        
        public BigDecimal getTotalCommission() {
            return totalCommission;
        }
        
        public void setTotalCommission(BigDecimal totalCommission) {
            this.totalCommission = totalCommission;
        }
    }
    
    public static class MonthlyReport {
        private int year;
        private int month;
        private int totalOrders;
        private int completedOrders;
        private int abnormalOrders;
        private BigDecimal totalSales = BigDecimal.ZERO;
        private BigDecimal totalCommission = BigDecimal.ZERO;
        private BigDecimal pendingCommission = BigDecimal.ZERO;
        private BigDecimal settledCommission = BigDecimal.ZERO;
        private Map<Long, EmployeePerformance> employeePerformances = new HashMap<>();
        
        public int getYear() {
            return year;
        }
        
        public void setYear(int year) {
            this.year = year;
        }
        
        public int getMonth() {
            return month;
        }
        
        public void setMonth(int month) {
            this.month = month;
        }
        
        public int getTotalOrders() {
            return totalOrders;
        }
        
        public void setTotalOrders(int totalOrders) {
            this.totalOrders = totalOrders;
        }
        
        public int getCompletedOrders() {
            return completedOrders;
        }
        
        public void setCompletedOrders(int completedOrders) {
            this.completedOrders = completedOrders;
        }
        
        public int getAbnormalOrders() {
            return abnormalOrders;
        }
        
        public void setAbnormalOrders(int abnormalOrders) {
            this.abnormalOrders = abnormalOrders;
        }
        
        public BigDecimal getTotalSales() {
            return totalSales;
        }
        
        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }
        
        public BigDecimal getTotalCommission() {
            return totalCommission;
        }
        
        public void setTotalCommission(BigDecimal totalCommission) {
            this.totalCommission = totalCommission;
        }
        
        public BigDecimal getPendingCommission() {
            return pendingCommission;
        }
        
        public void setPendingCommission(BigDecimal pendingCommission) {
            this.pendingCommission = pendingCommission;
        }
        
        public BigDecimal getSettledCommission() {
            return settledCommission;
        }
        
        public void setSettledCommission(BigDecimal settledCommission) {
            this.settledCommission = settledCommission;
        }
        
        public Map<Long, EmployeePerformance> getEmployeePerformances() {
            return employeePerformances;
        }
        
        public void setEmployeePerformances(Map<Long, EmployeePerformance> employeePerformances) {
            this.employeePerformances = employeePerformances;
        }
    }
    
    public static class EmployeePerformance {
        private Long employeeId;
        private String employeeName;
        private int orderCount;
        private BigDecimal totalSales = BigDecimal.ZERO;
        private BigDecimal totalCommission = BigDecimal.ZERO;
        
        public Long getEmployeeId() {
            return employeeId;
        }
        
        public void setEmployeeId(Long employeeId) {
            this.employeeId = employeeId;
        }
        
        public String getEmployeeName() {
            return employeeName;
        }
        
        public void setEmployeeName(String employeeName) {
            this.employeeName = employeeName;
        }
        
        public int getOrderCount() {
            return orderCount;
        }
        
        public void setOrderCount(int orderCount) {
            this.orderCount = orderCount;
        }
        
        public BigDecimal getTotalSales() {
            return totalSales;
        }
        
        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }
        
        public BigDecimal getTotalCommission() {
            return totalCommission;
        }
        
        public void setTotalCommission(BigDecimal totalCommission) {
            this.totalCommission = totalCommission;
        }
    }
    
    public static class EmployeeRanking {
        private LocalDate startDate;
        private LocalDate endDate;
        private List<RankingItem> rankings = new ArrayList<>();
        
        public LocalDate getStartDate() {
            return startDate;
        }
        
        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }
        
        public LocalDate getEndDate() {
            return endDate;
        }
        
        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }
        
        public List<RankingItem> getRankings() {
            return rankings;
        }
        
        public void setRankings(List<RankingItem> rankings) {
            this.rankings = rankings;
        }
        
        public static class RankingItem {
            private int rank;
            private Long employeeId;
            private String employeeName;
            private BigDecimal salesAmount;
            
            public int getRank() {
                return rank;
            }
            
            public void setRank(int rank) {
                this.rank = rank;
            }
            
            public Long getEmployeeId() {
                return employeeId;
            }
            
            public void setEmployeeId(Long employeeId) {
                this.employeeId = employeeId;
            }
            
            public String getEmployeeName() {
                return employeeName;
            }
            
            public void setEmployeeName(String employeeName) {
                this.employeeName = employeeName;
            }
            
            public BigDecimal getSalesAmount() {
                return salesAmount;
            }
            
            public void setSalesAmount(BigDecimal salesAmount) {
                this.salesAmount = salesAmount;
            }
        }
    }
}
