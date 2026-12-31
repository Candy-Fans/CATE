package com.javaclimb.cate.service;

import com.javaclimb.cate.domain.Role;

import java.util.List;

/**
 * 角色service接口
 */
public interface RoleService {

    List<Role> list();

    Role getById(Integer id);

    /**
     * 新增角色，role_key 不可重复
     */
    boolean save(Role role);

    boolean update(Role role);

    /**
     * 删除角色；超级管理员角色、已绑定管理员的角色不允许删除
     */
    boolean delete(Integer id);

    /**
     * 某用户的角色标识
     */
    List<String> roleKeysOfUser(Integer userId);

    List<Integer> menuIdsOfRole(Integer roleId);

    /**
     * 重写角色与菜单的关联
     */
    boolean assignMenus(Integer roleId, List<Integer> menuIds);
}