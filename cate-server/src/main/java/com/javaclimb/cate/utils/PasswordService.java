package com.javaclimb.cate.utils;

import cn.dev33.satoken.secure.SaSecureUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 密码存储与校验。
 * 新密码一律用 BCrypt 保存；历史数据是 AES 可逆密文，登录成功时惰性升级为 BCrypt。
 */
@Component
public class PasswordService {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Resource
    private CipherBean cipher;

    /**
     * 生成 BCrypt 密文
     */
    public String encode(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    /**
     * 校验明文密码。stored 既可能是 BCrypt，也可能是历史 AES 密文。
     */
    public boolean matches(String rawPassword, String stored) {
        if (rawPassword == null || stored == null || stored.isEmpty()) {
            return false;
        }
        if (isBcrypt(stored)) {
            return ENCODER.matches(rawPassword, stored);
        }
        try {
            String plain = SaSecureUtil.aesDecrypt(cipher.getKey(), stored);
            return rawPassword.equals(plain);
        } catch (Exception e) {
            // 密钥已更换或数据损坏时按校验失败处理，不向外抛出细节
            return false;
        }
    }

    /**
     * 是否为 BCrypt 密文
     */
    public boolean isBcrypt(String stored) {
        return stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"));
    }
}