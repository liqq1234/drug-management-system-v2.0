package com.drug.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drug.dto.InventoryVO;
import com.drug.entity.DrugBatch;
import com.drug.mapper.InventoryMapper;
import com.drug.service.DrugBatchService;
import com.drug.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "批次管理")
@RestController
@RequestMapping("/api/batch")
public class DrugBatchController {

    @Autowired
    private DrugBatchService drugBatchService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Operation(summary = "获取所有批次列表")
    @GetMapping("/list")
    public List<DrugBatch> list() {
        return drugBatchService.list();
    }

    @Operation(summary = "根据药品ID获取批次列表")
    @GetMapping("/by-drug/{drugId}")
    public List<DrugBatch> getByDrugId(@PathVariable Integer drugId) {
        return drugBatchService.list(new LambdaQueryWrapper<DrugBatch>().eq(DrugBatch::getDrugId, drugId));
    }

    @Operation(summary = "新增或修改批次")
    @PostMapping("/save")
    public boolean save(@RequestBody DrugBatch batch) {
        return drugBatchService.saveOrUpdate(batch);
    }

    @Operation(summary = "新增批次并入库")
    @PostMapping("/save-and-stock")
    public boolean saveAndStock(@RequestBody DrugBatch batch,
                                @RequestParam Integer locationId,
                                @RequestParam Integer stockNum) {
        drugBatchService.saveOrUpdate(batch);
        return inventoryService.addOrUpdateStock(locationId, batch.getId(), stockNum);
    }

    @Operation(summary = "删除批次")
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Integer id) {
        return drugBatchService.removeById(id);
    }

    @Operation(summary = "查询指定库位下有库存的批次（用于调拨选择）")
    @GetMapping("/stock-list")
    public List<InventoryVO> getStockBatches(@RequestParam Integer locationId) {
        return inventoryMapper.listInventoryDetail(locationId);
    }
}
