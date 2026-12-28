package com.appsbj.starter.security.password;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 密码加密工具类
 * 支持SHA-256前端加密 + BCrypt后端存储的双重加密方案
 * 
 * 工作流程：
 * 1. 前端使用SHA-256加密密码后传输
 * 2. 后端识别SHA-256格式（64位十六进制字符串）
 * 3. 存储时：如果密码是SHA-256格式，先用SHA-256加密，再用BCrypt加密存储
 * 4. 验证时：前端传SHA-256密码，后端先用SHA-256加密，再用BCrypt验证
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class EnhancedPasswordEncoder implements PasswordEncoder {
    
    private static final Logger logger = LoggerFactory.getLogger(EnhancedPasswordEncoder.class);
    
    private final BCryptPasswordEncoder bcryptEncoder;
    
    public EnhancedPasswordEncoder() {
        this.bcryptEncoder = new BCryptPasswordEncoder();
    }
    
    public EnhancedPasswordEncoder(int strength) {
        this.bcryptEncoder = new BCryptPasswordEncoder(strength);
    }
    
    /**
     * 检查字符串是否为SHA-256格式（64位十六进制字符串）
     * 
     * @param str 要检查的字符串
     * @return 是否为SHA-256格式
     */
    public static boolean isSha256Hash(String str) {
        if (str == null || str.length() != 64) {
            return false;
        }
        return str.matches("^[a-f0-9]{64}$");
    }
    
    /**
     * 使用SHA-256算法加密字符串
     * 
     * @param input 要加密的字符串
     * @return SHA-256加密后的十六进制字符串（64位）
     */
    public static String sha256(String input) {
        if (input == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            
            // 转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("SHA-256算法不可用", e);
            throw new RuntimeException("SHA-256算法不可用", e);
        }
    }
    
    /**
     * 加密密码
     * 如果密码已经是SHA-256格式，直接使用BCrypt加密
     * 如果密码是明文，先用SHA-256加密，再用BCrypt加密
     * 
     * @param rawPassword 原始密码（可能是明文或SHA-256加密后的字符串）
     * @return BCrypt加密后的密码
     */
    @Override
    public String encode(CharSequence rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        
        String password = rawPassword.toString();
        
        // 如果密码已经是BCrypt格式，直接返回
        if (password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$")) {
            return password;
        }
        
        // 如果密码是SHA-256格式（64位十六进制），直接用BCrypt加密
        // 如果密码是明文，先用SHA-256加密，再用BCrypt加密
        String passwordToEncode;
        if (isSha256Hash(password)) {
            // 已经是SHA-256格式，直接用BCrypt加密
            passwordToEncode = password;
        } else {
            // 明文密码，先用SHA-256加密
            passwordToEncode = sha256(password);
        }
        
        // 使用BCrypt加密
        return bcryptEncoder.encode(passwordToEncode);
    }
    
    /**
     * 验证密码
     * 前端传的是SHA-256加密后的密码，需要先用SHA-256加密，再用BCrypt验证
     * 
     * @param rawPassword 原始密码（前端传的SHA-256加密后的密码）
     * @param encodedPassword 数据库中存储的BCrypt加密后的密码
     * @return 是否匹配
     */
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        
        String password = rawPassword.toString();

        // 如果前端传的密码是SHA-256格式（64位十六进制），直接用BCrypt验证
        // 如果前端传的密码是明文，先用SHA-256加密，再用BCrypt验证
        String passwordToVerify;
        if (isSha256Hash(password)) {
            // 已经是SHA-256格式，直接用BCrypt验证
            passwordToVerify = password;
        } else {
            // 明文密码，先用SHA-256加密
            passwordToVerify = sha256(password);
        }
        
        // 使用BCrypt验证
        return bcryptEncoder.matches(passwordToVerify, encodedPassword);
    }
    
    /**
     * 升级密码编码（如果需要）
     * 
     * @param encodedPassword 已编码的密码
     * @return 是否需要升级
     */
    @Override
    public boolean upgradeEncoding(String encodedPassword) {
        return bcryptEncoder.upgradeEncoding(encodedPassword);
    }
}
