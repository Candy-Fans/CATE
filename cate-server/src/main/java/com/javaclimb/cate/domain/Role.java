package com.javaclimb.cate.domain;

import java.io.Serializable;
import java.util.Date;

/**
 * 角色
 */
public class Role implements Serializable {
    /*主键*/
    private Integer id;
    /*角色标识，如 super/operator/viewer*/
    private String roleKey;
    /*角色名称*/
    private String roleName;
    /*状态：0正常 1停用*/
    private Integer status;
    /*备注*/
    private String remark;
    /*创建时间*/
    private Date createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRoleKey() {
        return roleKey;
    }

    public void setRoleKey(String roleKey) {
        this.roleKey = roleKey;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}