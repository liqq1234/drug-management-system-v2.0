package com.drug.service;

import com.drug.dto.FinancialReportVO;
import java.time.LocalDate;
import java.util.List;

public interface FinancialService {
    
    /**
     * 获取指定日期范围内的销售利润报告
     */
    List<FinancialReportVO> getDailyProfitReport(LocalDate startDate, LocalDate endDate);

    /**
     * 获取总体的财务指标简报
     */
    FinancialReportVO getSummaryStats();
}
