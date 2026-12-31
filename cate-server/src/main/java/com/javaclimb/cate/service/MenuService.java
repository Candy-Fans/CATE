package com.javaclimb.cate.service;

import com.javaclimb.cate.domain.Menu;

import java.util.List;

/**
 * 菜单service接口
 */
public interface MenuService {

    /**
     * 全部菜单（含按钮），树形
     */
    List<Menu> listTree();

    /**
     * 某用户的侧边栏菜单树（只含目录与菜单）
     */
    List<Menu> navTreeOfUser(Integer userId);

    /**
     * 某用户的权限标识集合
     */
    List<String> permsOfUser(Integer userId);

    Menu getById(Integer id);

    boolean save(Menu menu);

    boolean update(Menu menu);

    boolean delete(Integer id);
}