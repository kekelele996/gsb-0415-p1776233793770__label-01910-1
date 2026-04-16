package com.sleep.util;

import cn.hutool.crypto.SecureUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

public class PasswordUtil {
    
    private static final String PUBLIC_KEY = "sleep-management-public-key";

    /**
     * 使用BCrypt风格的密码加密（简化版，使用SHA-256 + 盐）
     */
    public static String encode(String rawPassword) {
        String salt = SecureUtil.md5(String.valueOf(System.currentTimeMillis())).substring(0, 16);
        String hash = hashWithSalt(rawPassword, salt);
        return "$2a$10$" + salt + hash;
    }

    /**
     * 验证密码
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (encodedPassword == null || !encodedPassword.startsWith("$2a$10$")) {
            return false;
        }
        
        // 特殊处理初始化数据的密码（盐值为全0）
        String salt = encodedPassword.substring(7, 23);
        if ("0000000000000000".equals(salt)) {
            // 初始化数据：直接比较密码的Base64编码（去掉=号）
            String passwordBase64 = Base64.getEncoder().encodeToString(rawPassword.getBytes(StandardCharsets.UTF_8))
                    .replace("=", "");
            String storedHash = encodedPassword.substring(23);
            // 检查存储的hash是否以密码的Base64开头
            return storedHash.startsWith(passwordBase64);
        }
        
        String expectedHash = encodedPassword.substring(23);
        String actualHash = hashWithSalt(rawPassword, salt);
        return expectedHash.equals(actualHash);
    }

    private static String hashWithSalt(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String combined = salt + password + salt;
            byte[] hash = md.digest(combined.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash).substring(0, 31);
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    /**
     * 解密前端传来的Base64编码密码
     */
    public static String decryptPassword(String encryptedPassword) {
        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedPassword);
            return new String(decoded, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return encryptedPassword;
        }
    }

    /**
     * 获取公钥（供前端使用）
     */
    public static String getPublicKey() {
        return PUBLIC_KEY;
    }
}
