package com.store.commission.scheduler;

import com.store.commission.model.Order;
import com.store.commission.service.OrderService;
import com.store.commission.service.ReportService;
import com.store.commission.service.SettlementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class CommissionScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(CommissionScheduler.class);
    
    private final ReportService reportService;
    private final OrderService orderService;
    private final SettlementService settlementService;
    
    public CommissionScheduler(ReportService reportService, OrderService orderService, 
                               SettlementService settlementService) {
        this.reportService = reportService;
        this.orderService = orderService;
        this.settlementService = settlementService;
    }
    
    @Scheduled(cron = "0 5 0 * * ?")
    public void dailyPerformanceSummary() {
        logger.info("开始执行每日业绩汇总任务...");
        LocalDate yesterday = LocalDate.now().minusDays(1);
        try {
            ReportService.DailyReport report = reportService.generateDailyReport(yesterday);
            logger.info("每日汇总完成: 日期={}, 总订单={}, 完成订单={}, 异常订单={}, 总销售额={}, 总提成={}",
                report.getReportDate(),
                report.getTotalOrders(),
                report.getCompletedOrders(),
                report.getAbnormalOrders(),
                report.getTotalSales(),
                report.getTotalCommission());
        } catch (Exception e) {
            logger.error("每日业绩汇总任务执行失败", e);
        }
    }
    
    @Scheduled(cron = "0 0 * * * ?")
    public void abnormalOrderDetection() {
        logger.info("开始执行异常订单检测任务...");
        try {
            List<Order> abnormalOrders = orderService.getAbnormalOrders();
            if (!abnormalOrders.isEmpty()) {
                logger.warn("检测到 {} 个异常订单需要处理", abnormalOrders.size());
                for (Order order : abnormalOrders) {
                    logger.warn("异常订单ID: {}, 员工ID: {}, 原因: {}", 
                        order.getId(), order.getEmployeeId(), order.getAbnormalReason());
                }
            } else {
                logger.info("未检测到异常订单");
            }
        } catch (Exception e) {
            logger.error("异常订单检测任务执行失败", e);
        }
    }
    
    @Scheduled(cron = "0 59 23 L * ?")
    public void monthlyCommissionSettlement() {
        logger.info("开始执行月底提成结算任务...");
        LocalDate today = LocalDate.now();
        try {
            SettlementService.SettlementResult result = settlementService.monthlySettlement(today);
            logger.info("月底结算完成: 结算日期={}, 结算周期={}至{}, 结算笔数={}, 结算金额={}",
                result.getSettlementDate(),
                result.getMonthStart(),
                result.getMonthEnd(),
                result.getSettledCount(),
                result.getSettledAmount());
        } catch (Exception e) {
            logger.error("月底提成结算任务执行失败", e);
        }
    }
}
