package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("stock_in")
public class StockIn {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    
    private Long warehouseId;
    
    /**
     * 入库类型: 1-采购入库, 2-退货入库, 3-调拨入库
     */
    private Integer type;
    
    private String supplier;
    
    private Long operatorId;
    
    /**
     * 状态: 0-待审核, 1-已完成, 2-已取消
     */
    private Integer status;
    
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 仓库名称 (非数据库字段)
     */
    @TableField(exist = false)
    private String warehouseName;
    
    /**
     * 操作员名称 (非数据库字段)
     */
    @TableField(exist = false)
    private String operatorName;
    
    /**
     * 入库明细 (非数据库字段)
     */
    @TableField(exist = false)
    private List<StockInItem> items;
}
