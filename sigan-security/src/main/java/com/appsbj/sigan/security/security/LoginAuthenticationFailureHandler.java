package com.appsbj.sigan.security.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 登录失败处理器：记录失败次数，并在账户锁定时返回明确提示
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class LoginAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Autowired
    private LoginProtectionService loginProtectionService;

    @Value("${app.security.admin-base-path:/console}")
    private String adminBasePath;

    public LoginAuthenticationFailureHandler() {
        setAllowSessionCreation(false);
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String loginPath = adminBasePath + "/login";
        setDefaultFailureUrl(loginPath + "?error=true");

        if (exception instanceof DisabledException) {
            getRedirectStrategy().sendRedirect(request, response, loginPath + "?error=true&disabled=true");
            return;
        }

        String username = request.getParameter("username");
        if (username != null && !username.isBlank()) {
            loginProtectionService.recordLoginFailure(LoginProtectionChannel.WEB, username);
            if (loginProtectionService.isAccountLocked(LoginProtectionChannel.WEB, username)) {
                getRedirectStrategy().sendRedirect(request, response, loginPath + "?error=true&locked=true");
                return;
            }
        }

        super.onAuthenticationFailure(request, response, exception);
    }
}
