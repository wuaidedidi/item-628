package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("stock_check_item")
public class StockCheckItem {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long stockCheckId;
    
    private Long productId;
    
    private Integer systemQuantity;
    
    private Integer actualQuantity;
    
    private Integer diffQuantity;
    
    private String remark;
    
    /**
     * 商品名称 (非数据库字段)
     */
    @TableField(exist = false)
    private String productName;
    
    /**
     * 商品编码 (非数据库字段)
     */
    @TableField(exist = false)
    private String productCode;
    
    /**
     * 商品单位 (非数据库字段)
     */
    @TableField(exist = false)
    private String productUnit;
}
