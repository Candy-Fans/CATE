package com.javaclimb.cate.config;

import cn.dev33.satoken.stp.StpInterface;
import com.javaclimb.cate.service.MenuService;
import com.javaclimb.cate.service.RoleService;
import com.javaclimb.cate.utils.AuthUtil;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/** 使用与 /auth/me 相同的数据源，授权变更不必重新登录。 */
@Component
public class StpInterfaceImpl implements StpInterface {
    private final RoleService roles;
    private final MenuService menus;

    public StpInterfaceImpl(RoleService roles, MenuService menus) {
        this.roles = roles;
        this.menus = menus;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        Integer id = AuthUtil.userIdOf(loginId);
        return id == null ? Collections.emptyList() : menus.permsOfUser(id);
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return roles.roleKeysOfUser(AuthUtil.userIdOf(loginId));
    }
}
