package com.javaclimb.cate.utils;

import cn.dev33.satoken.secure.SaSecureUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private static final String KEY = "0123456789abcdef0123456789abcdef";

    private PasswordService passwordService;

    @BeforeEach
    void setUp() {
        CipherBean cipher = new CipherBean();
        cipher.setKey(KEY);
        passwordService = new PasswordService();
        ReflectionTestUtils.setField(passwordService, "cipher", cipher);
    }

    @Test
    void encodeProducesBcryptHash() {
        String hash = passwordService.encode("123456");
        assertTrue(hash.startsWith("$2a$"), "应为 BCrypt 密文，实际: " + hash);
        assertNotEquals("123456", hash);
        assertTrue(passwordService.isBcrypt(hash));
    }

    @Test
    void matchesBcrypt() {
        String hash = passwordService.encode("123456");
        assertTrue(passwordService.matches("123456", hash));
        assertFalse(passwordService.matches("654321", hash));
    }

    @Test
    void matchesLegacyAesCiphertext() {
        String legacy = SaSecureUtil.aesEncrypt(KEY, "123456");
        assertFalse(passwordService.isBcrypt(legacy));
        assertTrue(passwordService.matches("123456", legacy), "历史 AES 密文应能通过校验，便于惰性升级");
        assertFalse(passwordService.matches("654321", legacy));
    }

    @Test
    void rejectsEmptyInput() {
        assertFalse(passwordService.matches(null, "$2a$10$abcdefghijklmnopqrstuv"));
        assertFalse(passwordService.matches("123456", null));
        assertFalse(passwordService.matches("123456", ""));
    }

    @Test
    void rejectsCorruptedLegacyValue() {
        // 不是 BCrypt 也不是合法 AES 密文时，不能因异常放行
        assertFalse(passwordService.matches("123456", "not-a-ciphertext"));
    }
}