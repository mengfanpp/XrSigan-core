package com.appsbj.starter.web.scope;

import com.appsbj.starter.security.api.scope.OperatorScope;
import com.appsbj.starter.user.entity.User;
import org.springframework.security.core.Authentication;

/**
 * 操作者数据范围解析扩展点（对标 {@link com.appsbj.starter.web.menu.MenuPermissionContributor}）。
 * 各业务应用注册 Bean，用 {@code @Order} 控制优先级。
 */
public interface OperatorScopeResolver {

    /** 是否由本解析器处理当前用户 */
    boolean supports(Authentication authentication, User user);

    /** 解析数据范围；仅当 {@link #supports} 为 true 时调用 */
    OperatorScope resolve(Authentication authentication, User user);
}
