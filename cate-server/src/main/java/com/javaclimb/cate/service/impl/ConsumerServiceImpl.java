package com.javaclimb.cate.service.impl;

import com.javaclimb.cate.dao.ConsumerMapper;
import com.javaclimb.cate.dao.RoleMapper;
import com.javaclimb.cate.domain.Consumer;
import com.javaclimb.cate.domain.Role;
import com.javaclimb.cate.service.ConsumerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 统一账号与角色管理
 */
@Service
public class ConsumerServiceImpl implements ConsumerService {

    @Autowired
    private ConsumerMapper consumerMapper;
    @Autowired
    private RoleMapper roleMapper;

    /**
     * 增加
     *
     * @param consumer
     */
    @Override
    @Transactional
    public boolean insert(Consumer consumer) {
        // 不使用登录账号作为默认公开昵称，昵称可重复。
        consumer.setNickname("美食用户" + ThreadLocalRandom.current().nextInt(100000, 1000000));
        if (consumerMapper.insert(consumer) != 1) return false;
        roleMapper.insertUserRoles(consumer.getId(), Collections.singletonList(baseRoleId()));
        return true;
    }

    private Integer baseRoleId() {
        Role role = roleMapper.selectByKey("user");
        if (role == null || role.getStatus() != 0) throw new IllegalStateException("缺少普通用户角色");
        return role.getId();
    }

    /**
     * 修改
     *
     * @param consumer
     */
    @Override
    public boolean update(Consumer consumer) {
        return consumerMapper.update(consumer) > 0;
    }

    /**
     * 删除
     *
     * @param id
     */
    @Override
    @Transactional
    public boolean delete(Integer id) {
        protectSuperUser(id, null);
        return consumerMapper.delete(id) > 0;
    }

    @Override
    public List<Integer> roleIds(Integer userId) {
        return roleMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    @Transactional
    public void assignRoles(Integer userId, List<Integer> roleIds) {
        // 兼容旧客户端携带基础角色；不能通过空列表隐式降级。
        if (roleIds == null || roleIds.isEmpty() || roleIds.size() > 2 || roleIds.contains(null)) {
            throw new IllegalArgumentException("请选择一个身份");
        }
        protectSuperUser(userId, roleIds);
        Integer baseId = baseRoleId();
        List<Integer> selected = new ArrayList<>(Collections.singletonList(baseId));
        for (Integer roleId : roleIds) {
            if (baseId.equals(roleId)) continue;
            if (selected.size() > 1) throw new IllegalArgumentException("只能选择一个管理身份");
            Role role = roleMapper.selectById(roleId);
            if (role == null || role.getStatus() != 0) throw new IllegalArgumentException("角色不存在或已停用");
            selected.add(roleId);
        }
        roleMapper.deleteUserRoles(userId);
        roleMapper.insertUserRoles(userId, selected);
    }

    @Override
    @Transactional
    public void setStatus(Integer userId, Integer status) {
        if (status == null || (status != 0 && status != 1)) throw new IllegalArgumentException("账号状态不合法");
        if (status == 1) protectSuperUser(userId, null);
        if (consumerMapper.updateStatus(userId, status) == 0) throw new IllegalArgumentException("用户不存在");
    }

    // 在事务的第一次普通读之前锁定 super 行，串行化降级、停用和删除。
    private void protectSuperUser(Integer userId, List<Integer> nextRoles) {
        Integer superId = roleMapper.lockSuperRole();
        Integer status = consumerMapper.selectStatus(userId);
        if (status == null) throw new IllegalArgumentException("用户不存在");
        if (status == 0 && (nextRoles == null || !nextRoles.contains(superId))
                && roleIds(userId).contains(superId) && roleMapper.countOtherActiveSuperUsers(userId) == 0) {
            throw new IllegalArgumentException("至少保留一个有效超级管理员");
        }
    }

    /**
     * 根据主键查询整个对象
     *
     * @param id
     */
    @Override
    public Consumer selectByPrimaryKey(Integer id) {
        return consumerMapper.selectByPrimaryKey(id);
    }

    /**
     * 查询所有用户
     */
    @Override
    public List<Consumer> allConsumer() {
        return consumerMapper.allConsumer();
    }

    /**
     * 查看密码是否正确
     *
     * @param username
     * @param password
     */
    @Override
    public boolean verifyPassword(String username, String password) {
        return consumerMapper.verifyPassword(username, password) > 0;
    }

    /**
     * 根据账号查询
     *
     * @param username
     */
    @Override
    public Consumer getByUsername(String username) {
        return consumerMapper.getByUsername(username);
    }

    /**
     * 使用帐号密码登录
     *
     * @param username : 帐号
     * @param password : 密码
     * @return com.javaclimb.cate.domain.Consumer
     * @since 2023/3/3 13:49
     */
    @Override
    public Consumer getUserWithAccount(String username, String password) {
        return consumerMapper.getUserWithAccount(username, password);
    }

}
