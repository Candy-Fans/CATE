package com.javaclimb.cate.service.impl;

import com.javaclimb.cate.dao.MenuMapper;
import com.javaclimb.cate.dao.RoleMapper;
import com.javaclimb.cate.domain.Menu;
import com.javaclimb.cate.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 菜单service实现类
 */
@Service
public class MenuServiceImpl implements MenuService {

    private static final String SUPER_ROLE_KEY = "super";

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public List<Menu> listTree() {
        return buildTree(menuMapper.selectAll());
    }

    @Override
    public List<Menu> navTreeOfUser(Integer userId) {
        List<Menu> menus;
        if (isSuper(userId)) {
            menus = new ArrayList<>();
            for (Menu menu : menuMapper.selectAll()) {
                if ("M".equals(menu.getMenuType()) || "C".equals(menu.getMenuType())) {
                    if (menu.getStatus() != null && menu.getStatus() == 0
                            && menu.getVisible() != null && menu.getVisible() == 0) {
                        menus.add(menu);
                    }
                }
            }
        } else {
            menus = menuMapper.selectNavByUserId(userId);
        }
        return buildTree(menus);
    }

    @Override
    public List<String> permsOfUser(Integer userId) {
        if (isSuper(userId)) {
            return Collections.singletonList("*");
        }
        Set<String> perms = new LinkedHashSet<>();
        for (Menu menu : menuMapper.selectAllByUserId(userId)) {
            String perm = menu.getPerms();
            if (perm != null) {
                for (String item : perm.split(",")) {
                    if (!item.trim().isEmpty()) {
                        perms.add(item.trim());
                    }
                }
            }
        }
        return new ArrayList<>(perms);
    }

    @Override
    public Menu getById(Integer id) {
        return menuMapper.selectById(id);
    }

    @Override
    public boolean save(Menu menu) {
        normalize(menu);
        return menuMapper.insert(menu) > 0;
    }

    @Override
    public boolean update(Menu menu) {
        if (menu.getId() == null || menuMapper.selectById(menu.getId()) == null) {
            throw new IllegalArgumentException("菜单不存在");
        }
        if (menu.getId().equals(menu.getParentId())) {
            throw new IllegalArgumentException("上级菜单不能是自己");
        }
        normalize(menu);
        return menuMapper.update(menu) > 0;
    }

    @Override
    public boolean delete(Integer id) {
        if (menuMapper.selectById(id) == null) {
            throw new IllegalArgumentException("菜单不存在");
        }
        if (menuMapper.countChildren(id) > 0) {
            throw new IllegalArgumentException("存在子菜单，请先删除子菜单");
        }
        return menuMapper.delete(id) > 0;
    }

    private boolean isSuper(Integer userId) {
        return roleMapper.selectRoleKeysByUserId(userId).contains(SUPER_ROLE_KEY);
    }

    private void normalize(Menu menu) {
        if (menu.getName() == null || menu.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("菜单名称不能为空");
        }
        menu.setName(menu.getName().trim());
        menu.setParentId(menu.getParentId() == null ? 0 : menu.getParentId());
        String type = menu.getMenuType() == null ? "C" : menu.getMenuType().trim().toUpperCase();
        if (!"M".equals(type) && !"C".equals(type) && !"F".equals(type)) {
            throw new IllegalArgumentException("菜单类型只能是 M/C/F");
        }
        menu.setMenuType(type);
        menu.setPath(menu.getPath() == null ? "" : menu.getPath().trim());
        menu.setComponent(menu.getComponent() == null ? "" : menu.getComponent().trim());
        menu.setIcon(menu.getIcon() == null ? "" : menu.getIcon().trim());
        menu.setPerms(menu.getPerms() == null ? "" : menu.getPerms().trim());
        menu.setOrderNum(menu.getOrderNum() == null ? 0 : menu.getOrderNum());
        menu.setVisible(menu.getVisible() == null ? 0 : menu.getVisible());
        menu.setStatus(menu.getStatus() == null ? 0 : menu.getStatus());
    }

    /**
     * 按 parent_id 拼树，同级按 order_num 排序
     */
    private List<Menu> buildTree(List<Menu> menus) {
        List<Menu> roots = new ArrayList<>();
        for (Menu menu : menus) {
            menu.setChildren(new ArrayList<>());
        }
        for (Menu menu : menus) {
            Integer parentId = menu.getParentId() == null ? 0 : menu.getParentId();
            Menu parent = null;
            for (Menu candidate : menus) {
                if (candidate.getId().equals(parentId)) {
                    parent = candidate;
                    break;
                }
            }
            if (parent == null) {
                roots.add(menu);
            } else {
                parent.getChildren().add(menu);
            }
        }
        sort(roots);
        return roots;
    }

    private void sort(List<Menu> list) {
        list.sort((a, b) -> {
            int orderA = a.getOrderNum() == null ? 0 : a.getOrderNum();
            int orderB = b.getOrderNum() == null ? 0 : b.getOrderNum();
            if (orderA != orderB) {
                return Integer.compare(orderA, orderB);
            }
            return Integer.compare(a.getId(), b.getId());
        });
        for (Menu menu : list) {
            if (menu.getChildren() != null) {
                sort(menu.getChildren());
            }
        }
    }
}