package com.drug.controller;

import com.drug.dto.FinancialReportVO;
import com.drug.service.FinancialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "财务分析")
@RestController
@RequestMapping("/api/financial")
public class FinancialController {

    @Autowired
    private FinancialService financialService;

    @Operation(summary = "获取每日利润报表")
    @GetMapping("/daily-report")
    public List<FinancialReportVO> getDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return financialService.getDailyProfitReport(startDate, endDate);
    }

    @Operation(summary = "获取财务概览统计")
    @GetMapping("/summary")
    public FinancialReportVO getSummary() {
        return financialService.getSummaryStats();
    }
}
