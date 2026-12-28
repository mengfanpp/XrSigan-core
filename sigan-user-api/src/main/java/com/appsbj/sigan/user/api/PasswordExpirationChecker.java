package com.appsbj.sigan.user.api;

/**
 * 密码过期检查接口。
 * 供安全模块在不依赖用户实现模块的情况下判断当前账号是否必须改密。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface PasswordExpirationChecker {

    /**
     * 判断指定用户的密码是否已过期。
     *
     * @param username 用户名
     * @return true 表示已过期，需要强制修改密码
     */
    boolean isPasswordExpired(String username);
}
