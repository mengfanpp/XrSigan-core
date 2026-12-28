package com.appsbj.sigan.security.session;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * 登出时清除活跃会话记录
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class SingleSessionLogoutListener {

    @Autowired
    private SingleSessionService singleSessionService;

    @EventListener
    public void onLogoutSuccess(LogoutSuccessEvent event) {
        if (event.getAuthentication() != null) {
            singleSessionService.clearSession(event.getAuthentication().getName(), SingleSessionChannel.WEB);
        }
    }
}
