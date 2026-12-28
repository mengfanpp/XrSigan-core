package com.appsbj.sigan.util.mail;

import com.appsbj.sigan.util.encrypt.EncryptionException;
import com.appsbj.sigan.util.encrypt.TEAEncryption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 读取 classpath 下 mail.properties，并对加密的邮箱账号与密码解密。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class EmailProperties {

    private static final Logger log = LoggerFactory.getLogger(EmailProperties.class);

    private static final String CONFIG_FILE = "mail";

    private static final AtomicReference<ResourceBundle> BUNDLE = new AtomicReference<>();

    static {
        try {
            BUNDLE.set(ResourceBundle.getBundle(CONFIG_FILE));
        } catch (MissingResourceException e) {
            log.error("未能加载 mail.properties，请确认文件位于 classpath 根目录", e);
        }
    }

    private EmailProperties() {
    }

    private static ResourceBundle bundle() {
        ResourceBundle resourceBundle = BUNDLE.get();
        if (resourceBundle == null) {
            throw new IllegalStateException("mail.properties 未找到，无法读取邮件配置");
        }
        return resourceBundle;
    }

    private static String getValue(String key) {
        return bundle().getString(key);
    }

    private static String getValueOrDefault(String key, String defaultValue) {
        try {
            return bundle().getString(key);
        } catch (MissingResourceException ex) {
            return defaultValue;
        }
    }

    public static String getMailServer() {
        return getValue("mail.host");
    }

    public static String getMailUserName() {
        String tmp = getValue("mail.username");
        try {
            tmp = TEAEncryption.decryptStatic(tmp);
        } catch (EncryptionException e) {
            log.warn("无法解密 mail.username，返回原值", e);
        }

        return tmp;
    }

    public static String getMailUserPassword() {
        String tmp = getValue("mail.password");
        try {
            tmp = TEAEncryption.decryptStatic(tmp);
        } catch (EncryptionException e) {
            log.warn("无法解密 mail.password，返回原值", e);
        }

        return tmp;
    }

    public static String getMailFromAddress() {
        return getValue("mail.default.from");
    }

    public static String getMailSmtpPort() {
        return getValueOrDefault("mail.smtp.port", "25");
    }

    public static boolean isMailSmtpAuthEnabled() {
        return Boolean.parseBoolean(getValueOrDefault("mail.smtp.auth", "true"));
    }

    public static int getMailSmtpTimeout() {
        String timeout = getValueOrDefault("mail.smtp.timeout", "25000");
        try {
            return Integer.parseInt(timeout);
        } catch (NumberFormatException ex) {
            log.warn("mail.smtp.timeout 配置非法: {} ，使用默认 25000", timeout);
            return 25000;
        }
    }
}
