package com.javaclimb.cate.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import com.alibaba.fastjson.JSONObject;
import com.javaclimb.cate.domain.Consumer;
import com.javaclimb.cate.exception.ForbiddenException;
import com.javaclimb.cate.service.ConsumerService;
import com.javaclimb.cate.service.RegistrationCaptchaService;
import com.javaclimb.cate.utils.AuthUtil;
import com.javaclimb.cate.utils.Consts;
import com.javaclimb.cate.utils.PasswordService;
import com.javaclimb.cate.utils.UploadUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;

/**
 * 用户控制类
 */
@RestController
@RequestMapping("/consumer")
@Slf4j
public class ConsumerController {
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private ConsumerService consumerService;
    @Autowired
    private RegistrationCaptchaService registrationCaptchaService;

    // 仅创建时执行，旧账号登录仍走原有的大小写不敏感查询。
    private String newUsername(String raw) {
        if (raw == null || !raw.matches("[A-Za-z][A-Za-z0-9_-]{2,19}")) {
            throw new IllegalArgumentException("登录账号须为 3–20 位，以英文字母开头，仅支持字母、数字、下划线和短横线");
        }
        return raw.toLowerCase(Locale.ROOT);
    }

    private String validateNickname(String name) {
        if (!name.matches("[\\u3400-\\u4dbf\\u4e00-\\u9fffA-Za-z0-9_-]{2,20}")) {
            throw new IllegalArgumentException("昵称须为 2–20 个字符，可用中文、字母、数字、下划线和短横线");
        }
        String compact = name.replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
        if (compact.isEmpty() || compact.matches(".*(官方|管理员|客服|系统通知|系统公告|admin|official).*")) {
            throw new IllegalArgumentException("昵称不能仅含符号或使用官方保留称谓");
        }
        return name;
    }

    @GetMapping("/captcha")
    public Object registrationCaptcha(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        return registrationCaptchaService.create(request.getSession(true));
    }


