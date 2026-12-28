package com.appsbj.sigan.util.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/**
 * User-Agent 相关工具类
 *
 * <p>提供设备类型判断、User-Agent 脱敏等功能，避免在业务代码中重复实现。</p>
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class UserAgentUtil {

    private static final Logger log = LoggerFactory.getLogger(UserAgentUtil.class);

    private static final String[] MOBILE_KEYWORDS = {
            "mobile", "android", "iphone", "ipad", "ipod",
            "blackberry", "windows phone", "opera mini",
            "iemobile", "palm", "smartphone", "tablet"
    };

    private static final int USER_AGENT_PREVIEW_LENGTH = 32;

    private UserAgentUtil() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * 判断 User-Agent 是否来自移动端
     *
     * @param userAgent 请求头中的 User-Agent 信息
     * @return true 表示移动端，false 表示 PC
     */
    public static boolean isMobileDevice(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return false;
        }
        String lower = userAgent.toLowerCase(Locale.ROOT);
        for (String keyword : MOBILE_KEYWORDS) {
            if (lower.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 对 User-Agent 进行脱敏，避免日志中包含完整的终端信息。
     *
     * @param userAgent 原始 User-Agent
     * @return 脱敏后的字符串（包含安全的前缀、长度和哈希）
     */
    public static String sanitize(String userAgent) {
        if (!StringUtils.hasText(userAgent)) {
            return "null";
        }
        String trimmed = userAgent.trim();
        String preview = trimmed.replaceAll("[\\r\\n\\t]", " ");
        if (preview.length() > USER_AGENT_PREVIEW_LENGTH) {
            preview = preview.substring(0, USER_AGENT_PREVIEW_LENGTH);
        }
        String hash = sha256Hex(trimmed);
        return String.format("%s... (len=%d, sha256=%s)",
                preview,
                trimmed.length(),
                hash.substring(0, Math.min(12, hash.length())));
    }

    private static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            log.warn("当前环境不支持 SHA-256 算法，对 User-Agent 脱敏将回退为hashCode");
            return Integer.toHexString(value.hashCode());
        }
    }
}
