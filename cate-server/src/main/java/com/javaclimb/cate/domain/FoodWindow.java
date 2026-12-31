package com.javaclimb.cate.domain;

import java.io.Serializable;

/**
 * 窗口
 */
public class FoodWindow implements Serializable {
    /*主键*/
    private Integer id;
    /*名字*/
    private String name;
    /*所属餐厅*/
    private Byte canteenCode;
    /*头像*/
    private String pic;
    /*简介*/
    private String introduction;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Byte getCanteenCode() {
        return canteenCode;
    }

    public void setCanteenCode(Byte canteenCode) {
        this.canteenCode = canteenCode;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }
}
