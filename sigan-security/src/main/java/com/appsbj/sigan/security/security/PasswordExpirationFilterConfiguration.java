package com.appsbj.sigan.security.security;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * {@link PasswordExpirationFilter} 仅通过 API {@code SecurityFilterChain} 注册，
 * 禁止 Spring Boot 将其自动挂到全局 Servlet 链，避免在 JWT 认证之前执行。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Configuration
public class PasswordExpirationFilterConfiguration {

    @Bean
    public FilterRegistrationBean<PasswordExpirationFilter> passwordExpirationFilterRegistration(
            PasswordExpirationFilter filter) {
        FilterRegistrationBean<PasswordExpirationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
