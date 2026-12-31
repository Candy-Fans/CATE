package com.javaclimb.cate.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.util.SaResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 统一异常出口，避免把堆栈细节暴露给前端。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 未登录或 token 失效
     */
    @ExceptionHandler(NotLoginException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public SaResult handleNotLogin(NotLoginException e) {
        return SaResult.error("请先登录").setCode(401);
    }

    /**
     * 已登录但无权限
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public SaResult handleForbidden(ForbiddenException e) {
        return SaResult.error(e.getMessage()).setCode(403);
    }

    /**
     * 已登录但没有该操作的权限
     */
    @ExceptionHandler(NotPermissionException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public SaResult handleNotPermission(NotPermissionException e) {
        return SaResult.error("没有操作权限").setCode(403);
    }

    /**
     * 参数不合法（含上传校验失败）
     */
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public SaResult handleParameterError(Exception e) {
        return SaResult.error("请求参数缺失或格式不正确").setCode(400);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public SaResult handleBadRequest(IllegalArgumentException e) {
        return SaResult.error(e.getMessage()).setCode(400);
    }

    /**
     * 请求方法不匹配，例如用 GET 调删除接口
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public SaResult handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        return SaResult.error("请求方式不支持").setCode(405);
    }

    /**
     * 唯一索引冲突，例如用户名重复
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public SaResult handleDuplicate(DuplicateKeyException e) {
        return SaResult.error("账号或其他唯一标识已存在").setCode(400);
    }

    @ExceptionHandler(Exception.class)
    public SaResult handleOther(Exception e) {
        log.error("未处理的异常", e);
        return SaResult.error("服务器开小差了").setCode(500);
    }
}