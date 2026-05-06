package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("stock_out_item")
public class StockOutItem {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long stockOutId;
    
    private Long productId;
    
    private Integer quantity;
    
    private BigDecimal price;
    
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
