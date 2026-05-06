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
public class StockCheckService {
    
    @Autowired
    private StockCheckMapper stockCheckMapper;
    
    @Autowired
    private StockCheckItemMapper stockCheckItemMapper;
    
    @Autowired
    private WarehouseMapper warehouseMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private InventoryService inventoryService;
    
    public PageResult<StockCheck> page(Integer pageNum, Integer pageSize, Long warehouseId, Integer status) {
        Page<StockCheck> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<StockCheck> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(StockCheck::getWarehouseId, warehouseId);
        }
        if (status != null) {
            wrapper.eq(StockCheck::getStatus, status);
        }
        wrapper.orderByDesc(StockCheck::getCreateTime);
        
        Page<StockCheck> result = stockCheckMapper.selectPage(page, wrapper);
        fillStockCheckInfo(result.getRecords());
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public StockCheck getById(Long id) {
        StockCheck stockCheck = stockCheckMapper.selectById(id);
        if (stockCheck == null) {
            throw BusinessException.notFound("盘点单不存在");
        }
        
        List<StockCheckItem> items = stockCheckItemMapper.selectList(
            new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getStockCheckId, id)
        );
        fillItemInfo(items);
        stockCheck.setItems(items);
        
        Warehouse warehouse = warehouseMapper.selectById(stockCheck.getWarehouseId());
        if (warehouse != null) {
            stockCheck.setWarehouseName(warehouse.getName());
        }
        if (stockCheck.getOperatorId() != null) {
            User operator = userMapper.selectById(stockCheck.getOperatorId());
            if (operator != null) {
                stockCheck.setOperatorName(operator.getNickname() != null ? operator.getNickname() : operator.getUsername());
            }
        }
        
        return stockCheck;
    }
    
    @Transactional
    public void save(StockCheck stockCheck) {
        if (stockCheck.getId() == null) {
            stockCheck.setCheckNo(generateCheckNo());
            stockCheck.setOperatorId(UserContext.getUserId());
            stockCheck.setStatus(0); // 盘点中
            stockCheckMapper.insert(stockCheck);
            
            if (stockCheck.getItems() != null) {
                for (StockCheckItem item : stockCheck.getItems()) {
                    item.setStockCheckId(stockCheck.getId());
                    item.setDiffQuantity(item.getActualQuantity() - item.getSystemQuantity());
                    stockCheckItemMapper.insert(item);
                }
            }
        } else {
            StockCheck existing = stockCheckMapper.selectById(stockCheck.getId());
            if (existing == null) {
                throw BusinessException.notFound("盘点单不存在");
            }
            if (existing.getStatus() != 0) {
                throw new BusinessException("只能修改盘点中的盘点单");
            }
            
            stockCheckMapper.updateById(stockCheck);
            
            stockCheckItemMapper.delete(
                new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getStockCheckId, stockCheck.getId())
            );
            if (stockCheck.getItems() != null) {
                for (StockCheckItem item : stockCheck.getItems()) {
                    item.setId(null);
                    item.setStockCheckId(stockCheck.getId());
                    item.setDiffQuantity(item.getActualQuantity() - item.getSystemQuantity());
                    stockCheckItemMapper.insert(item);
                }
            }
        }
    }
    
    @Transactional
    public void complete(Long id) {
        StockCheck stockCheck = stockCheckMapper.selectById(id);
        if (stockCheck == null) {
            throw BusinessException.notFound("盘点单不存在");
        }
        if (stockCheck.getStatus() != 0) {
            throw new BusinessException("只能完成盘点中的盘点单");
        }
        
        // 根据盘点结果更新库存
        List<StockCheckItem> items = stockCheckItemMapper.selectList(
            new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getStockCheckId, id)
        );
        for (StockCheckItem item : items) {
            if (item.getDiffQuantity() != 0) {
                inventoryService.setQuantity(stockCheck.getWarehouseId(), item.getProductId(), item.getActualQuantity());
            }
        }
        
        stockCheck.setStatus(1);
        stockCheckMapper.updateById(stockCheck);
    }
    
    @Transactional
    public void cancel(Long id) {
        StockCheck stockCheck = stockCheckMapper.selectById(id);
        if (stockCheck == null) {
            throw BusinessException.notFound("盘点单不存在");
        }
        if (stockCheck.getStatus() != 0) {
            throw new BusinessException("只能取消盘点中的盘点单");
        }
        
        stockCheck.setStatus(2);
        stockCheckMapper.updateById(stockCheck);
    }
    
    public void delete(Long id) {
        StockCheck stockCheck = stockCheckMapper.selectById(id);
        if (stockCheck == null) {
            throw BusinessException.notFound("盘点单不存在");
        }
        if (stockCheck.getStatus() == 1) {
            throw new BusinessException("已完成的盘点单不能删除");
        }
        
        stockCheckItemMapper.delete(
            new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getStockCheckId, id)
        );
        stockCheckMapper.deleteById(id);
    }
    
    private String generateCheckNo() {
        String prefix = "CK";
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = stockCheckMapper.selectCount(
            new LambdaQueryWrapper<StockCheck>()
                .likeRight(StockCheck::getCheckNo, prefix + date)
        );
        return String.format("%s%s%04d", prefix, date, count + 1);
    }
    
    private void fillStockCheckInfo(List<StockCheck> stockChecks) {
        if (stockChecks.isEmpty()) return;
        
        List<Long> warehouseIds = stockChecks.stream()
                .map(StockCheck::getWarehouseId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> warehouseNameMap = warehouseMapper.selectBatchIds(warehouseIds)
                .stream()
                .collect(Collectors.toMap(Warehouse::getId, Warehouse::getName));
        
        List<Long> operatorIds = stockChecks.stream()
                .map(StockCheck::getOperatorId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> operatorNameMap = operatorIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(operatorIds)
                        .stream()
                        .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
        
        stockChecks.forEach(s -> {
            s.setWarehouseName(warehouseNameMap.get(s.getWarehouseId()));
            if (s.getOperatorId() != null) {
                s.setOperatorName(operatorNameMap.get(s.getOperatorId()));
            }
        });
    }
    
    private void fillItemInfo(List<StockCheckItem> items) {
        if (items.isEmpty()) return;
        
        List<Long> productIds = items.stream()
                .map(StockCheckItem::getProductId)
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
