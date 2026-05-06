package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.entity.Warehouse;
import com.warehouse.service.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {
    
    @Autowired
    private WarehouseService warehouseService;
    
    @GetMapping("/page")
    public Result<PageResult<Warehouse>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<Warehouse> result = warehouseService.page(pageNum, pageSize, keyword, status);
        return Result.success(result);
    }
    
    @GetMapping("/list")
    public Result<List<Warehouse>> list(@RequestParam(required = false) Integer status) {
        List<Warehouse> list = warehouseService.list(status);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<Warehouse> getById(@PathVariable Long id) {
        Warehouse warehouse = warehouseService.getById(id);
        return Result.success(warehouse);
    }
    
    @PostMapping
    public Result<Void> save(@RequestBody Warehouse warehouse) {
        warehouseService.save(warehouse);
        return Result.success("保存成功", null);
    }
    
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> statusForm) {
        Integer status = statusForm.get("status");
        warehouseService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.delete(id);
        return Result.success("删除成功", null);
    }
}
