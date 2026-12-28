package com.appsbj.starter.security.captcha;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.google.code.kaptcha.util.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * Kaptcha 验证码配置
 * 完全离线，无需外部资源
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Configuration
public class CaptchaConfig {
    
    @Bean
    public DefaultKaptcha kaptcha() {
        DefaultKaptcha kaptcha = new DefaultKaptcha();
        Properties properties = new Properties();
        
        // 图片边框
        properties.setProperty("kaptcha.border", "yes");
        properties.setProperty("kaptcha.border.color", "105,179,90");
        
        // 字体颜色
        properties.setProperty("kaptcha.textproducer.font.color", "blue");
        
        // 图片宽高
        properties.setProperty("kaptcha.image.width", "120");
        properties.setProperty("kaptcha.image.height", "40");
        
        // 字体大小
        properties.setProperty("kaptcha.textproducer.font.size", "30");
        
        // 验证码字符集
        properties.setProperty("kaptcha.textproducer.char.string", "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ");
        
        // 字符个数
        properties.setProperty("kaptcha.textproducer.char.length", "4");
        
        // 字符间距
        properties.setProperty("kaptcha.textproducer.char.space", "5");
        
        // 干扰线颜色
        properties.setProperty("kaptcha.noise.color", "white");
        
        // 干扰实现类
        properties.setProperty("kaptcha.noise.impl", "com.google.code.kaptcha.impl.DefaultNoise");
        
        // 背景颜色渐变，开始颜色
        properties.setProperty("kaptcha.background.clear.from", "185,185,185");
        // 背景颜色渐变，结束颜色
        properties.setProperty("kaptcha.background.clear.to", "white");
        
        Config config = new Config(properties);
        kaptcha.setConfig(config);
        
        return kaptcha;
    }
}
