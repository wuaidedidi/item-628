package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.entity.Category;
import com.warehouse.exception.BusinessException;
import com.warehouse.mapper.CategoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    public List<Category> tree() {
        List<Category> allCategories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)
        );
        return buildTree(allCategories);
    }
    
    public List<Category> list(Integer status) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Category::getStatus, status);
        }
        wrapper.orderByAsc(Category::getSort);
        return categoryMapper.selectList(wrapper);
    }
    
    public Category getById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw BusinessException.notFound("分类不存在");
        }
        return category;
    }
    
    public void save(Category category) {
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        
        if (category.getId() == null) {
            // 新增
            categoryMapper.insert(category);
        } else {
            // 更新
            Category existing = categoryMapper.selectById(category.getId());
            if (existing == null) {
                throw BusinessException.notFound("分类不存在");
            }
            
            // 不允许将分类的父级设置为自己
            if (category.getId().equals(category.getParentId())) {
                throw new BusinessException("不能将分类的父级设置为自己");
            }
            
            categoryMapper.updateById(category);
        }
    }
    
    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw BusinessException.notFound("分类不存在");
        }
        
        // 检查是否有子分类
        Long childCount = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>().eq(Category::getParentId, id)
        );
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，无法删除");
        }
        
        // TODO: 检查是否有关联商品
        categoryMapper.deleteById(id);
    }
    
    private List<Category> buildTree(List<Category> allCategories) {
        Map<Long, List<Category>> parentMap = allCategories.stream()
                .collect(Collectors.groupingBy(Category::getParentId));
        
        List<Category> roots = parentMap.getOrDefault(0L, new ArrayList<>());
        roots.forEach(root -> buildChildren(root, parentMap));
        
        return roots;
    }
    
    private void buildChildren(Category parent, Map<Long, List<Category>> parentMap) {
        List<Category> children = parentMap.get(parent.getId());
        if (children != null) {
            parent.setChildren(children);
            children.forEach(child -> buildChildren(child, parentMap));
        }
    }
}
