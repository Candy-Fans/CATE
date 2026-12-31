package com.javaclimb.cate.service.impl;

import com.javaclimb.cate.dao.RoleMapper;
import com.javaclimb.cate.domain.Role;
import com.javaclimb.cate.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 角色service实现类
 */
@Service
public class RoleServiceImpl implements RoleService {

    private static final String SUPER_ROLE_KEY = "super";

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public List<Role> list() {
        return roleMapper.selectAll();
    }

    @Override
    public Role getById(Integer id) {
        return roleMapper.selectById(id);
    }

    @Override
    public boolean save(Role role) {
        if (role.getRoleKey() == null || role.getRoleKey().trim().isEmpty()) {
            throw new IllegalArgumentException("角色标识不能为空");
        }
        String roleKey = role.getRoleKey().trim();
        if (roleMapper.selectByKey(roleKey) != null) {
            throw new IllegalArgumentException("角色标识已存在");
        }
        role.setRoleKey(roleKey);
        role.setStatus(role.getStatus() == null ? 0 : role.getStatus());
        return roleMapper.insert(role) > 0;
    }

    @Override
    public boolean update(Role role) {
        Role existing = roleMapper.selectById(role.getId());
        if (existing == null) {
            throw new IllegalArgumentException("角色不存在");
        }
        if (SUPER_ROLE_KEY.equals(existing.getRoleKey())
                && role.getRoleKey() != null
                && !SUPER_ROLE_KEY.equals(role.getRoleKey().trim())) {
            throw new IllegalArgumentException("超级管理员角色标识不可修改");
        }
        role.setRoleKey(existing.getRoleKey());
        role.setStatus(role.getStatus() == null ? existing.getStatus() : role.getStatus());
        if (isBuiltIn(existing) && role.getStatus() != 0) {
            throw new IllegalArgumentException("基础角色和超级管理员不能停用");
        }
        return roleMapper.update(role) > 0;
    }

    private boolean isBuiltIn(Role role) {
        return SUPER_ROLE_KEY.equals(role.getRoleKey()) || "user".equals(role.getRoleKey());
    }

    @Override
    public boolean delete(Integer id) {
        Role existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("角色不存在");
        }
        if (isBuiltIn(existing)) {
            throw new IllegalArgumentException("内置角色不可删除");
        }
        return roleMapper.delete(id) > 0;
    }

    @Override
    public List<String> roleKeysOfUser(Integer userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        return roleMapper.selectRoleKeysByUserId(userId);
    }

    @Override
    public List<Integer> menuIdsOfRole(Integer roleId) {
        return roleMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional
    public boolean assignMenus(Integer roleId, List<Integer> menuIds) {
        Role existing = roleMapper.selectById(roleId);
        if (existing == null) {
            throw new IllegalArgumentException("角色不存在");
        }
        if (isBuiltIn(existing)) {
            throw new IllegalArgumentException("禁止向基础用户或超级管理员分配后台菜单");
        }
        roleMapper.deleteRoleMenus(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMapper.insertRoleMenus(roleId, menuIds);
        }
        return true;
    }
}