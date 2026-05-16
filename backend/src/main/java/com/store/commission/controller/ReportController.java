package com.store.commission.controller;

import com.store.commission.service.ReportService;
import com.store.commission.service.SettlementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    
    private final ReportService reportService;
    private final SettlementService settlementService;
    
    public ReportController(ReportService reportService, SettlementService settlementService) {
        this.reportService = reportService;
        this.settlementService = settlementService;
    }
    
    @GetMapping("/daily")
    public ResponseEntity<ReportService.DailyReport> getDailyReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return ResponseEntity.ok(reportService.generateDailyReport(queryDate));
    }
    
    @GetMapping("/monthly")
    public ResponseEntity<ReportService.MonthlyReport> getMonthlyReport(
            @RequestParam int year,
            @RequestParam int month) {
        return ResponseEntity.ok(reportService.generateMonthlyReport(year, month));
    }
    
    @GetMapping("/ranking")
    public ResponseEntity<ReportService.EmployeeRanking> getEmployeeRanking(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportService.generateEmployeeRanking(startDate, endDate));
    }
    
    @PostMapping("/settle")
    public ResponseEntity<SettlementService.SettlementResult> executeMonthlySettlement(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate settlementDate) {
        LocalDate date = settlementDate != null ? settlementDate : LocalDate.now();
        return ResponseEntity.ok(settlementService.monthlySettlement(date));
    }
    
    @GetMapping("/settlements")
    public ResponseEntity<?> getSettlementReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(settlementService.getSettlementReport(startDate, endDate));
    }
    
    @GetMapping("/settlements/total")
    public ResponseEntity<java.math.BigDecimal> getTotalSettledAmount(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(settlementService.getTotalSettledAmount(startDate, endDate));
    }
}
