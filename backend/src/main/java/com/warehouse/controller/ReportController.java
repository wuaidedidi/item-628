package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.entity.Inventory;
import com.warehouse.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = reportService.getDashboardStats();
        return Result.success(stats);
    }
    
    @GetMapping("/low-stock")
    public Result<List<Inventory>> getLowStock() {
        List<Inventory> list = reportService.getLowStockList();
        return Result.success(list);
    }
    
    @GetMapping("/stock-trend")
    public Result<Map<String, Object>> getStockTrend() {
        Map<String, Object> trend = reportService.getStockTrend();
        return Result.success(trend);
    }
    
    @GetMapping("/warehouse-distribution")
    public Result<List<Map<String, Object>>> getWarehouseDistribution() {
        List<Map<String, Object>> distribution = reportService.getWarehouseStockDistribution();
        return Result.success(distribution);
    }
    
    @GetMapping("/category-distribution")
    public Result<List<Map<String, Object>>> getCategoryDistribution() {
        List<Map<String, Object>> distribution = reportService.getCategoryStockDistribution();
        return Result.success(distribution);
    }
}
