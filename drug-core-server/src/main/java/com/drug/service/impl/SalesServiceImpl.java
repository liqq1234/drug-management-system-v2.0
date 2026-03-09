package com.drug.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drug.dto.SalesRequest;
import com.drug.entity.*;
import com.drug.mapper.*;
import com.drug.service.InventoryService;
import com.drug.service.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SalesServiceImpl implements SalesService {

    @Autowired
    private SalesOrderMapper orderMapper;

    @Autowired
    private SalesItemMapper itemMapper;

    @Autowired
    private DrugBatchMapper batchMapper;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private InventoryService inventoryService;

    @Override
    @Transactional
    public SalesOrder createOrder(SalesRequest request, Integer operatorId) {
        // 1. 创建订单主表
        SalesOrder order = new SalesOrder();
        order.setOrderNo("SO" + System.currentTimeMillis());
        order.setCustomerInfo(request.getCustomerInfo());
        order.setStatus("DRAFT");
        order.setOperatorId(operatorId);
        order.setCreateTime(LocalDateTime.now());
        order.setTotalAmount(BigDecimal.ZERO);
        order.setProfitAmount(BigDecimal.ZERO);
        orderMapper.insert(order);

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalProfit = BigDecimal.ZERO;

        // 2. 遍历请求项，执行 FIFO 逻辑核心算法
        for (SalesRequest.SaleItemDTO itemDTO : request.getItems()) {
            int remainingToSell = itemDTO.getNum();

            // 获取该库位下该药品的所有批次库存，按有效期从小到大排序 (FIFO)
            List<Inventory> stocks = inventoryMapper.selectList(new LambdaQueryWrapper<Inventory>()
                    .eq(Inventory::getLocationId, request.getLocationId())
                    .inSql(Inventory::getBatchId, "SELECT id FROM drug_batch WHERE drug_id = " + itemDTO.getDrugId())
                    .gt(Inventory::getStockNum, 0)
                    .last("ORDER BY (SELECT expiry_date FROM drug_batch WHERE id = batch_id) ASC"));

            for (Inventory stock : stocks) {
                if (remainingToSell <= 0) break;

                int sellNum = Math.min(stock.getStockNum(), remainingToSell);
                
                // 扣减库存
                inventoryService.addOrUpdateStock(request.getLocationId(), stock.getBatchId(), -sellNum);

                // 记录销售明细
                DrugBatch batch = batchMapper.selectById(stock.getBatchId());
                SalesItem salesItem = new SalesItem();
                salesItem.setOrderId(order.getId());
                salesItem.setBatchId(batch.getId());
                salesItem.setNum(sellNum);
                salesItem.setUnitPrice(batch.getRetailPrice());
                salesItem.setCostPrice(batch.getPurchasePrice());
                itemMapper.insert(salesItem);

                // 计算订单总价和总利润
                BigDecimal itemTotal = batch.getRetailPrice().multiply(new BigDecimal(sellNum));
                BigDecimal itemCost = batch.getPurchasePrice().multiply(new BigDecimal(sellNum));
                totalAmount = totalAmount.add(itemTotal);
                totalProfit = totalProfit.add(itemTotal.subtract(itemCost));

                remainingToSell -= sellNum;
            }

            if (remainingToSell > 0) {
                throw new RuntimeException("库存不足，无法完成销售，缺口数量: " + remainingToSell);
            }
        }

        // 3. 更新订单汇总金额和状态
        order.setTotalAmount(totalAmount);
        order.setProfitAmount(totalProfit);
        order.setStatus("PAID"); 
        orderMapper.updateById(order);

        return order;
    }

    @Override
    @Transactional
    public void checkout(Integer orderId) {
        // 因在 createOrder 中已直接完成支付扣减逻辑（简化收银流程），此处可扩展为支付回调处理
        SalesOrder order = orderMapper.selectById(orderId);
        if (order != null && "DRAFT".equals(order.getStatus())) {
            order.setStatus("PAID");
            orderMapper.updateById(order);
        }
    }

    @Override
    @Transactional
    public void cancelOrder(Integer orderId) {
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null || !"PAID".equals(order.getStatus())) {
            throw new RuntimeException("只能取消已支付的订单以进行退货");
        }

        // 退货逻辑：将明细中的库存原路退回
        List<SalesItem> items = itemMapper.selectList(new LambdaQueryWrapper<SalesItem>().eq(SalesItem::getOrderId, orderId));
        // 注意：此处需要知道当时是从哪个 location 卖出的，可以在 order 表加个 locationId 字段
        // 为了演示方便，假设退回到 pharmacy (ID 2)
        for (SalesItem item : items) {
            inventoryService.addOrUpdateStock(2, item.getBatchId(), item.getNum());
        }

        order.setStatus("CANCELLED");
        orderMapper.updateById(order);
    }
}
