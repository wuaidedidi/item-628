package com.warehouse.aspect;

import com.warehouse.entity.OperationLog;
import com.warehouse.service.OperationLogService;
import com.warehouse.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Aspect
@Component
public class OperationLogAspect {
    
    @Autowired
    private OperationLogService operationLogService;
    
    // 拦截所有Controller的方法，但排除AuthController的login/register和LogController
    @Pointcut("execution(* com.warehouse.controller..*.*(..)) " +
              "&& !execution(* com.warehouse.controller.AuthController.login(..)) " +
              "&& !execution(* com.warehouse.controller.AuthController.register(..)) " +
              "&& !execution(* com.warehouse.controller.LogController.*(..)) " +
              "&& !execution(* com.warehouse.controller.HealthController.*(..)) " +
              "&& !execution(* com.warehouse.controller.ReportController.*(..))")
    public void logPointcut() {}
    
    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        OperationLog log = new OperationLog();
        
        try {
            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                log.setIp(getClientIp(request));
            }
            
            // 获取用户信息
            Long userId = UserContext.getUserId();
            String username = UserContext.getUsername();
            log.setUserId(userId);
            log.setUsername(username != null ? username : "anonymous");
            
            // 获取方法信息
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            String className = joinPoint.getTarget().getClass().getSimpleName();
            String methodName = method.getName();
            
            // 设置模块名称
            log.setModule(getModuleName(className));
            
            // 设置操作描述
            log.setOperation(getOperationDesc(method, methodName));
            
            // 设置方法信息
            log.setMethod(className + "." + methodName);
            
            // 设置参数（简化处理，避免复杂对象序列化问题）
            try {
                Object[] args = joinPoint.getArgs();
                if (args != null && args.length > 0) {
                    StringBuilder sb = new StringBuilder("[");
                    for (int i = 0; i < args.length; i++) {
                        if (i > 0) sb.append(", ");
                        Object arg = args[i];
                        if (arg == null) {
                            sb.append("null");
                        } else if (arg instanceof String || arg instanceof Number || arg instanceof Boolean) {
                            sb.append(arg);
                        } else {
                            sb.append(arg.getClass().getSimpleName());
                        }
                    }
                    sb.append("]");
                    String params = sb.toString();
                    if (params.length() > 500) {
                        params = params.substring(0, 500) + "...";
                    }
                    log.setParams(params);
                }
            } catch (Exception e) {
                log.setParams("[参数记录异常]");
            }
            
            // 执行方法
            Object result = joinPoint.proceed();
            
            // 设置状态为成功
            log.setStatus(1);
            
            return result;
            
        } catch (Throwable e) {
            // 设置状态为失败
            log.setStatus(0);
            log.setErrorMsg(e.getMessage());
            throw e;
            
        } finally {
            // 计算耗时
            long costTime = System.currentTimeMillis() - startTime;
            log.setCostTime(costTime);
            
            // 保存日志（异步或同步均可）
            try {
                operationLogService.save(log);
            } catch (Exception e) {
                // 日志保存失败不影响主流程
            }
        }
    }
    
    private String getModuleName(String className) {
        if (className.contains("User")) return "用户管理";
        if (className.contains("Warehouse")) return "仓库管理";
        if (className.contains("Category")) return "分类管理";
        if (className.contains("Product")) return "商品管理";
        if (className.contains("Inventory")) return "库存管理";
        if (className.contains("StockIn")) return "入库管理";
        if (className.contains("StockOut")) return "出库管理";
        if (className.contains("StockCheck")) return "盘点管理";
        return "系统管理";
    }
    
    private String getOperationDesc(Method method, String methodName) {
        // 根据HTTP方法注解判断操作类型
        if (method.isAnnotationPresent(PostMapping.class)) {
            if (methodName.contains("approve")) return "审核通过";
            if (methodName.contains("cancel")) return "取消";
            if (methodName.contains("complete")) return "完成";
            return "新增";
        }
        if (method.isAnnotationPresent(PutMapping.class)) {
            if (methodName.contains("status")) return "修改状态";
            if (methodName.contains("password")) return "修改密码";
            if (methodName.contains("profile")) return "修改个人信息";
            return "修改";
        }
        if (method.isAnnotationPresent(DeleteMapping.class)) {
            return "删除";
        }
        if (method.isAnnotationPresent(GetMapping.class)) {
            if (methodName.contains("page")) return "分页查询";
            if (methodName.contains("list")) return "列表查询";
            return "查询";
        }
        return methodName;
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
