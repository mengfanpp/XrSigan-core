package com.appsbj.sigan.web.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 根路径重定向控制器。
 * 当 {@code app.portal.serves-home=true} 时由门户直接承接 {@code /}，本控制器不加载。
 * 否则优先使用 {@code app.home.redirect}；未配置时跳转到管理端首页。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@ConditionalOnProperty(prefix = "app.portal", name = "serves-home", havingValue = "false", matchIfMissing = true)
@Controller
@RequestMapping("/")
public class RootRedirectController {

    @Value("${app.home.redirect:}")
    private String homeRedirect;

    @Value("${app.admin.base-path:/console}")
    private String adminBasePath;

    @GetMapping
    public String redirectToHome() {
        if (homeRedirect != null && !homeRedirect.isBlank()) {
            String target = homeRedirect.trim();
            if (target.startsWith("http://") || target.startsWith("https://") || target.startsWith("/")) {
                return "redirect:" + target;
            }
            return "redirect:/" + target;
        }
        return "redirect:" + adminBasePath + "/";
    }
}
