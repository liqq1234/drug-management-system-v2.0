package com.drug.controller;

import com.drug.entity.CustomerOrder;
import com.drug.service.CustomerOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "管理端-商城订单管理")
@RestController
@RequestMapping("/api/admin/customer-orders")
public class CustomerOrderController {

    @Autowired
    private CustomerOrderService customerOrderService;

    @Operation(summary = "查询所有商城订单")
    @GetMapping
    public List<CustomerOrder> list() {
        return customerOrderService.listAll();
    }

    @Operation(summary = "查询订单详情")
    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable Integer id) {
        return customerOrderService.getOrderDetail(id);
    }

    @Operation(summary = "确认订单")
    @PutMapping("/{id}/confirm")
    public String confirm(@PathVariable Integer id) {
        customerOrderService.confirmOrder(id);
        return "订单已确认";
    }

    @Operation(summary = "完成订单(扣减库存)")
    @PutMapping("/{id}/complete")
    public String complete(@PathVariable Integer id) {
        customerOrderService.completeOrder(id);
        return "订单已完成，库存已扣减";
    }

    @Operation(summary = "取消订单")
    @PutMapping("/{id}/cancel")
    public String cancel(@PathVariable Integer id) {
        customerOrderService.cancelOrder(id);
        return "订单已取消";
    }
}
