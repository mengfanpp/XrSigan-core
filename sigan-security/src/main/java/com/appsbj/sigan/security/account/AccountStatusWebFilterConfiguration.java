package com.appsbj.sigan.security.account;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * {@link AccountStatusWebFilter} 仅通过 Web {@code SecurityFilterChain} 注册，
 * 禁止 Spring Boot 将其自动挂到全局 Servlet 链。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Configuration
public class AccountStatusWebFilterConfiguration {

    @Bean
    public FilterRegistrationBean<AccountStatusWebFilter> accountStatusWebFilterRegistration(
            AccountStatusWebFilter filter) {
        FilterRegistrationBean<AccountStatusWebFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
