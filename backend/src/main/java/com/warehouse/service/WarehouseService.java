package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.PageResult;
import com.warehouse.entity.Warehouse;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.WarehouseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class WarehouseService {
    
    @Autowired
    private WarehouseMapper warehouseMapper;
    
    public PageResult<Warehouse> page(Integer pageNum, Integer pageSize, String keyword, Integer status) {
        Page<Warehouse> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Warehouse::getName, keyword)
                    .or().like(Warehouse::getCode, keyword)
                    .or().like(Warehouse::getManager, keyword));
        }
        if (status != null) {
            wrapper.eq(Warehouse::getStatus, status);
        }
        wrapper.orderByDesc(Warehouse::getCreateTime);
        
        Page<Warehouse> result = warehouseMapper.selectPage(page, wrapper);
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public List<Warehouse> list(Integer status) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Warehouse::getStatus, status);
        }
        wrapper.orderByAsc(Warehouse::getCode);
        return warehouseMapper.selectList(wrapper);
    }
    
    public Warehouse getById(Long id) {
        Warehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw BusinessException.notFound("仓库不存在");
        }
        return warehouse;
    }
    
    public void save(Warehouse warehouse) {
        if (warehouse.getId() == null) {
            // 新增 - 检查编码唯一性
            Long count = warehouseMapper.selectCount(
                new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getCode, warehouse.getCode())
            );
            if (count > 0) {
                throw new BusinessException("仓库编码已存在");
            }
            warehouseMapper.insert(warehouse);
        } else {
            // 更新
            Warehouse existing = warehouseMapper.selectById(warehouse.getId());
            if (existing == null) {
                throw BusinessException.notFound("仓库不存在");
            }
            
            // 检查编码是否被其他仓库使用
            Long count = warehouseMapper.selectCount(
                new LambdaQueryWrapper<Warehouse>()
                    .eq(Warehouse::getCode, warehouse.getCode())
                    .ne(Warehouse::getId, warehouse.getId())
            );
            if (count > 0) {
                throw new BusinessException("仓库编码已被使用");
            }
            
            warehouseMapper.updateById(warehouse);
        }
    }
    
    public void delete(Long id) {
        Warehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw BusinessException.notFound("仓库不存在");
        }
        // TODO: 检查是否有关联库存数据
        warehouseMapper.deleteById(id);
    }
    
    public void updateStatus(Long id, Integer status) {
        Warehouse warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) {
            throw BusinessException.notFound("仓库不存在");
        }
        warehouse.setStatus(status);
        warehouseMapper.updateById(warehouse);
    }
}
