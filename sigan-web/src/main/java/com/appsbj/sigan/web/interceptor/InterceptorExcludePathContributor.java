package com.appsbj.sigan.web.interceptor;

import java.util.Collection;

/**
 * 为操作日志等全局拦截器提供额外的 excludePathPatterns。
 * 各应用模块注册 Bean 即可，无需修改 XrSigan Core。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface InterceptorExcludePathContributor {

    Collection<String> excludePathPatterns();
}
