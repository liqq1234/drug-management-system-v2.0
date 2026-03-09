package com.drug.service;

import com.drug.dto.SalesRequest;
import com.drug.entity.SalesOrder;

public interface SalesService {
    
    /**
     * 创建销售订单（处于 DRAFT 状态，此时不扣库存）
     */
    SalesOrder createOrder(SalesRequest request, Integer operatorId);

    /**
     * 确认支付（核心：执行 FIFO 自动扣减库存，计算利润，更新状态为 PAID）
     */
    void checkout(Integer orderId);

    /**
     * 取消订单
     */
    void cancelOrder(Integer orderId);
}
