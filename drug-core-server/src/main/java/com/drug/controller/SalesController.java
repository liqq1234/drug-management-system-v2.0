package com.drug.controller;

import com.drug.dto.SalesRequest;
import com.drug.entity.SalesOrder;
import com.drug.service.SalesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "收银销售")
@RestController
@RequestMapping("/api/sales")
public class SalesController {

    @Autowired
    private SalesService salesService;

    @Operation(summary = "提交销售订单（带支付扣减）")
    @PostMapping("/submit")
    public SalesOrder submit(@RequestBody SalesRequest request) {
        // 模拟当前收银员ID为 1
        return salesService.createOrder(request, 1);
    }

    @Operation(summary = "取消订单/退货")
    @PostMapping("/cancel/{orderId}")
    public String cancel(@PathVariable Integer orderId) {
        salesService.cancelOrder(orderId);
        return "订单已取消，库存已原路退回";
    }
}
