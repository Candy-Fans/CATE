package com.javaclimb.cate.controller;

import com.alibaba.fastjson.JSONObject;
import com.javaclimb.cate.domain.FoodWindow;
import com.javaclimb.cate.service.FoodWindowService;
import com.javaclimb.cate.utils.AuthUtil;
import com.javaclimb.cate.utils.Consts;
import com.javaclimb.cate.utils.UploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 窗口控制类
 */
@RestController
@RequestMapping("/foodWindow")
public class FoodWindowController {

    private static final byte EAST = 0;
    private static final byte WEST = 1;

    static byte parseCanteen(String value) {
        if (Byte.toString(EAST).equals(value)) return EAST;
        if (Byte.toString(WEST).equals(value)) return WEST;
        throw new IllegalArgumentException("餐厅编码必须为 0（东餐厅）或 1（西餐厅）");
    }

    @Autowired
    private FoodWindowService foodWindowService;

    /**
     * 添加窗口
     */
    @RequestMapping(value = "/add",method = RequestMethod.POST)
    public Object addFoodWindow(HttpServletRequest request){
        AuthUtil.requirePerm("foodWindow:add");
        JSONObject jsonObject = new JSONObject();
        String name = request.getParameter("name").trim();      //窗口名
        byte canteenCode = parseCanteen(request.getParameter("canteenCode"));
        String pic = request.getParameter("pic").trim();        //头像
        String introduction = request.getParameter("introduction").trim();//简介
        //保存到窗口的对象中
        FoodWindow foodWindow = new FoodWindow();
        foodWindow.setName(name);
        foodWindow.setCanteenCode(canteenCode);
        foodWindow.setPic(pic);
        foodWindow.setIntroduction(introduction);
        boolean flag = foodWindowService.insert(foodWindow);
        if(flag){   //保存成功
            jsonObject.put(Consts.CODE,1);
            jsonObject.put(Consts.MSG,"添加成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE,0);
        jsonObject.put(Consts.MSG,"添加失败");
        return jsonObject;
    }

    /**
     * 修改窗口
     */
    @RequestMapping(value = "/update",method = RequestMethod.POST)
    public Object updateFoodWindow(HttpServletRequest request){
        AuthUtil.requirePerm("foodWindow:edit");
        JSONObject jsonObject = new JSONObject();
        String id = request.getParameter("id").trim();          //主键
        String name = request.getParameter("name").trim();      //姓名
        byte canteenCode = parseCanteen(request.getParameter("canteenCode"));
        String introduction = request.getParameter("introduction").trim();//简介

        //保存到窗口的对象中
        FoodWindow foodWindow = new FoodWindow();
        foodWindow.setId(Integer.parseInt(id));
        foodWindow.setName(name);
        foodWindow.setCanteenCode(canteenCode);
        foodWindow.setIntroduction(introduction);
        boolean flag = foodWindowService.update(foodWindow);
        if(flag){   //保存成功
            jsonObject.put(Consts.CODE,1);
            jsonObject.put(Consts.MSG,"修改成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE,0);
        jsonObject.put(Consts.MSG,"修改失败");
        return jsonObject;
    }


    /**
     * 删除窗口（仅管理员）
     */
    @RequestMapping(value = "/delete",method = RequestMethod.POST)
    public Object deleteFoodWindow(HttpServletRequest request){
        AuthUtil.requirePerm("foodWindow:remove");
        String id = request.getParameter("id").trim();          //主键
        boolean flag = foodWindowService.delete(Integer.parseInt(id));
        return flag;
    }

    /**
     * 根据主键查询整个对象
     */
    @RequestMapping(value = "/selectByPrimaryKey",method = RequestMethod.GET)
    public Object selectByPrimaryKey(HttpServletRequest request){
        String id = request.getParameter("id").trim();          //主键
        return foodWindowService.selectByPrimaryKey(Integer.parseInt(id));
    }

    /**
     * 查询所有窗口
     */
    @RequestMapping(value = "/allFoodWindow",method = RequestMethod.GET)
    public Object allFoodWindow(HttpServletRequest request){

        return foodWindowService.allFoodWindow();
    }

    /**
     * 根据窗口名字模糊查询列表
     */
    @RequestMapping(value = "/foodWindowOfName",method = RequestMethod.GET)
    public Object foodWindowOfName(HttpServletRequest request){
        String name = request.getParameter("name").trim();          //窗口名字
        return foodWindowService.foodWindowOfName("%"+name+"%");
    }

    /**
     * 根据所属餐厅查询
     */
    @RequestMapping(value = "/foodWindowOfCanteen",method = RequestMethod.GET)
    public Object foodWindowOfCanteen(HttpServletRequest request){
        byte canteenCode = parseCanteen(request.getParameter("canteenCode"));
        return foodWindowService.foodWindowOfCanteen((int) canteenCode);
    }

    /**
     * 更新窗口图片
     */
    @RequestMapping(value = "/updateFoodWindowPic",method = RequestMethod.POST)
    public Object updateFoodWindowPic(@RequestParam("file") MultipartFile avatorFile, @RequestParam("id")int id) throws IOException {
        AuthUtil.requirePerm("foodWindow:upload");
        JSONObject jsonObject = new JSONObject();
        String storeAvatorPath = UploadUtil.saveImage(avatorFile, "img/foodWindowPic");
        FoodWindow foodWindow = new FoodWindow();
        foodWindow.setId(id);
        foodWindow.setPic(storeAvatorPath);
        boolean flag = foodWindowService.update(foodWindow);
        if(flag){
            jsonObject.put(Consts.CODE,1);
            jsonObject.put(Consts.MSG,"上传成功");
            jsonObject.put("pic",storeAvatorPath);
            return jsonObject;
        }
        jsonObject.put(Consts.CODE,0);
        jsonObject.put(Consts.MSG,"上传失败");
        return jsonObject;
    }
}






















