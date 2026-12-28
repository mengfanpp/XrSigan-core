package com.appsbj.starter.security.password;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 * 用于生成和验证BCrypt加密的密码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class PasswordUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordUtil.class);
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 加密密码
     * 
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
    
    /**
     * 验证密码
     * 
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    
    /**
     * 生成SQL插入语句
     * 
     * @param username 用户名
     * @param rawPassword 原始密码
     * @param email 邮箱
     * @param realName 真实姓名
     * @return SQL插入语句
     */
    public static String generateInsertSQL(String username, String rawPassword, String email, String realName) {
        String encodedPassword = encode(rawPassword);
        return String.format(
            "INSERT INTO users (username, password, email, real_name, phone, position, status) VALUES ('%s', '%s', '%s', '%s', '13800138000', '系统管理员', 1);",
            username, encodedPassword, email, realName
        );
    }
    
    /**
     * 主方法 - 用于生成密码和SQL语句
     */
    public static void main(String[] args) {
        String password = "aaaaaa";
        String encoded = encode(password);
        
        logger.info("原始密码: {}", password);
        logger.info("加密后密码: {}", encoded);
        logger.info("");
        logger.info("SQL插入语句:");
        logger.info(generateInsertSQL("admin", password, "admin@example.com", "系统管理员"));
        logger.info("");
        logger.info("验证密码: {}", matches(password, encoded));
        
        // 生成SHA-256 + BCrypt双重加密的密码
        logger.info("");
        logger.info("=== SHA-256 + BCrypt 双重加密 ===");
        String sha256Hash = sha256(password);
        logger.info("SHA-256加密后: {}", sha256Hash);
        String finalPassword = encode(sha256Hash);
        logger.info("BCrypt加密后: {}", finalPassword);
        logger.info("");
        logger.info("验证双重加密密码:");
        logger.info("  原始密码 -> SHA-256 -> BCrypt验证: {}", matches(sha256Hash, finalPassword));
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
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            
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
        } catch (java.security.NoSuchAlgorithmException e) {
            logger.error("SHA-256算法不可用", e);
            throw new RuntimeException("SHA-256算法不可用", e);
        }
    }
}
