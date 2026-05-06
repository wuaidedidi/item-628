package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.entity.StockOut;
import com.warehouse.service.StockOutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-out")
public class StockOutController {
    
    @Autowired
    private StockOutService stockOutService;
    
    @GetMapping("/page")
    public Result<PageResult<StockOut>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageResult<StockOut> result = stockOutService.page(pageNum, pageSize, warehouseId, type, status, keyword);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<StockOut> getById(@PathVariable Long id) {
        StockOut stockOut = stockOutService.getById(id);
        return Result.success(stockOut);
    }
    
    @PostMapping
    public Result<Void> save(@RequestBody StockOut stockOut) {
        stockOutService.save(stockOut);
        return Result.success("保存成功", null);
    }
    
    @PostMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        stockOutService.approve(id);
        return Result.success("审核完成", null);
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        stockOutService.cancel(id);
        return Result.success("取消成功", null);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stockOutService.delete(id);
        return Result.success("删除成功", null);
    }
}
