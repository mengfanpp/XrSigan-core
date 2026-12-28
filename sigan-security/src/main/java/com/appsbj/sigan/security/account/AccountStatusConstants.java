package com.appsbj.sigan.security.account;

/**
 * 账户状态校验常量：禁用账号在后续请求中强制失效。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class AccountStatusConstants {

    /** 请求属性：账号已被禁用 */
    public static final String DISABLED_ATTRIBUTE = "sigan.auth.accountDisabled";

    /** API 错误码 */
    public static final String DISABLED_ERROR_CODE = "AccountDisabled";

    /** 默认提示文案 */
    public static final String DISABLED_MESSAGE = "账号已被禁用，请联系管理员";

    private AccountStatusConstants() {
    }
}
