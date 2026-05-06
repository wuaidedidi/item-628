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
public class StockInService {
    
    @Autowired
    private StockInMapper stockInMapper;
    
    @Autowired
    private StockInItemMapper stockInItemMapper;
    
    @Autowired
    private WarehouseMapper warehouseMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private InventoryService inventoryService;
    
    public PageResult<StockIn> page(Integer pageNum, Integer pageSize, Long warehouseId, Integer type, Integer status, String keyword) {
        Page<StockIn> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<StockIn> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(StockIn::getWarehouseId, warehouseId);
        }
        if (type != null) {
            wrapper.eq(StockIn::getType, type);
        }
        if (status != null) {
            wrapper.eq(StockIn::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(StockIn::getOrderNo, keyword)
                    .or().like(StockIn::getSupplier, keyword));
        }
        wrapper.orderByDesc(StockIn::getCreateTime);
        
        Page<StockIn> result = stockInMapper.selectPage(page, wrapper);
        fillStockInInfo(result.getRecords());
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public StockIn getById(Long id) {
        StockIn stockIn = stockInMapper.selectById(id);
        if (stockIn == null) {
            throw BusinessException.notFound("入库单不存在");
        }
        
        // 获取明细
        List<StockInItem> items = stockInItemMapper.selectList(
            new LambdaQueryWrapper<StockInItem>().eq(StockInItem::getStockInId, id)
        );
        fillItemInfo(items);
        stockIn.setItems(items);
        
        // 填充关联信息
        Warehouse warehouse = warehouseMapper.selectById(stockIn.getWarehouseId());
        if (warehouse != null) {
            stockIn.setWarehouseName(warehouse.getName());
        }
        if (stockIn.getOperatorId() != null) {
            User operator = userMapper.selectById(stockIn.getOperatorId());
            if (operator != null) {
                stockIn.setOperatorName(operator.getNickname() != null ? operator.getNickname() : operator.getUsername());
            }
        }
        
        return stockIn;
    }
    
    @Transactional
    public void save(StockIn stockIn) {
        if (stockIn.getId() == null) {
            // 生成单号
            stockIn.setOrderNo(generateOrderNo());
            stockIn.setOperatorId(UserContext.getUserId());
            stockIn.setStatus(0); // 待审核
            stockInMapper.insert(stockIn);
            
            // 保存明细
            if (stockIn.getItems() != null) {
                for (StockInItem item : stockIn.getItems()) {
                    item.setStockInId(stockIn.getId());
                    stockInItemMapper.insert(item);
                }
            }
        } else {
            StockIn existing = stockInMapper.selectById(stockIn.getId());
            if (existing == null) {
                throw BusinessException.notFound("入库单不存在");
            }
            if (existing.getStatus() != 0) {
                throw new BusinessException("只能修改待审核的入库单");
            }
            
            stockInMapper.updateById(stockIn);
            
            // 删除原有明细，重新保存
            stockInItemMapper.delete(
                new LambdaQueryWrapper<StockInItem>().eq(StockInItem::getStockInId, stockIn.getId())
            );
            if (stockIn.getItems() != null) {
                for (StockInItem item : stockIn.getItems()) {
                    item.setId(null);
                    item.setStockInId(stockIn.getId());
                    stockInItemMapper.insert(item);
                }
            }
        }
    }
    
    @Transactional
    public void approve(Long id) {
        StockIn stockIn = stockInMapper.selectById(id);
        if (stockIn == null) {
            throw BusinessException.notFound("入库单不存在");
        }
        if (stockIn.getStatus() != 0) {
            throw new BusinessException("只能审核待审核的入库单");
        }
        
        // 更新库存
        List<StockInItem> items = stockInItemMapper.selectList(
            new LambdaQueryWrapper<StockInItem>().eq(StockInItem::getStockInId, id)
        );
        for (StockInItem item : items) {
            inventoryService.updateQuantity(stockIn.getWarehouseId(), item.getProductId(), item.getQuantity());
        }
        
        // 更新状态
        stockIn.setStatus(1);
        stockInMapper.updateById(stockIn);
    }
    
    @Transactional
    public void cancel(Long id) {
        StockIn stockIn = stockInMapper.selectById(id);
        if (stockIn == null) {
            throw BusinessException.notFound("入库单不存在");
        }
        if (stockIn.getStatus() != 0) {
            throw new BusinessException("只能取消待审核的入库单");
        }
        
        stockIn.setStatus(2);
        stockInMapper.updateById(stockIn);
    }
    
    public void delete(Long id) {
        StockIn stockIn = stockInMapper.selectById(id);
        if (stockIn == null) {
            throw BusinessException.notFound("入库单不存在");
        }
        if (stockIn.getStatus() == 1) {
            throw new BusinessException("已完成的入库单不能删除");
        }
        
        stockInItemMapper.delete(
            new LambdaQueryWrapper<StockInItem>().eq(StockInItem::getStockInId, id)
        );
        stockInMapper.deleteById(id);
    }
    
    private String generateOrderNo() {
        String prefix = "IN";
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = stockInMapper.selectCount(
            new LambdaQueryWrapper<StockIn>()
                .likeRight(StockIn::getOrderNo, prefix + date)
        );
        return String.format("%s%s%04d", prefix, date, count + 1);
    }
    
    private void fillStockInInfo(List<StockIn> stockIns) {
        if (stockIns.isEmpty()) return;
        
        List<Long> warehouseIds = stockIns.stream()
                .map(StockIn::getWarehouseId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> warehouseNameMap = warehouseMapper.selectBatchIds(warehouseIds)
                .stream()
                .collect(Collectors.toMap(Warehouse::getId, Warehouse::getName));
        
        List<Long> operatorIds = stockIns.stream()
                .map(StockIn::getOperatorId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> operatorNameMap = operatorIds.isEmpty() ? Map.of() :
                userMapper.selectBatchIds(operatorIds)
                        .stream()
                        .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
        
        stockIns.forEach(s -> {
            s.setWarehouseName(warehouseNameMap.get(s.getWarehouseId()));
            if (s.getOperatorId() != null) {
                s.setOperatorName(operatorNameMap.get(s.getOperatorId()));
            }
        });
    }
    
    private void fillItemInfo(List<StockInItem> items) {
        if (items.isEmpty()) return;
        
        List<Long> productIds = items.stream()
                .map(StockInItem::getProductId)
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
