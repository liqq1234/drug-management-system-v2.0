package com.drug.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drug.entity.Inventory;
import com.drug.mapper.InventoryMapper;
import com.drug.service.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    @Override
    @Transactional
    public boolean addOrUpdateStock(Integer locationId, Integer batchId, Integer num) {
        // 先检查该库位和批次是否已有记录
        Inventory existing = baseMapper.selectOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getLocationId, locationId)
                .eq(Inventory::getBatchId, batchId));

        if (existing == null) {
            // 如果没有记录且要增加库存，则新增一条记录
            if (num > 0) {
                Inventory newStock = new Inventory();
                newStock.setLocationId(locationId);
                newStock.setBatchId(batchId);
                newStock.setStockNum(num);
                return baseMapper.insert(newStock) > 0;
            }
            return false; // 减少不存在的库存，直接返回失败
        }

        // 调用自定义 SQL 进行原子更新，防止并发导致的负库存
        int affectedRows = baseMapper.updateStock(locationId, batchId, num);
        
        if (affectedRows == 0) {
            throw new RuntimeException("库存更新失败：可能导致库存余额低于零");
        }
        
        return true;
    }
}
