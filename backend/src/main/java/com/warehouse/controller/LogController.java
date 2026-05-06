package com.warehouse.controller;

import com.warehouse.common.PageResult;
import com.warehouse.common.Result;
import com.warehouse.entity.OperationLog;
import com.warehouse.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/log")
public class LogController {
    
    @Autowired
    private OperationLogService operationLogService;
    
    @GetMapping("/page")
    public Result<PageResult<OperationLog>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String keyword) {
        PageResult<OperationLog> result = operationLogService.page(pageNum, pageSize, module, keyword);
        return Result.success(result);
    }
    
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        operationLogService.clear();
        return Result.success("日志已清空", null);
    }
}
