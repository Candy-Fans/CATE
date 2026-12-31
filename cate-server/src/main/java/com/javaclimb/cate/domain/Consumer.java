package com.javaclimb.cate.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

/**
 * 统一用户
 */
@Data
public class Consumer {
    /*主键*/
    private Integer id;
    private Integer status;
    private java.util.List<String> roleNames;
    /*账号*/
    private String username;
    /*公开昵称，不作为登录标识*/
    private String nickname;
    /*密码*/
    @JsonIgnore
    private String password;
    /*头像*/
    private String avatar;
    /*创建时间*/
    private Date createTime;
    /*更新时间*/
    private Date updateTime;

}
