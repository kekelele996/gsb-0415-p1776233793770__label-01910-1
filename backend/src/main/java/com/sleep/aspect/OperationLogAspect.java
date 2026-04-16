package com.sleep.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sleep.annotation.Log;
import com.sleep.entity.OperationLog;
import com.sleep.mapper.OperationLogMapper;
import com.sleep.util.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.sleep.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            result = point.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            try {
                saveLog(point, result, exception, System.currentTimeMillis() - startTime);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private void saveLog(ProceedingJoinPoint point, Object result, Exception exception, long duration) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        Log logAnnotation = method.getAnnotation(Log.class);

        OperationLog operationLog = new OperationLog();
        operationLog.setModule(logAnnotation.module());
        operationLog.setAction(logAnnotation.action());
        operationLog.setMethod(point.getTarget().getClass().getName() + "." + method.getName());
        operationLog.setDuration((int) duration);

        // 设置用户信息
        if (SecurityUtil.getCurrentUser() != null) {
            operationLog.setUserId(SecurityUtil.getCurrentUserId());
            operationLog.setUsername(SecurityUtil.getCurrentUsername());
        }

        // 设置请求参数
        try {
            Object[] args = point.getArgs();
            if (args != null && args.length > 0) {
                operationLog.setParams(objectMapper.writeValueAsString(args));
            }
        } catch (Exception e) {
            log.warn("序列化请求参数失败", e);
        }

        // 设置结果
        if (exception != null) {
            operationLog.setResult("ERROR: " + exception.getMessage());
        } else {
            operationLog.setResult("SUCCESS");
        }

        // 设置IP
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operationLog.setIp(getIpAddress(request));
            }
        } catch (Exception e) {
            log.warn("获取IP地址失败", e);
        }

        operationLogMapper.insert(operationLog);
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
