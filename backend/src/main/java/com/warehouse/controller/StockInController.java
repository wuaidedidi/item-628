package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.entity.StockIn;
import com.warehouse.service.StockInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-in")
public class StockInController {
    
    @Autowired
    private StockInService stockInService;
    
    @GetMapping("/page")
    public Result<PageResult<StockIn>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageResult<StockIn> result = stockInService.page(pageNum, pageSize, warehouseId, type, status, keyword);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<StockIn> getById(@PathVariable Long id) {
        StockIn stockIn = stockInService.getById(id);
        return Result.success(stockIn);
    }
    
    @PostMapping
    public Result<Void> save(@RequestBody StockIn stockIn) {
        stockInService.save(stockIn);
        return Result.success("保存成功", null);
    }
    
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        stockInService.approve(id);
        return Result.success("审核完成", null);
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        stockInService.cancel(id);
        return Result.success("取消成功", null);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stockInService.delete(id);
        return Result.success("删除成功", null);
    }
}
