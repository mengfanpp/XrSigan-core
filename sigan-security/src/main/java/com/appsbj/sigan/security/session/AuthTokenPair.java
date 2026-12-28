package com.appsbj.sigan.security.session;

/**
 * 登录令牌对（Access + Refresh）
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class AuthTokenPair {

    private final String accessToken;
    private final String refreshToken;
    private final String sessionId;

    public AuthTokenPair(String accessToken, String refreshToken, String sessionId) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.sessionId = sessionId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getSessionId() {
        return sessionId;
    }
}
