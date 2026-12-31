package com.javaclimb.cate.exception;

/**
 * 已登录但无权访问该资源（归属不符或角色不符）
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}