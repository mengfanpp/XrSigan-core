package com.appsbj.sigan.security.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * 登录成功事件监听：清除失败记录。
 * Web 单设备 sid 注册见 {@link com.appsbj.sigan.security.session.SingleSessionWebLoginSupport}（SuccessHandler 中调用）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class LoginAuthenticationEventListener {

    @Autowired
    private LoginProtectionService loginProtectionService;

    @EventListener
    public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {
        if (event.getAuthentication() == null) {
            return;
        }
        String username = event.getAuthentication().getName();
        loginProtectionService.clearLoginFailure(username);
    }
}
