package com.drug.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drug.dto.TransferRequest;
import com.drug.entity.TransferItem;
import com.drug.entity.TransferOrder;
import com.drug.mapper.TransferItemMapper;
import com.drug.mapper.TransferOrderMapper;
import com.drug.service.InventoryService;
import com.drug.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransferServiceImpl implements TransferService {

    @Autowired
    private TransferOrderMapper orderMapper;

    @Autowired
    private TransferItemMapper itemMapper;

    @Autowired
    private InventoryService inventoryService;

    @Override
    @Transactional
    public void dispatch(TransferRequest request, Integer operatorId) {
        // 1. 创建调拨主单
        TransferOrder order = new TransferOrder();
        order.setOrderNo("TF" + System.currentTimeMillis());
        order.setFromLocationId(request.getFromLocationId());
        order.setToLocationId(request.getToLocationId());
        order.setStatus("PENDING");
        order.setOperatorId(operatorId);
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        // 2. 处理明细并扣减源库库存
        for (TransferRequest.TransferItemDTO itemDTO : request.getItems()) {
            TransferItem item = new TransferItem();
            item.setOrderId(order.getId());
            item.setBatchId(itemDTO.getBatchId());
            item.setNum(itemDTO.getNum());
            itemMapper.insert(item);

            // 扣减源库位库存 (负值代表扣减)
            inventoryService.addOrUpdateStock(request.getFromLocationId(), itemDTO.getBatchId(), -itemDTO.getNum());
        }
    }

    @Override
    @Transactional
    public void confirmReceipt(Integer orderId, Integer receiverId) {
        TransferOrder order = orderMapper.selectById(orderId);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态错误或不存在");
        }

        // 1. 增加目标库位库存
        List<TransferItem> items = itemMapper.selectList(new LambdaQueryWrapper<TransferItem>()
                .eq(TransferItem::getOrderId, orderId));
        
        for (TransferItem item : items) {
            inventoryService.addOrUpdateStock(order.getToLocationId(), item.getBatchId(), item.getNum());
        }

        // 2. 更新单据状态
        order.setStatus("COMPLETED");
        order.setReceiverId(receiverId);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void reject(Integer orderId, Integer operatorId) {
        TransferOrder order = orderMapper.selectById(orderId);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("订单状态错误或不存在");
        }

        // 1. 退回源库位库存
        List<TransferItem> items = itemMapper.selectList(new LambdaQueryWrapper<TransferItem>()
                .eq(TransferItem::getOrderId, orderId));
        
        for (TransferItem item : items) {
            inventoryService.addOrUpdateStock(order.getFromLocationId(), item.getBatchId(), item.getNum());
        }

        // 2. 更新状态
        order.setStatus("REJECTED");
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
}
