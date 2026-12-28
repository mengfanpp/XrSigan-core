package com.appsbj.sigan.security.api.gate;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 请求门禁。社区版默认放行；企业 overlay 可提供授权实现。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface RequestGate {

    /**
     * @return {@code true} 继续处理请求；{@code false} 表示响应已写出
     */
    boolean allow(HttpServletRequest request, HttpServletResponse response) throws IOException;
}
