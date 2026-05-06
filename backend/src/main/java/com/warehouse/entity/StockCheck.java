package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("stock_check")
public class StockCheck {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String checkNo;
    
    private Long warehouseId;
    
    private Long operatorId;
    
    /**
     * 状态: 0-盘点中, 1-已完成, 2-已取消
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
     * 盘点明细 (非数据库字段)
     */
    @TableField(exist = false)
    private List<StockCheckItem> items;
}
