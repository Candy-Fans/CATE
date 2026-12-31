package com.javaclimb.cate.config;

import com.javaclimb.cate.dao.ConsumerMapper;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import com.javaclimb.cate.utils.AuthUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 鉴权拦截：默认全部接口要求登录，只有浏览类只读接口与登录/注册接口公开。
 * 管理端接口额外要求管理员身份。
 */
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    private final ConsumerMapper users;

    public SaTokenConfigure(ConsumerMapper users) {
        this.users = users;
    }

    /**
     * 公开接口（只读浏览、登录、注册、验证码）。新增接口若需要免登录，必须显式加到这里。
     */
    private static final String[] PUBLIC_PATHS = {
            "/consumer/login",
            "/consumer/add",
            "/consumer/captcha",
            "/consumer/publicInfo",

            "/foodWindow/allFoodWindow",
            "/foodWindow/foodWindowOfCanteen",
            "/foodWindow/foodWindowOfName",
            "/foodWindow/selectByPrimaryKey",

            "/food/foodWindow/detail",
            "/food/detail",
            "/food/likeFoodOfName",
            "/food/foodOfFoodName",
            "/food/addNums",
            "/food/topFood",
            "/food/randomFood",

            "/foodList/allFoodList",
            "/foodList/likeTitle",
            "/foodList/likeStyle",
            "/foodList/foodListOfTitle",
            "/foodList/selectByPrimaryKey",

            "/listFood/detail",

            "/comment/commentOfFoodId",
            "/comment/commentOfFoodListId",
            "/comment/commentOfFoodWindowId",
            "/comment/selectByPrimaryKey",

            "/scoreOfFood",
            "/scoreOfFoodList",
            "/scoreOfFoodWindow"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 跨域预检请求不带 token，必须放行，否则浏览器会拦掉所有带 satoken 头的请求
            if ("OPTIONS".equalsIgnoreCase(SaHolder.getRequest().getMethod())) {
                return;
            }
            StpUtil.checkLogin();
            if (!Integer.valueOf(0).equals(users.selectStatus(AuthUtil.userId()))) {
                StpUtil.logout();
                StpUtil.checkLogin();
            }
        })).addPathPatterns("/**")
                .excludePathPatterns(PUBLIC_PATHS)
                .excludePathPatterns("/img/**", "/mv/**", "/avatorImages/**", "/error", "/favicon.ico");

        registry.addInterceptor(new SaInterceptor(handle -> {
            if (!"OPTIONS".equalsIgnoreCase(SaHolder.getRequest().getMethod())) AuthUtil.requireAdmin();
        })).addPathPatterns("/admin/**");
    }
}
