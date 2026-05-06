package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.PageResult;
import com.warehouse.entity.*;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryService {
    
    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private WarehouseMapper warehouseMapper;
    
    @Autowired
    private ProductMapper productMapper;
    
    public PageResult<Inventory> page(Integer pageNum, Integer pageSize, Long warehouseId, Long productId, String keyword) {
        Page<Inventory> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(Inventory::getWarehouseId, warehouseId);
        }
        if (productId != null) {
            wrapper.eq(Inventory::getProductId, productId);
        }
        wrapper.orderByDesc(Inventory::getUpdateTime);
        
        Page<Inventory> result = inventoryMapper.selectPage(page, wrapper);
        
        // 填充关联信息
        fillInventoryInfo(result.getRecords());
        
        // 如果有关键字搜索，在内存中过滤
        if (StringUtils.hasText(keyword)) {
            List<Inventory> filtered = result.getRecords().stream()
                    .filter(inv -> (inv.getProductName() != null && inv.getProductName().contains(keyword))
                            || (inv.getProductCode() != null && inv.getProductCode().contains(keyword)))
                    .collect(Collectors.toList());
            return new PageResult<>(filtered, (long) filtered.size(), page.getCurrent(), page.getSize());
        }
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public List<Inventory> getByWarehouseId(Long warehouseId) {
        return inventoryMapper.selectByWarehouseId(warehouseId);
    }
    
    public List<Inventory> getLowStock() {
        return inventoryMapper.selectLowStock();
    }
    
    public Inventory getByWarehouseAndProduct(Long warehouseId, Long productId) {
        return inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getWarehouseId, warehouseId)
                .eq(Inventory::getProductId, productId)
        );
    }
    
    public void updateQuantity(Long warehouseId, Long productId, Integer delta) {
        Inventory inventory = getByWarehouseAndProduct(warehouseId, productId);
        
        if (inventory == null) {
            // 创建新的库存记录
            inventory = new Inventory();
            inventory.setWarehouseId(warehouseId);
            inventory.setProductId(productId);
            inventory.setQuantity(Math.max(0, delta));
            inventoryMapper.insert(inventory);
        } else {
            int newQuantity = inventory.getQuantity() + delta;
            if (newQuantity < 0) {
                throw new BusinessException("库存不足");
            }
            inventory.setQuantity(newQuantity);
            inventoryMapper.updateById(inventory);
        }
    }
    
    public void setQuantity(Long warehouseId, Long productId, Integer quantity) {
        if (quantity < 0) {
            throw new BusinessException("库存数量不能为负数");
        }
        
        Inventory inventory = getByWarehouseAndProduct(warehouseId, productId);
        
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setWarehouseId(warehouseId);
            inventory.setProductId(productId);
            inventory.setQuantity(quantity);
            inventoryMapper.insert(inventory);
        } else {
            inventory.setQuantity(quantity);
            inventoryMapper.updateById(inventory);
        }
    }
    
    private void fillInventoryInfo(List<Inventory> inventories) {
        if (inventories.isEmpty()) {
            return;
        }
        
        // 获取仓库信息
        List<Long> warehouseIds = inventories.stream()
                .map(Inventory::getWarehouseId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> warehouseNameMap = warehouseMapper.selectBatchIds(warehouseIds)
                .stream()
                .collect(Collectors.toMap(Warehouse::getId, Warehouse::getName));
        
        // 获取商品信息
        List<Long> productIds = inventories.stream()
                .map(Inventory::getProductId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));
        
        // 填充信息
        inventories.forEach(inv -> {
            inv.setWarehouseName(warehouseNameMap.get(inv.getWarehouseId()));
            Product product = productMap.get(inv.getProductId());
            if (product != null) {
                inv.setProductName(product.getName());
                inv.setProductCode(product.getCode());
                inv.setProductUnit(product.getUnit());
                inv.setWarningStock(product.getWarningStock());
            }
        });
    }
}
