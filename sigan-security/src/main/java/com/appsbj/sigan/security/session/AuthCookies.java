package com.appsbj.sigan.security.session;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.util.StringUtils;

/**
 * 管理端和小程序会话 Cookie。HttpOnly，避免脚本读取访问令牌。
 * 旧客户端仍可通过 Authorization 头传递令牌。
 */
public final class AuthCookies {

    public static final String ACCESS = "xrsigan_access";
    public static final String REFRESH = "xrsigan_refresh";

    private AuthCookies() {
    }

    public static void write(HttpServletRequest request,
                             HttpServletResponse response,
                             String accessToken,
                             String refreshToken,
                             long accessMaxAgeSeconds,
                             long refreshMaxAgeSeconds) {
        add(response, ACCESS, accessToken, accessMaxAgeSeconds, request);
        add(response, REFRESH, refreshToken, refreshMaxAgeSeconds, request);
    }

    public static void clear(HttpServletRequest request, HttpServletResponse response) {
        add(response, ACCESS, "", 0, request);
        add(response, REFRESH, "", 0, request);
    }

    public static String read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName()) && StringUtils.hasText(cookie.getValue())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private static void add(HttpServletResponse response,
                            String name,
                            String value,
                            long maxAgeSeconds,
                            HttpServletRequest request) {
        ResponseCookie cookie = ResponseCookie.from(name, value == null ? "" : value)
                .httpOnly(true)
                .secure(isSecure(request))
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private static boolean isSecure(HttpServletRequest request) {
        if (request.isSecure()) {
            return true;
        }
        String forwarded = request.getHeader("X-Forwarded-Proto");
        return forwarded != null && forwarded.equalsIgnoreCase("https");
    }
}
