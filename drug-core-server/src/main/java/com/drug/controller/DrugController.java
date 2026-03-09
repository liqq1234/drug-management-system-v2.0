package com.drug.controller;

import com.drug.entity.Drug;
import com.drug.service.DrugService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "药品管理")
@RestController
@RequestMapping("/api/drug")
public class DrugController {

    @Autowired
    private DrugService drugService;

    @Operation(summary = "获取所有药品列表")
    @GetMapping("/list")
    public List<Drug> list() {
        return drugService.list();
    }

    @Operation(summary = "新增或修改药品")
    @PostMapping("/save")
    public boolean save(@RequestBody Drug drug) {
        return drugService.saveOrUpdate(drug);
    }

    @Operation(summary = "根据ID删除药品")
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Integer id) {
        return drugService.removeById(id);
    }

    @Operation(summary = "获取药品详情")
    @GetMapping("/{id}")
    public Drug getById(@PathVariable Integer id) {
        return drugService.getById(id);
    }
}
