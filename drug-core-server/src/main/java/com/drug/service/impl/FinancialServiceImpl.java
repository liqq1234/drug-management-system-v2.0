package com.drug.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drug.dto.FinancialReportVO;
import com.drug.entity.SalesOrder;
import com.drug.mapper.SalesOrderMapper;
import com.drug.service.FinancialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FinancialServiceImpl implements FinancialService {

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Override
    public List<FinancialReportVO> getDailyProfitReport(LocalDate startDate, LocalDate endDate) {
        // 查询指定范围内的已支付订单
        List<SalesOrder> orders = salesOrderMapper.selectList(new QueryWrapper<SalesOrder>()
                .eq("status", "PAID")
                .between("create_time", startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay()));

        // 按天分组统计
        Map<LocalDate, List<SalesOrder>> groupedByDate = orders.stream()
                .collect(Collectors.groupingBy(order -> order.getCreateTime().toLocalDate()));

        List<FinancialReportVO> report = new ArrayList<>();
        groupedByDate.forEach((date, dailyOrders) -> {
            FinancialReportVO vo = new FinancialReportVO();
            vo.setDate(date.toString());
            
            BigDecimal revenue = dailyOrders.stream()
                    .map(SalesOrder::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal profit = dailyOrders.stream()
                    .map(SalesOrder::getProfitAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            vo.setTotalSales(revenue);
            vo.setTotalProfit(profit);
            vo.setTotalCost(revenue.subtract(profit));
            
            if (revenue.compareTo(BigDecimal.ZERO) > 0) {
                vo.setProfitMargin(profit.divide(revenue, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100")));
            } else {
                vo.setProfitMargin(BigDecimal.ZERO);
            }
            report.add(vo);
        });

        return report.stream()
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .collect(Collectors.toList());
    }

    @Override
    public FinancialReportVO getSummaryStats() {
        List<SalesOrder> paidOrders = salesOrderMapper.selectList(new QueryWrapper<SalesOrder>().eq("status", "PAID"));
        
        BigDecimal totalRevenue = paidOrders.stream()
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalProfit = paidOrders.stream()
                .map(SalesOrder::getProfitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        FinancialReportVO summary = new FinancialReportVO();
        summary.setTotalSales(totalRevenue);
        summary.setTotalProfit(totalProfit);
        summary.setTotalCost(totalRevenue.subtract(totalProfit));
        
        if (totalRevenue.compareTo(BigDecimal.ZERO) > 0) {
            summary.setProfitMargin(totalProfit.divide(totalRevenue, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
        }
        
        return summary;
    }
}
