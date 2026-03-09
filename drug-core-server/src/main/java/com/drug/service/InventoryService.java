package com.drug.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drug.entity.Inventory;

public interface InventoryService extends IService<Inventory> {
    
    /**
     * 更新库存逻辑
     * @param locationId 库位
     * @param batchId 批次
     * @param num 数量
     * @return 是否成功
     */
    boolean addOrUpdateStock(Integer locationId, Integer batchId, Integer num);
}
