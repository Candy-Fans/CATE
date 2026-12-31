package com.javaclimb.cate.dao;

import com.javaclimb.cate.domain.Role;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 角色Dao
 */
@Repository
public interface RoleMapper {
    List<Role> selectAll();

    Role selectById(@Param("id") Integer id);

    Role selectByKey(@Param("roleKey") String roleKey);

    int insert(Role role);

    int update(Role role);

    int delete(@Param("id") Integer id);

    /**
     * 某用户拥有的角色标识
     */
    List<String> selectRoleKeysByUserId(@Param("userId") Integer userId);

    List<Integer> selectRoleIdsByUserId(@Param("userId") Integer userId);

    /**
     * 某角色已勾选的菜单id
     */
    List<Integer> selectMenuIdsByRoleId(@Param("roleId") Integer roleId);

    int deleteRoleMenus(@Param("roleId") Integer roleId);

    int insertRoleMenus(@Param("roleId") Integer roleId, @Param("menuIds") List<Integer> menuIds);

    /**
     * 重写用户的角色
     */
    int deleteUserRoles(@Param("userId") Integer userId);

    int insertUserRoles(@Param("userId") Integer userId, @Param("roleIds") List<Integer> roleIds);

    // 账号权限变更共用同一把行锁，避免并发移除全部超管。
    Integer lockSuperRole();

    int countOtherActiveSuperUsers(@Param("userId") Integer userId);
}
