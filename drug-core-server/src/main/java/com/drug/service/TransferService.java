package com.drug.service;

import com.drug.dto.TransferRequest;

public interface TransferService {
    
    /**
     * 发出调拨请求（扣减源库库存，创建PENDING订单）
     */
    void dispatch(TransferRequest request, Integer operatorId);

    /**
     * 确认接收调拨（增加目标库库存，订单置为COMPLETED）
     */
    void confirmReceipt(Integer orderId, Integer receiverId);

    /**
     * 拒绝调拨（回退源库库存，订单置为REJECTED）
     */
    void reject(Integer orderId, Integer operatorId);
}
