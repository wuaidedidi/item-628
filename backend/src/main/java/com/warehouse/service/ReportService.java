package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportService {
    
    @Autowired
    private WarehouseMapper warehouseMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private StockInMapper stockInMapper;
    
    @Autowired
    private StockOutMapper stockOutMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 获取仪表盘统计数据
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 基础统计
        stats.put("warehouseCount", warehouseMapper.selectCount(
            new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getStatus, 1)
        ));
        stats.put("productCount", productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)
        ));
        stats.put("userCount", userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
        ));
        
        // 库存总量
        List<Inventory> inventories = inventoryMapper.selectList(null);
        int totalStock = inventories.stream().mapToInt(Inventory::getQuantity).sum();
        stats.put("totalStock", totalStock);
        
        // 库存预警数量
        List<Inventory> lowStockList = inventoryMapper.selectLowStock();
        stats.put("lowStockCount", lowStockList.size());
        
        // 今日入库/出库单数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        
        stats.put("todayStockInCount", stockInMapper.selectCount(
            new LambdaQueryWrapper<StockIn>()
                .between(StockIn::getCreateTime, todayStart, todayEnd)
        ));
        stats.put("todayStockOutCount", stockOutMapper.selectCount(
            new LambdaQueryWrapper<StockOut>()
                .between(StockOut::getCreateTime, todayStart, todayEnd)
        ));
        
        // 待审核数量
        stats.put("pendingStockInCount", stockInMapper.selectCount(
            new LambdaQueryWrapper<StockIn>().eq(StockIn::getStatus, 0)
        ));
        stats.put("pendingStockOutCount", stockOutMapper.selectCount(
            new LambdaQueryWrapper<StockOut>().eq(StockOut::getStatus, 0)
        ));
        
        return stats;
    }
    
    /**
     * 获取库存预警列表
     */
    public List<Inventory> getLowStockList() {
        return inventoryMapper.selectLowStock();
    }
    
    /**
     * 获取最近7天出入库趋势
     */
    public Map<String, Object> getStockTrend() {
        Map<String, Object> result = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> stockInCounts = new ArrayList<>();
        List<Long> stockOutCounts = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.toString());
            
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            
            long inCount = stockInMapper.selectCount(
                new LambdaQueryWrapper<StockIn>()
                    .between(StockIn::getCreateTime, dayStart, dayEnd)
                    .eq(StockIn::getStatus, 1)
            );
            long outCount = stockOutMapper.selectCount(
                new LambdaQueryWrapper<StockOut>()
                    .between(StockOut::getCreateTime, dayStart, dayEnd)
                    .eq(StockOut::getStatus, 1)
            );
            
            stockInCounts.add(inCount);
            stockOutCounts.add(outCount);
        }
        
        result.put("dates", dates);
        result.put("stockInCounts", stockInCounts);
        result.put("stockOutCounts", stockOutCounts);
        
        return result;
    }
    
    /**
     * 获取各仓库库存分布
     */
    public List<Map<String, Object>> getWarehouseStockDistribution() {
        List<Warehouse> warehouses = warehouseMapper.selectList(
            new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getStatus, 1)
        );
        
        return warehouses.stream().map(warehouse -> {
            Map<String, Object> item = new HashMap<>();
            item.put("warehouseName", warehouse.getName());
            
            List<Inventory> inventories = inventoryMapper.selectList(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getWarehouseId, warehouse.getId())
            );
            int totalQuantity = inventories.stream().mapToInt(Inventory::getQuantity).sum();
            item.put("quantity", totalQuantity);
            
            return item;
        }).collect(Collectors.toList());
    }
    
    /**
     * 获取商品分类库存分布
     */
    public List<Map<String, Object>> getCategoryStockDistribution() {
        List<Product> products = productMapper.selectList(
            new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)
        );
        
        // 按分类分组
        Map<Long, List<Product>> productsByCategory = products.stream()
                .filter(p -> p.getCategoryId() != null)
                .collect(Collectors.groupingBy(Product::getCategoryId));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, List<Product>> entry : productsByCategory.entrySet()) {
            List<Long> productIds = entry.getValue().stream()
                    .map(Product::getId)
                    .collect(Collectors.toList());
            
            List<Inventory> inventories = inventoryMapper.selectList(
                new LambdaQueryWrapper<Inventory>().in(Inventory::getProductId, productIds)
            );
            int totalQuantity = inventories.stream().mapToInt(Inventory::getQuantity).sum();
            
            Map<String, Object> item = new HashMap<>();
            item.put("categoryId", entry.getKey());
            item.put("productCount", entry.getValue().size());
            item.put("quantity", totalQuantity);
            result.add(item);
        }
        
        return result;
    }
}