    /**
     * 添加用户
     */
    @RequestMapping(value = "/add", method = RequestMethod.POST)
    public Object addConsumer(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        if (!registrationCaptchaService.consume(request.getSession(false),
                request.getParameter("captchaId"), request.getParameter("captchaCode"))) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "验证码错误或已过期，请刷新后重试");
            return jsonObject;
        }
        String username = newUsername(request.getParameter("username"));
        String password = request.getParameter("password");
        Consumer consumer1 = consumerService.getByUsername(username);
        if (consumer1 != null) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "登录账号已存在");
            return jsonObject;
        }

        if (password == null || password.isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "密码不能为空");
            return jsonObject;
        }

        Consumer consumer = new Consumer();
        consumer.setUsername(username);
        consumer.setPassword(passwordService.encode(password));
        boolean flag = consumerService.insert(consumer);
        if (flag) {   //保存成功
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "添加成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "添加失败");
        return jsonObject;
    }

    /**
     * 修改用户
     */
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Object updateConsumer(HttpServletRequest request) {
        JSONObject jsonObject = new JSONObject();
        String idStr = request.getParameter("id");
        String nickname = request.getParameter("nickname");
        String passwordFont = request.getParameter("password");

        if (idStr == null || idStr.trim().isEmpty()) {
            jsonObject.put(Consts.CODE, 0);
            jsonObject.put(Consts.MSG, "参数错误");
            return jsonObject;
        }
        Integer id = Integer.parseInt(idStr.trim());
        // 只能修改自己的资料；管理员可代改
        AuthUtil.requireSelfOrPerm(id, "consumer:edit");
        if (request.getParameter("username") != null) {
            throw new IllegalArgumentException("登录账号注册后不可修改");
        }
        if (nickname == null && (passwordFont == null || passwordFont.trim().isEmpty())) {
            throw new IllegalArgumentException("请填写昵称或新密码");
        }

        Consumer consumer = new Consumer();
        consumer.setId(id);
        if (nickname != null) consumer.setNickname(validateNickname(nickname));
        // 密码留空表示不修改，避免把空串写进库
        if (passwordFont != null && !passwordFont.trim().isEmpty()) {
            consumer.setPassword(passwordService.encode(passwordFont));
        }
        boolean flag = consumerService.update(consumer);
        if (flag) {   //保存成功
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "修改成功");
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "修改失败");
        return jsonObject;
    }


    /**
     * 删除用户（仅管理员）
     */
    @RequestMapping(value = "/delete", method = RequestMethod.POST)
    public Object deleteConsumer(@RequestParam("id") Integer userId) {
        AuthUtil.requireOtherUser(userId, "consumer:remove");
        boolean flag = consumerService.delete(userId);
        if (flag) StpUtil.logout(AuthUtil.USER_PREFIX + userId);
        return flag;
    }

    /**
     * 根据主键查询整个对象（本人或管理员）
     */
    @RequestMapping(value = "/selectByPrimaryKey", method = RequestMethod.GET)
    public Object selectByPrimaryKey(HttpServletRequest request) {
        String id = request.getParameter("id").trim();          //主键
        Integer userId = Integer.parseInt(id);
        AuthUtil.requireSelfOrPerm(userId, "consumer:list");
        return consumerService.selectByPrimaryKey(userId);
    }

    /**
     * 公开的昵称头像信息，供评论区展示，不暴露其他账号数据
     */
    @GetMapping("/publicInfo")
    public Object publicInfo(@RequestParam("id") Integer id) {
        Consumer consumer = consumerService.selectByPrimaryKey(id);
        java.util.Map<String, Object> info = new java.util.HashMap<>();
        if (consumer != null) {
            info.put("nickname", consumer.getNickname());
            info.put("avatar", consumer.getAvatar());
        }
        return info;
    }

    /**
     * 查询所有用户（仅管理员）
     */
    @RequestMapping(value = "/allConsumer", method = RequestMethod.GET)
    public Object allConsumer(HttpServletRequest request) {
        AuthUtil.requirePerm("consumer:list");
        return consumerService.allConsumer();
    }

    /**
     * 更新用户图片（本人或管理员）
     */
    @RequestMapping(value = "/updateConsumerPic", method = RequestMethod.POST)
    public Object updateConsumerPic(@RequestParam("file") MultipartFile avatarFile, @RequestParam("id") int id) throws IOException {
        JSONObject jsonObject = new JSONObject();
        AuthUtil.requireSelfOrPerm(id, "consumer:edit");
        String storeAvatarPath = UploadUtil.saveImage(avatarFile, "avatorImages");
        Consumer consumer = new Consumer();
        consumer.setId(id);
        consumer.setAvatar(storeAvatarPath);
        boolean flag = consumerService.update(consumer);
        if (flag) {
            jsonObject.put(Consts.CODE, 1);
            jsonObject.put(Consts.MSG, "上传成功");
            jsonObject.put("avatar", storeAvatarPath);
            return jsonObject;
        }
        jsonObject.put(Consts.CODE, 0);
        jsonObject.put(Consts.MSG, "上传失败");
        return jsonObject;
    }

    /**
     * 用户登录
     */
    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public SaResult login(HttpServletRequest request) {
        StpUtil.logout();
        String username = request.getParameter("username");
        String passwordFont = request.getParameter("password");
        Consumer user = username == null ? null : consumerService.getByUsername(username.trim());
        if (user == null || !passwordService.matches(passwordFont, user.getPassword())) {
            return SaResult.error("登录账号或密码错误").setCode(400);
        }
        if (!Integer.valueOf(0).equals(user.getStatus())) {
            throw new ForbiddenException("账号已停用");
        }
        // 历史 AES 密文在首次成功登录时静默升级为 BCrypt
        if (!passwordService.isBcrypt(user.getPassword())) {
            Consumer upgrade = new Consumer();
            upgrade.setId(user.getId());
            upgrade.setPassword(passwordService.encode(passwordFont));
            consumerService.update(upgrade);
        }
        user.setPassword(null);
        StpUtil.login(AuthUtil.USER_PREFIX + user.getId());
        return SaResult.ok("登录成功").setData(user);
    }

    /**
     * 退出登录
     *
     * @param :
     * @return void
     * @since 2023/3/3 22:44
     */
    @PostMapping("/logout")
    public void logout() {
        System.out.println("===退出登录===");
        StpUtil.logout();
    }
}
