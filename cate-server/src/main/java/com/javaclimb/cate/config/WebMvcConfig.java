package com.javaclimb.cate.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

/**
 * 跨域配置：只放行本地开发端口的白名单，不再使用 "*"。
 */
@Configuration
public class WebMvcConfig extends WebMvcConfigurerAdapter {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:8081", "http://127.0.0.1:8081",
                        "http://localhost:8090", "http://127.0.0.1:8090",
                        "http://localhost:8080", "http://127.0.0.1:8080"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                // 登录成功后通过该响应头把 token 交给前端
                .exposedHeaders("satoken")
                .allowCredentials(true)
                .maxAge(3600);
    }
}