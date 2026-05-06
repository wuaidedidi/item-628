package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.PageResult;
import com.warehouse.entity.*;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.*;
import com.warehouse.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StockOutService {
    
    @Autowired
    private StockOutMapper stockOutMapper;
    
    @Autowired
    private StockOutItemMapper stockOutItemMapper;
    
    @Autowired
    private WarehouseMapper warehouseMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private InventoryService inventoryService;
    
    public PageResult<StockOut> page(Integer pageNum, Integer pageSize, Long warehouseId, Integer type, Integer status, String keyword) {
        Page<StockOut> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<StockOut> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(StockOut::getWarehouseId, warehouseId);
        }
        if (type != null) {
            wrapper.eq(StockOut::getType, type);
        }
        if (status != null) {
            wrapper.eq(StockOut::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(StockOut::getOrderNo, keyword)
                    .or().like(StockOut::getCustomer, keyword));
        }
        wrapper.orderByDesc(StockOut::getCreateTime);
        
        Page<StockOut> result = stockOutMapper.selectPage(page, wrapper);
        fillStockOutInfo(result.getRecords());
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public StockOut getById(Long id) {
        StockOut stockOut = stockOutMapper.selectById(id);
        if (stockOut == null) {
            throw BusinessException.notFound("出库单不存在");
        }
        
        List<StockOutItem> items = stockOutItemMapper.selectList(
            new LambdaQueryWrapper<StockOutItem>().eq(StockOutItem::getStockOutId, id)
        );
        fillItemInfo(items);
        stockOut.setItems(items);
        
        Warehouse warehouse = warehouseMapper.selectById(stockOut.getWarehouseId());
        if (warehouse != null) {
            stockOut.setWarehouseName(warehouse.getName());
        }
        if (stockOut.getOperatorId() != null) {
            User operator = userMapper.selectById(stockOut.getOperatorId());
            if (operator != null) {
                stockOut.setOperatorName(operator.getNickname() != null ? operator.getNickname() : operator.getUsername());
            }
        }
        
        return stockOut;
    }
    
    @Transactional
    public void save(StockOut stockOut) {
        if (stockOut.getId() == null) {
            stockOut.setOrderNo(generateOrderNo());
            stockOut.setOperatorId(UserContext.getUserId());
            stockOut.setStatus(0);
            stockOutMapper.insert(stockOut);
            
            if (stockOut.getItems() != null) {
                for (StockOutItem item : stockOut.getItems()) {
                    item.setStockOutId(stockOut.getId());
                    stockOutItemMapper.insert(item);
                }
            }
        } else {
            StockOut existing = stockOutMapper.selectById(stockOut.getId());
            if (existing == null) {
                throw BusinessException.notFound("出库单不存在");
            }
            if (existing.getStatus() != 0) {
                throw new BusinessException("只能修改待审核的出库单");
            }
            
            stockOutMapper.updateById(stockOut);
            
            stockOutItemMapper.delete(
                new LambdaQueryWrapper<StockOutItem>().eq(StockOutItem::getStockOutId, stockOut.getId())
            );
            if (stockOut.getItems() != null) {
                for (StockOutItem item : stockOut.getItems()) {
                    item.setId(null);
                    item.setStockOutId(stockOut.getId());
                    stockOutItemMapper.insert(item);
                }
            }
        }
    }
    
    @Transactional
    public void approve(Long id) {
        StockOut stockOut = stockOutMapper.selectById(id);
        if (stockOut == null) {
            throw BusinessException.notFound("出库单不存在");
        }
        if (stockOut.getStatus() != 0) {
            throw new BusinessException("只能审核待审核的出库单");
        }
        
        // 检查并更新库存
        List<StockOutItem> items = stockOutItemMapper.selectList(
            new LambdaQueryWrapper<StockOutItem>().eq(StockOutItem::getStockOutId, id)
        );
        
        for (StockOutItem item : items) {
            Inventory inventory = inventoryService.getByWarehouseAndProduct(stockOut.getWarehouseId(), item.getProductId());
            if (inventory == null || inventory.getQuantity() < item.getQuantity()) {
                Product product = productMapper.selectById(item.getProductId());
                String productName = product != null ? product.getName() : "未知商品";
                throw new BusinessException("商品 [" + productName + "] 库存不足");
            }
        }
        
        for (StockOutItem item : items) {
            inventoryService.updateQuantity(stockOut.getWarehouseId(), item.getProductId(), -item.getQuantity());
        }
        
        stockOut.setStatus(1);
        stockOutMapper.updateById(stockOut);
    }
    
    @Transactional
    public void cancel(Long id) {
        StockOut stockOut = stockOutMapper.selectById(id);
        if (stockOut == null) {
            throw BusinessException.notFound("出库单不存在");
        }
        if (stockOut.getStatus() != 0) {
            throw new BusinessException("只能取消待审核的出库单");
        }
        
        stockOut.setStatus(2);
        stockOutMapper.updateById(stockOut);
    }
    
    public void delete(Long id) {
        StockOut stockOut = stockOutMapper.selectById(id);
        if (stockOut == null) {
            throw BusinessException.notFound("出库单不存在");
        }
        if (stockOut.getStatus() == 1) {
            throw new BusinessException("已完成的出库单不能删除");
        }
        
        stockOutItemMapper.delete(
            new LambdaQueryWrapper<StockOutItem>().eq(StockOutItem::getStockOutId, id)
        );
        stockOutMapper.deleteById(id);
    }
    
    private String generateOrderNo() {
        String prefix = "OUT";
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = stockOutMapper.selectCount(
            new LambdaQueryWrapper<StockOut>()
                .likeRight(StockOut::getOrderNo, prefix + date)
        );
        return String.format("%s%s%04d", prefix, date, count + 1);
    }
    
    private void fillStockOutInfo(List<StockOut> stockOuts) {
        if (stockOuts.isEmpty()) return;
        
        List<Long> warehouseIds = stockOuts.stream()
                .map(StockOut::getWarehouseId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> warehouseNameMap = warehouseMapper.selectBatchIds(warehouseIds)
                .stream()
                .collect(Collectors.toMap(Warehouse::getId, Warehouse::getName));
        
        List<Long> operatorIds = stockOuts.stream()
                .map(StockOut::getOperatorId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> operatorNameMap = operatorIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(operatorIds)
                        .stream()
                        .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
        
        stockOuts.forEach(s -> {
            s.setWarehouseName(warehouseNameMap.get(s.getWarehouseId()));
            if (s.getOperatorId() != null) {
                s.setOperatorName(operatorNameMap.get(s.getOperatorId()));
            }
        });
    }
    
    private void fillItemInfo(List<StockOutItem> items) {
        if (items.isEmpty()) return;
        
        List<Long> productIds = items.stream()
                .map(StockOutItem::getProductId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        
        items.forEach(item -> {
            Product product = productMap.get(item.getProductId());
            if (product != null) {
                item.setProductName(product.getName());
                item.setProductCode(product.getCode());
                item.setProductUnit(product.getUnit());
            }
        });
    }
}
