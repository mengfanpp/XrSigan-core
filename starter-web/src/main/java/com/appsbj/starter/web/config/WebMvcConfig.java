package com.appsbj.starter.web.config;

import com.appsbj.starter.web.interceptor.InterceptorExcludePathContributor;
import com.appsbj.starter.web.interceptor.OperationLogInterceptor;
import com.appsbj.starter.web.scope.OperatorScopeInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Web MVC配置类
 * 注册拦截器等配置
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Autowired(required = false)
    private OperationLogInterceptor operationLogInterceptor;

    @Autowired(required = false)
    private OperatorScopeInterceptor operatorScopeInterceptor;

    @Autowired(required = false)
    private List<InterceptorExcludePathContributor> excludePathContributors = List.of();
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        if (operatorScopeInterceptor != null) {
            registry.addInterceptor(operatorScopeInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(collectExcludePathPatterns())
                    .order(0);
        }
        if (operationLogInterceptor != null) {
            registry.addInterceptor(operationLogInterceptor)
                    .addPathPatterns("/**")
                    .excludePathPatterns(collectExcludePathPatterns())
                    .order(1);
        }
    }

    private String[] collectExcludePathPatterns() {
        Set<String> patterns = new LinkedHashSet<>();
        for (InterceptorExcludePathContributor contributor : excludePathContributors) {
            patterns.addAll(contributor.excludePathPatterns());
        }
        return patterns.toArray(String[]::new);
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 静态资源映射：将 /css, /js, /fonts 映射到 classpath:/static/ 目录
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
        registry.addResourceHandler("/fonts/**")
                .addResourceLocations("classpath:/static/fonts/");
        
        // favicon.ico处理：如果文件不存在，返回空响应，避免404错误
        registry.addResourceHandler("/favicon.ico")
                .addResourceLocations("classpath:/static/")
                .resourceChain(false); // 如果文件不存在，不抛出异常
    }
}
