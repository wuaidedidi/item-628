package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("stock_out")
public class StockOut {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    
    private Long warehouseId;
    
    /**
     * 出库类型: 1-销售出库, 2-领用出库, 3-调拨出库
     */
    private Integer type;
    
    private String customer;
    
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
     * 出库明细 (非数据库字段)
     */
    @TableField(exist = false)
    private List<StockOutItem> items;
}
