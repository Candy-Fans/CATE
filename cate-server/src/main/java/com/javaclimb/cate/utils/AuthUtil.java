package com.javaclimb.cate.utils;

import cn.dev33.satoken.stp.StpUtil;
import com.javaclimb.cate.exception.ForbiddenException;

/** 登录身份统一为 user:{id}，后台访问资格由数据库权限决定。 */
public final class AuthUtil {
    public static final String USER_PREFIX = "user:";
    public static final String ADMIN_ACCESS = "admin:access";

    private AuthUtil() {}

    public static Integer userIdOf(Object loginId) {
        String id = String.valueOf(loginId);
        if (!id.startsWith(USER_PREFIX)) return null;
        try {
            return Integer.valueOf(id.substring(USER_PREFIX.length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer userId() {
        return userIdOf(StpUtil.getLoginIdDefaultNull());
    }

    public static void requireLogin() {
        StpUtil.checkLogin();
    }

    public static void requireAdmin() {
        requireLogin();
        StpUtil.checkPermission(ADMIN_ACCESS);
    }

    public static void requirePerm(String permission) {
        requireLogin();
        StpUtil.checkPermissionAnd(ADMIN_ACCESS, permission);
    }

    /** 账号管理操作不能作用于当前登录人，即使还有其他超级管理员。 */
    public static void requireOtherUser(Integer targetId, String permission) {
        requirePerm(permission);
        if (targetId.equals(userId())) {
            throw new ForbiddenException("不能修改本人的身份、停用或删除本人账号");
        }
    }

    public static void requireSelf(Integer ownerId) {
        requireSelfOrPerm(ownerId, null);
    }

    public static void requireSelfOrPerm(Integer ownerId, String permission) {
        requireLogin();
        if (ownerId != null && ownerId.equals(userId())) return;
        if (permission == null) throw new ForbiddenException("只能操作自己的数据");
        requirePerm(permission);
    }
}
