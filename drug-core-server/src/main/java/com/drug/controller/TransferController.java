package com.drug.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drug.dto.TransferRequest;
import com.drug.entity.TransferOrder;
import com.drug.mapper.TransferOrderMapper;
import com.drug.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "调拨管理")
@RestController
@RequestMapping("/api/transfer")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @Autowired
    private TransferOrderMapper transferOrderMapper;

    @Operation(summary = "查询调拨单列表（可按状态筛选）")
    @GetMapping("/list")
    public List<TransferOrder> list(@RequestParam(required = false) String status) {
        LambdaQueryWrapper<TransferOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(TransferOrder::getStatus, status);
        }
        wrapper.orderByDesc(TransferOrder::getCreateTime);
        return transferOrderMapper.selectList(wrapper);
    }

    @Operation(summary = "发出调拨申请")
    @PostMapping("/dispatch")
    public String dispatch(@RequestBody TransferRequest request) {
        transferService.dispatch(request, 1);
        return "调拨请求已成功发出，请等待药房确认";
    }

    @Operation(summary = "确认接收调拨")
    @PostMapping("/confirm/{orderId}")
    public String confirm(@PathVariable Integer orderId) {
        transferService.confirmReceipt(orderId, 2);
        return "库存已成功转入目标药房";
    }

    @Operation(summary = "拒绝调拨")
    @PostMapping("/reject/{orderId}")
    public String reject(@PathVariable Integer orderId) {
        transferService.reject(orderId, 1);
        return "调拨已被拒绝，库存已退回原库房";
    }
}
