package com.appsbj.starter.base.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 通用基础控制器
 * 提供跨端共享的基础能力（日志、消息、当前用户等）
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public abstract class BaseController {

    protected final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 添加页面标题和描述到模型
     */
    protected void addPageInfo(Model model, String pageTitle, String pageDescription) {
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("pageDescription", pageDescription);
    }

    /**
     * 添加成功消息到重定向属性
     */
    protected void addSuccessMessage(RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute("successMessage", message);
    }

    /**
     * 添加错误消息到重定向属性
     */
    protected void addErrorMessage(RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute("errorMessage", message);
    }

    /**
     * 记录操作日志
     */
    protected void logOperation(String operation, String details) {
        logger.info("{} - {}", operation, details);
    }

    /**
     * 记录错误日志
     */
    protected void logError(String operation, String error, Throwable throwable) {
        logger.error("{} - {}: {}", operation, error, throwable.getMessage(), throwable);
    }

    /**
     * 记录调试日志
     */
    protected void logDebug(String message, Object... args) {
        logger.debug(message, args);
    }

    /**
     * 获取当前登录用户的用户名
     */
    protected String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }

    /**
     * 添加当前用户信息到模型
     */
    protected void addCurrentUserInfo(Model model) {
        String username = getCurrentUsername();
        if (username != null) {
            model.addAttribute("currentUsername", username);
        }
    }
}
