package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.entity.Inventory;
import com.warehouse.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;
    
    @GetMapping("/page")
    public Result<PageResult<Inventory>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String keyword) {
        PageResult<Inventory> result = inventoryService.page(pageNum, pageSize, warehouseId, productId, keyword);
        return Result.success(result);
    }
    
    @GetMapping("/warehouse/{warehouseId}")
    public Result<List<Inventory>> getByWarehouse(@PathVariable Long warehouseId) {
        List<Inventory> list = inventoryService.getByWarehouseId(warehouseId);
        return Result.success(list);
    }
    
    @GetMapping("/low-stock")
    public Result<List<Inventory>> getLowStock() {
        List<Inventory> list = inventoryService.getLowStock();
        return Result.success(list);
    }
}
