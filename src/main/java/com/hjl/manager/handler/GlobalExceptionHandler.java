package com.hjl.manager.handler;

import com.hjl.manager.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletRequest;
import java.sql.SQLException;

/**
 * 全局异常处理�? * 捕获所有控制器抛出的异常，返回统一格式的错误响�? */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理全局异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> handleGlobalException(Exception e, HttpServletRequest request) {
        log.error("Global exception occurred: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.serverError("服务开小差~");
    }

    /**
     * 处理参数异常
     */
    @ExceptionHandler({IllegalArgumentException.class, IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<String> handleIllegalArgumentException(Exception e, HttpServletRequest request) {
        log.error("Illegal argument exception occurred: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.badRequest("参数错误: " + e.getMessage());
    }

    /**
     * 处理404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<String> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.error("404 exception occurred: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.error(404, "请求的资源不存在: " + request.getRequestURI());
    }

    /**
     * 处理SQL异常
     */
    @ExceptionHandler(SQLException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> handleSQLException(SQLException e, HttpServletRequest request) {
        log.error("SQL exception occurred: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.serverError("服务开小差~");
    }

    /**
     * 处理认证失败异常
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<String> handleBadCredentialsException(BadCredentialsException e, HttpServletRequest request) {
        log.error("Authentication failed: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.unauthorized("用户名或密码不正确");
    }



    /**
     * 处理权限不足异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<String> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        log.error("Access denied: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.forbidden("权限不足，无法访问该资源");
    }

    /**
     * 处理运行时异�?     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("Runtime exception occurred: {}, URL: {}", e.getMessage(), request.getRequestURL(), e);
        return Result.serverError("服务开小差~");
    }
}


