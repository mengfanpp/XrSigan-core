package com.appsbj.starter.security.security;

/**
 * 登录防护检查结果
 */
public enum LoginProtectionResult {
    ALLOWED,
    THROTTLED,
    BLOCKED,
    ACCOUNT_LOCKED
}
