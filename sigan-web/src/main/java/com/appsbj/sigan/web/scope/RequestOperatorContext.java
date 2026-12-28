package com.appsbj.sigan.web.scope;

import com.appsbj.sigan.security.api.scope.OperatorScope;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

/**
 * 当前 HTTP 请求绑定的 {@link OperatorScope}（由 {@link OperatorScopeInterceptor} 写入）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class RequestOperatorContext {

    public static final String REQUEST_ATTRIBUTE = "com.appsbj.sigan.operatorScope";

    private RequestOperatorContext() {
    }

    public static void set(HttpServletRequest request, OperatorScope scope) {
        if (request != null && scope != null) {
            request.setAttribute(REQUEST_ATTRIBUTE, scope);
        }
    }

    public static Optional<OperatorScope> get(HttpServletRequest request) {
        if (request == null) {
            return Optional.empty();
        }
        Object value = request.getAttribute(REQUEST_ATTRIBUTE);
        if (value instanceof OperatorScope scope) {
            return Optional.of(scope);
        }
        return Optional.empty();
    }

    public static OperatorScope require(HttpServletRequest request) {
        return get(request).orElseThrow(() ->
                new IllegalStateException("当前请求未绑定 OperatorScope，请确认已启用 OperatorScopeInterceptor"));
    }
}
