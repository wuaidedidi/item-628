package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("operation_log")
public class OperationLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String username;
    
    private String module;
    
    private String operation;
    
    private String method;
    
    private String params;
    
    private String ip;
    
    /**
     * 状态: 0-失败, 1-成功
     */
    private Integer status;
    
    private String errorMsg;
    
    private Long costTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
