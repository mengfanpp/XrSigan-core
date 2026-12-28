package com.appsbj.starter.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 字体文件MIME类型过滤器
 * 确保字体文件使用正确的Content-Type响应头，解决浏览器字体解析错误
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
@Order(1)
public class FontMimeTypeFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        
        // 如果请求的是字体文件，设置正确的Content-Type
        if (requestURI != null && requestURI.startsWith("/fonts/")) {
            String lowerURI = requestURI.toLowerCase();
            
            if (lowerURI.endsWith(".woff2")) {
                httpResponse.setContentType("font/woff2");
            } else if (lowerURI.endsWith(".woff")) {
                httpResponse.setContentType("font/woff");
            } else if (lowerURI.endsWith(".ttf")) {
                httpResponse.setContentType("font/ttf");
            } else if (lowerURI.endsWith(".otf")) {
                httpResponse.setContentType("font/otf");
            }
            
            // 设置缓存控制头，提升性能
            httpResponse.setHeader("Cache-Control", "public, max-age=31536000");
        }
        
        chain.doFilter(request, response);
    }
}
