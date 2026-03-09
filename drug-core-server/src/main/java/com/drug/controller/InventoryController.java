package com.drug.controller;

import com.drug.dto.InventoryVO;
import com.drug.mapper.InventoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "库存管理")
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Operation(summary = "查询库存明细列表（支持按库位筛选）")
    @GetMapping("/list")
    public List<InventoryVO> list(@RequestParam(required = false) Integer locationId) {
        return inventoryMapper.listInventoryDetail(locationId);
    }

    @Operation(summary = "按药品名称搜索库存（收银台用）")
    @GetMapping("/search")
    public List<InventoryVO> search(@RequestParam Integer locationId, @RequestParam String keyword) {
        return inventoryMapper.searchByDrugName(locationId, keyword);
    }
}
