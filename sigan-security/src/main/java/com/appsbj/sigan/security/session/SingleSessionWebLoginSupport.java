package com.appsbj.sigan.security.session;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

/**
 * Web 表单登录成功后注册单设备会话 sid（在 SuccessHandler 中调用，确保 HttpSession 已就绪）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class SingleSessionWebLoginSupport {

    private static final Logger logger = LoggerFactory.getLogger(SingleSessionWebLoginSupport.class);

    @Autowired(required = false)
    private SingleSessionService singleSessionService;

    /**
     * 在 Web 表单登录成功回调中注册 WEB 渠道 sid。
     */
    public void registerWebSession(HttpServletRequest request, Authentication authentication) {
        if (singleSessionService == null || !singleSessionService.isEnabled()) {
            return;
        }
        if (request == null || authentication == null || !authentication.isAuthenticated()) {
            return;
        }
        if (!(authentication.getDetails() instanceof WebAuthenticationDetails)) {
            return;
        }
        String username = authentication.getName();
        if (username == null || username.isBlank() || "anonymousUser".equals(username)) {
            return;
        }
        HttpSession session = request.getSession(true);
        String sid = singleSessionService.registerSession(username, SingleSessionChannel.WEB);
        if (sid != null) {
            session.setAttribute(SingleSessionService.SESSION_ATTR, sid);
            logger.debug("Web 登录已注册单设备 sid subject={}", username);
        }
    }
}
