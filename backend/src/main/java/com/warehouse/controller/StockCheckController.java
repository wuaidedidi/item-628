package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.entity.StockCheck;
import com.warehouse.service.StockCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-check")
public class StockCheckController {
    
    @Autowired
    private StockCheckService stockCheckService;
    
    @GetMapping("/page")
    public Result<PageResult<StockCheck>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Integer status) {
        PageResult<StockCheck> result = stockCheckService.page(pageNum, pageSize, warehouseId, status);
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    public Result<StockCheck> getById(@PathVariable Long id) {
        StockCheck stockCheck = stockCheckService.getById(id);
        return Result.success(stockCheck);
    }
    
    @PostMapping
    public Result<Void> save(@RequestBody StockCheck stockCheck) {
        stockCheckService.save(stockCheck);
        return Result.success("保存成功", null);
    }
    
    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        stockCheckService.complete(id);
        return Result.success("盘点完成", null);
    }
    
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        stockCheckService.cancel(id);
        return Result.success("取消成功", null);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        stockCheckService.delete(id);
        return Result.success("删除成功", null);
    }
}
