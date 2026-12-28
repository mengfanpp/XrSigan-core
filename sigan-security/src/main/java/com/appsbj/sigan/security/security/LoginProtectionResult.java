package com.appsbj.sigan.security.security;

/**
 * 登录防护检查结果
 *
 * @author XrSigan
 * @version 2.0.0
 */
public enum LoginProtectionResult {
    ALLOWED,
    THROTTLED,
    BLOCKED,
    ACCOUNT_LOCKED
}
