package com.appsbj.starter.security.captcha;

import com.google.code.kaptcha.Producer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpSession;
import java.awt.image.BufferedImage;

/**
 * 验证码服务
 * 使用 Kaptcha 生成图片验证码，完全离线
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
public class CaptchaService {
    
    private static final Logger logger = LoggerFactory.getLogger(CaptchaService.class);
    
    private static final String CAPTCHA_SESSION_KEY = "CAPTCHA_CODE";
    
    /**
     * 验证码开关配置键（用于从 SystemConfig 读取）
     */
    public static final String CONFIG_KEY_CAPTCHA_ENABLED = "login.captcha.enabled";
    
    @Autowired
    private Producer kaptchaProducer;
    
    @Value("${app.captcha.enabled:true}")
    private boolean defaultCaptchaEnabled;
    
    /**
     * 可选的配置提供者接口
     * 如果应用层提供了实现，则从数据库读取配置；否则使用配置文件默认值
     */
    public interface CaptchaConfigProvider {
        /**
         * 检查验证码是否启用
         * 
         * @return true 如果启用，false 如果禁用
         */
        boolean isCaptchaEnabled();
    }
    
    @Autowired(required = false)
    private CaptchaConfigProvider configProvider;
    
    /**
     * 检查验证码是否启用
     * 优先从配置提供者读取（如果存在），否则使用配置文件默认值
     * 
     * @return true 如果启用
     */
    public boolean isCaptchaEnabled() {
        if (configProvider != null) {
            try {
                return configProvider.isCaptchaEnabled();
            } catch (Exception e) {
                logger.warn("从配置提供者读取验证码配置失败，使用默认值: {}", defaultCaptchaEnabled, e);
                return defaultCaptchaEnabled;
            }
        }
        return defaultCaptchaEnabled;
    }
    
    /**
     * 生成验证码图片
     * 
     * @param session HTTP会话，用于存储验证码
     * @return 验证码图片，如果验证码未启用则返回 null
     */
    public BufferedImage generateCaptchaImage(HttpSession session) {
        if (!isCaptchaEnabled()) {
            logger.debug("验证码未启用，跳过生成");
            return null;
        }
        // 生成验证码文本
        String captchaText = kaptchaProducer.createText();
        
        // 将验证码存储到 Session 中（转为大写，忽略大小写验证）
        session.setAttribute(CAPTCHA_SESSION_KEY, captchaText.toUpperCase());
        
        // 生成验证码图片
        BufferedImage captchaImage = kaptchaProducer.createImage(captchaText);
        
        logger.debug("生成验证码: {}", captchaText);
        
        return captchaImage;
    }
    
    /**
     * 验证验证码
     * 
     * @param session HTTP会话
     * @param userInput 用户输入的验证码
     * @return 验证是否通过（如果验证码未启用，始终返回 true）
     */
    public boolean validateCaptcha(HttpSession session, String userInput) {
        // 如果验证码未启用，直接返回 true（不验证）
        if (!isCaptchaEnabled()) {
            logger.debug("验证码未启用，跳过验证");
            return true;
        }
        
        if (userInput == null || userInput.trim().isEmpty()) {
            return false;
        }
        
        String storedCaptcha = (String) session.getAttribute(CAPTCHA_SESSION_KEY);
        
        if (storedCaptcha == null) {
            logger.warn("验证码已过期或不存在");
            return false;
        }
        
        // 忽略大小写比较
        boolean isValid = storedCaptcha.equalsIgnoreCase(userInput.trim());
        
        if (isValid) {
            // 验证成功后清除验证码（防止重复使用）
            session.removeAttribute(CAPTCHA_SESSION_KEY);
            logger.debug("验证码验证成功");
        } else {
            logger.debug("验证码验证失败: 期望={}, 实际={}", storedCaptcha, userInput);
        }
        
        return isValid;
    }
    
    /**
     * 清除验证码（用于刷新验证码时）
     * 
     * @param session HTTP会话
     */
    public void clearCaptcha(HttpSession session) {
        session.removeAttribute(CAPTCHA_SESSION_KEY);
    }
}
