package com.drug.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drug.entity.CustomerOrder;
import com.drug.entity.CustomerOrderItem;
import com.drug.entity.Inventory;
import com.drug.mapper.CustomerOrderItemMapper;
import com.drug.mapper.CustomerOrderMapper;
import com.drug.mapper.InventoryMapper;
import com.drug.service.CustomerOrderService;
import com.drug.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerOrderServiceImpl implements CustomerOrderService {

    @Autowired
    private CustomerOrderMapper orderMapper;

    @Autowired
    private CustomerOrderItemMapper itemMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private com.drug.mapper.DrugBatchMapper drugBatchMapper;

    @Override
    public List<CustomerOrder> listAll() {
        return orderMapper.selectList(new LambdaQueryWrapper<CustomerOrder>()
                .orderByDesc(CustomerOrder::getCreateTime));
    }

    @Override
    public Map<String, Object> getOrderDetail(Integer id) {
        CustomerOrder order = orderMapper.selectById(id);
        List<CustomerOrderItem> items = itemMapper.selectList(new LambdaQueryWrapper<CustomerOrderItem>()
                .eq(CustomerOrderItem::getOrderId, id));
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        return result;
    }

    @Override
    public void confirmOrder(Integer id) {
        CustomerOrder order = orderMapper.selectById(id);
        if (order != null && "PENDING".equals(order.getStatus())) {
            order.setStatus("CONFIRMED");
            orderMapper.updateById(order);
        }
    }

    @Override
    @Transactional
    public void completeOrder(Integer id) {
        CustomerOrder order = orderMapper.selectById(id);
        if (order == null || !"CONFIRMED".equals(order.getStatus())) {
            throw new RuntimeException("订单状态不支持完成操作");
        }

        List<CustomerOrderItem> items = itemMapper.selectList(new LambdaQueryWrapper<CustomerOrderItem>()
                .eq(CustomerOrderItem::getOrderId, id));

        // 默认从“中心药房” (location_id=2) 扣除库存
        Integer shopLocationId = 2;

        for (CustomerOrderItem item : items) {
             // 找到该药的所有批次
             List<com.drug.entity.DrugBatch> batches = drugBatchMapper.selectList(
                     new LambdaQueryWrapper<com.drug.entity.DrugBatch>().eq(com.drug.entity.DrugBatch::getDrugId, item.getDrugId()));
             
             int remainingToDeduct = item.getNum();
             for (com.drug.entity.DrugBatch batch : batches) {
                 if (remainingToDeduct <= 0) break;
                 
                 // 检查该批次在中心药房的库存
                 Inventory inv = inventoryMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                         .eq(Inventory::getLocationId, shopLocationId)
                         .eq(Inventory::getBatchId, batch.getId()));
                 
                 if (inv != null && inv.getStockNum() > 0) {
                     int deductNum = Math.min(inv.getStockNum(), remainingToDeduct);
                     inventoryService.addOrUpdateStock(shopLocationId, batch.getId(), -deductNum);
                     remainingToDeduct -= deductNum;
                 }
             }
             
             if (remainingToDeduct > 0) {
                 throw new RuntimeException("药品 '" + item.getDrugName() + "' 库房可用件数不足");
             }
        }

        // 修改状态为 COMPLETED
        order.setStatus("COMPLETED");
        orderMapper.updateById(order);
    }

    @Override
    public void cancelOrder(Integer id) {
        CustomerOrder order = orderMapper.selectById(id);
        if (order != null) {
            order.setStatus("CANCELLED");
            orderMapper.updateById(order);
        }
    }
}
