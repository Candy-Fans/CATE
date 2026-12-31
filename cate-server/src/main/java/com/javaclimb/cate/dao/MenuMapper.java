package com.javaclimb.cate.dao;

import com.javaclimb.cate.domain.Menu;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 菜单Dao
 */
@Repository
public interface MenuMapper {
    List<Menu> selectAll();

    Menu selectById(@Param("id") Integer id);

    int insert(Menu menu);

    int update(Menu menu);

    int delete(@Param("id") Integer id);

    /**
     * 某用户可用的菜单（不含按钮）
     */
    List<Menu> selectNavByUserId(@Param("userId") Integer userId);

    /**
     * 某用户的全部菜单（含按钮），用于收集权限标识
     */
    List<Menu> selectAllByUserId(@Param("userId") Integer userId);

    /**
     * 子菜单数量，删除前校验
     */
    int countChildren(@Param("id") Integer id);

    int countRoleMenu(@Param("id") Integer id);
}