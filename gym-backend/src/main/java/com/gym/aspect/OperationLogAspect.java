package com.gym.aspect;

import com.gym.entity.OperationLog;
import com.gym.mapper.OperationLogMapper;
import com.gym.utils.JwtUtils;
import com.gym.vo.LoginVO;
import com.gym.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class OperationLogAspect {
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Around("@annotation(com.gym.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = point.proceed();
        long time = System.currentTimeMillis() - beginTime;
        
        saveLog(point, result, null);
        return result;
    }
    
    private void saveLog(ProceedingJoinPoint joinPoint, Object result, Exception e) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        OperationLog log = new OperationLog();
        
        com.gym.annotation.OperationLog annotation = method.getAnnotation(com.gym.annotation.OperationLog.class);
        if (annotation != null) {
            log.setOperation(annotation.value());
        }
        
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = signature.getName();
        log.setMethod(className + "." + methodName + "()");
        
        Object[] args = joinPoint.getArgs();
        Map<String, Object> params = new HashMap<>();
        String[] paramNames = signature.getParameterNames();
        if (paramNames != null && args != null) {
            for (int i = 0; i < paramNames.length; i++) {
                if (args[i] != null && !(args[i] instanceof HttpServletRequest) 
                    && !(args[i] instanceof HttpServletResponse) 
                    && !(args[i] instanceof MultipartFile)) {
                    try {
                        params.put(paramNames[i], args[i]);
                    } catch (Exception ex) {
                        params.put(paramNames[i], "无法序列化");
                    }
                }
            }
        }
        
        try {
            log.setParams(objectMapper.writeValueAsString(params));
        } catch (Exception ex) {
            log.setParams("参数序列化失败");
        }
        
        log.setCreateTime(LocalDateTime.now());
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.setIp(getIpAddress(request));
            
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                try {
                    Long userId = jwtUtils.getUserId(token);
                    String username = jwtUtils.getUsername(token);
                    log.setUserId(userId);
                    log.setUsername(username);
                } catch (Exception ex) {
                    log.setUsername("未知用户");
                }
            } else if ("用户登录".equals(annotation.value()) && result instanceof Result) {
                Result<?> r = (Result<?>) result;
                if (r.getData() instanceof LoginVO) {
                    LoginVO loginVO = (LoginVO) r.getData();
                    log.setUserId(loginVO.getId());
                    log.setUsername(loginVO.getUsername());
                }
            } else if ("用户注册".equals(annotation.value()) && result instanceof Result) {
                Result<?> r = (Result<?>) result;
                if (r.getData() instanceof LoginVO) {
                    LoginVO loginVO = (LoginVO) r.getData();
                    log.setUserId(loginVO.getId());
                    log.setUsername(loginVO.getUsername());
                }
            }
        }
        
        if (e != null) {
            log.setStatus(0);
            log.setErrorMsg(e.getMessage());
        } else {
            log.setStatus(1);
        }
        
        operationLogMapper.insert(log);
    }
    
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
