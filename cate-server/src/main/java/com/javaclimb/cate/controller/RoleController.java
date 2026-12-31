package com.javaclimb.cate.controller;

import cn.dev33.satoken.util.SaResult;
import com.javaclimb.cate.domain.Role;
import com.javaclimb.cate.service.RoleService;
import com.javaclimb.cate.utils.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色管理
 */
@RestController
@RequestMapping("/admin/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping("/list")
    public SaResult list() {
        AuthUtil.requirePerm("role:list");
        return SaResult.data(roleService.list());
    }

    @GetMapping("/get")
    public SaResult get(@RequestParam("id") Integer id) {
        AuthUtil.requirePerm("role:list");
        return SaResult.data(roleService.getById(id));
    }

    /**
     * 角色已勾选的菜单 id，用于授权弹窗回显
     */
    @GetMapping("/menuIds")
    public SaResult menuIds(@RequestParam("roleId") Integer roleId) {
        AuthUtil.requirePerm("role:menu");
        return SaResult.data(roleService.menuIdsOfRole(roleId));
    }

    @PostMapping("/add")
    public SaResult add(Role role) {
        AuthUtil.requirePerm("role:add");
        return SaResult.data(roleService.save(role));
    }

    @PostMapping("/update")
    public SaResult update(Role role) {
        AuthUtil.requirePerm("role:edit");
        return SaResult.data(roleService.update(role));
    }

    @PostMapping("/delete")
    public SaResult delete(HttpServletRequest request) {
        AuthUtil.requirePerm("role:remove");
        String id = request.getParameter("id");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("参数错误");
        }
        return SaResult.data(roleService.delete(Integer.valueOf(id.trim())));
    }

    /**
     * 给角色分配菜单，menuIds 用逗号分隔
     */
    @PostMapping("/menu")
    public SaResult assignMenus(HttpServletRequest request) {
        AuthUtil.requirePerm("role:menu");
        String roleId = request.getParameter("roleId");
        if (roleId == null || roleId.trim().isEmpty()) {
            throw new IllegalArgumentException("参数错误");
        }
        List<Integer> menuIds = new ArrayList<>();
        String raw = request.getParameter("menuIds");
        if (raw != null) {
            for (String item : raw.split(",")) {
                String value = item.trim();
                if (!value.isEmpty()) {
                    menuIds.add(Integer.valueOf(value));
                }
            }
        }
        return SaResult.data(roleService.assignMenus(Integer.valueOf(roleId.trim()), menuIds));
    }
}