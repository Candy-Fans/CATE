package com.javaclimb.cate.controller;

import cn.dev33.satoken.util.SaResult;
import com.javaclimb.cate.domain.Menu;
import com.javaclimb.cate.service.MenuService;
import com.javaclimb.cate.utils.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 菜单管理
 */
@RestController
@RequestMapping("/admin/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * 当前管理员的侧边栏菜单（登录即可，前端据此渲染）
     */
    @GetMapping("/routers")
    public SaResult routers() {
        return SaResult.data(menuService.navTreeOfUser(AuthUtil.userId()));
    }

    /**
     * 全部菜单（含按钮），菜单管理页与角色授权用
     */
    @GetMapping("/list")
    public SaResult list() {
        AuthUtil.requirePerm("menu:list");
        return SaResult.data(menuService.listTree());
    }

    @PostMapping("/add")
    public SaResult add(Menu menu) {
        AuthUtil.requirePerm("menu:add");
        return SaResult.data(menuService.save(menu));
    }

    @PostMapping("/update")
    public SaResult update(Menu menu) {
        AuthUtil.requirePerm("menu:edit");
        return SaResult.data(menuService.update(menu));
    }

    @PostMapping("/delete")
    public SaResult delete(HttpServletRequest request) {
        AuthUtil.requirePerm("menu:remove");
        String id = request.getParameter("id");
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("参数错误");
        }
        return SaResult.data(menuService.delete(Integer.valueOf(id.trim())));
    }
}