package com.hjl.manager.aspect;

import com.hjl.manager.annotation.PreAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Aspect
@Component
public class PermissionAspect {

    private static final Logger log = LoggerFactory.getLogger(PermissionAspect.class);

    /**
     * 定义切点，匹配所有带有@PreAuthorize注解的方�?     */
    @Pointcut("@annotation(com.hjl.manager.annotation.PreAuthorize)")
    public void preAuthorizePointcut() {
    }

    /**
     * 环绕通知，处理权限验证逻辑
     */
    @Around("preAuthorizePointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // 获取@PreAuthorize注解
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        if (preAuthorize == null) {
            return joinPoint.proceed();
        }

        // 获取权限编码
        String permissionCode = preAuthorize.value();
        // 获取是否需要登�?        boolean requireLogin = preAuthorize.requireLogin();

        // TODO: 这里需要实现具体的权限验证逻辑
        // 1. 获取当前登录用户
        // 2. 检查用户是否登录（如果requireLogin为true�?        // 3. 检查用户是否有对应的权限（permissionCode�?        // 4. 如果没有权限，抛出异�?
        // 目前暂时直接放行，后续需要完善权限验证逻辑
        log.info("权限验证: {}", permissionCode);
        
        return joinPoint.proceed();
    }

}

