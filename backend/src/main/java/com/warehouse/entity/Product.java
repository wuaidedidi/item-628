package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String code;
    
    private Long categoryId;
    
    private String unit;
    
    private String spec;
    
    private BigDecimal price;
    
    private Integer warningStock;
    
    private String image;
    
    /**
     * 状态: 0-停用, 1-启用
     */
    private Integer status;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 分类名称 (非数据库字段)
     */
    @TableField(exist = false)
    private String categoryName;
}
