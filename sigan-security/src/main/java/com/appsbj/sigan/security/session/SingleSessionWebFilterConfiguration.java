package com.appsbj.sigan.security.session;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * {@link SingleSessionWebFilter} 仅通过 Web {@code SecurityFilterChain} 注册，
 * 禁止 Spring Boot 将其自动挂到全局 Servlet 链（否则会误校验 {@code /api/**} JWT 请求）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Configuration
public class SingleSessionWebFilterConfiguration {

    @Bean
    public FilterRegistrationBean<SingleSessionWebFilter> singleSessionWebFilterRegistration(
            SingleSessionWebFilter filter) {
        FilterRegistrationBean<SingleSessionWebFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
