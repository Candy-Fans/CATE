package com.javaclimb.cate.controller;

import cn.dev33.satoken.util.SaResult;
import com.javaclimb.cate.domain.Consumer;
import com.javaclimb.cate.service.ConsumerService;
import com.javaclimb.cate.service.MenuService;
import com.javaclimb.cate.service.RoleService;
import com.javaclimb.cate.utils.AuthUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class AuthController {
    private final ConsumerService users;
    private final RoleService roles;
    private final MenuService menus;

    public AuthController(ConsumerService users, RoleService roles, MenuService menus) {
        this.users = users;
        this.roles = roles;
        this.menus = menus;
    }

    @GetMapping("/auth/me")
    public SaResult me() {
        Integer id = AuthUtil.userId();
        Consumer account = users.selectByPrimaryKey(id);
        Map<String, Object> user = new HashMap<>();
        user.put("id", id);
        user.put("username", account.getUsername());
        user.put("nickname", account.getNickname());
        user.put("createTime", account.getCreateTime());
        user.put("avatar", account.getAvatar());
        List<String> permissions = menus.permsOfUser(id);
        boolean canAccess = permissions.contains("*") || permissions.contains(AuthUtil.ADMIN_ACCESS);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("roles", roles.roleKeysOfUser(id));
        data.put("permissions", permissions);
        data.put("canAccessAdmin", canAccess);
        data.put("menus", canAccess ? menus.navTreeOfUser(id) : Collections.emptyList());
        return SaResult.data(data);
    }
}
