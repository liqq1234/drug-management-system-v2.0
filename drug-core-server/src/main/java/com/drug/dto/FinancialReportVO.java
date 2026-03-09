package com.drug.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FinancialReportVO {
    private String date;             // 日期（yyyy-MM-dd）
    private BigDecimal totalSales;   // 总销售额
    private BigDecimal totalCost;    // 总成本
    private BigDecimal totalProfit;  // 总利润
    private BigDecimal profitMargin; // 利润率
}
