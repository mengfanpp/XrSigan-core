package com.appsbj.sigan.web.interceptor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * XrSigan Core 内置排除路径：静态资源、登录页、错误页等。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
@Order(0)
public class CoreInterceptorExcludePathContributor implements InterceptorExcludePathContributor {

    @Value("${app.admin.base-path:/console}")
    private String adminBasePath;

    @Override
    public Collection<String> excludePathPatterns() {
        List<String> patterns = new ArrayList<>();
        patterns.add("/css/**");
        patterns.add("/js/**");
        patterns.add("/fonts/**");
        patterns.add("/images/**");
        patterns.add("/files/**");
        patterns.add("/favicon.ico");
        patterns.add(adminBasePath + "/login");
        patterns.add(adminBasePath + "/logout");
        patterns.add(adminBasePath + "/forgot-password/**");
        patterns.add("/error");
        return patterns;
    }
}
