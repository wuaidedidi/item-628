package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.PageResult;
import com.warehouse.entity.Category;
import com.warehouse.entity.Product;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.CategoryMapper;
import com.warehouse.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductService {
    
    @Autowired
    private ProductMapper productMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    public PageResult<Product> page(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getCode, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        
        Page<Product> result = productMapper.selectPage(page, wrapper);
        
        // 填充分类名称
        List<Long> categoryIds = result.getRecords().stream()
                .map(Product::getCategoryId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        if (!categoryIds.isEmpty()) {
            Map<Long, String> categoryNameMap = categoryMapper.selectBatchIds(categoryIds)
                    .stream()
                    .collect(Collectors.toMap(Category::getId, Category::getName));
            
            result.getRecords().forEach(product -> {
                if (product.getCategoryId() != null) {
                    product.setCategoryName(categoryNameMap.get(product.getCategoryId()));
                }
            });
        }
        
        return new PageResult<>(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }
    
    public List<Product> list(Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }
        wrapper.orderByAsc(Product::getCode);
        return productMapper.selectList(wrapper);
    }
    
    public Product getById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw BusinessException.notFound("商品不存在");
        }
        
        // 填充分类名称
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                product.setCategoryName(category.getName());
            }
        }
        
        return product;
    }
    
    public void save(Product product) {
        if (product.getId() == null) {
            // 新增 - 检查编码唯一性
            Long count = productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getCode, product.getCode())
            );
            if (count > 0) {
                throw new BusinessException("商品编码已存在");
            }
            productMapper.insert(product);
        } else {
            // 更新
            Product existing = productMapper.selectById(product.getId());
            if (existing == null) {
                throw BusinessException.notFound("商品不存在");
            }
            
            // 检查编码是否被其他商品使用
            Long count = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                    .eq(Product::getCode, product.getCode())
                    .ne(Product::getId, product.getId())
            );
            if (count > 0) {
                throw new BusinessException("商品编码已被使用");
            }
            
            productMapper.updateById(product);
        }
    }
    
    public void delete(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw BusinessException.notFound("商品不存在");
        }
        // TODO: 检查是否有关联库存数据
        productMapper.deleteById(id);
    }
    
    public void updateStatus(Long id, Integer status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw BusinessException.notFound("商品不存在");
        }
        product.setStatus(status);
        productMapper.updateById(product);
    }
}
