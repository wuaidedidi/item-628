package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long warehouseId;
    
    private Long productId;
    
    private Integer quantity;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 仓库名称 (非数据库字段)
     */
    @TableField(exist = false)
    private String warehouseName;
    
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
    
    /**
     * 预警库存 (非数据库字段)
     */
    @TableField(exist = false)
    private Integer warningStock;
}
