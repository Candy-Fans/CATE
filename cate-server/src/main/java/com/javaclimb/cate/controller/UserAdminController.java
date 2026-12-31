package com.javaclimb.cate.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.javaclimb.cate.service.ConsumerService;
import com.javaclimb.cate.utils.AuthUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/user")
public class UserAdminController {
    private final ConsumerService users;

    public UserAdminController(ConsumerService users) {
        this.users = users;
    }

    @GetMapping("/roleIds")
    public SaResult roleIds(@RequestParam("userId") Integer userId) {
        AuthUtil.requirePerm("consumer:role");
        return SaResult.data(users.roleIds(userId));
    }

    @PostMapping("/roles")
    public SaResult assign(@RequestParam("userId") Integer userId,
                           @RequestParam("roleIds") List<Integer> roleIds) {
        AuthUtil.requireOtherUser(userId, "consumer:role");
        users.assignRoles(userId, roleIds);
        return SaResult.ok();
    }

    @PostMapping("/status")
    public SaResult status(@RequestParam("userId") Integer userId, @RequestParam("status") Integer status) {
        AuthUtil.requireOtherUser(userId, "consumer:status");
        users.setStatus(userId, status);
        if (status == 1) StpUtil.logout(AuthUtil.USER_PREFIX + userId);
        return SaResult.ok();
    }
}
