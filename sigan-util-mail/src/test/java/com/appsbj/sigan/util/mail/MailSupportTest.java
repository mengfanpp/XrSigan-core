package com.appsbj.sigan.util.mail;

import jakarta.mail.PasswordAuthentication;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MailSupportTest {

    @Test
    void emailGettersTreatBlankValuesAsMissing() {
        EMail mail = new EMail("user@example.com", "  ", "  ");
        assertEquals("user@example.com", mail.getTouser());
        assertNull(mail.getSubject());
        assertNull(mail.getContent());

        mail.setSubject("Hello");
        mail.setContent("Body");
        assertEquals("Hello", mail.getSubject());
        assertEquals("Body", mail.getContent());
    }

    @Test
    void authenticatorsExposeCredentials() {
        MailAuthenticator mailAuth = new MailAuthenticator("smtp-user", "smtp-pass");
        PasswordAuthentication mailPassword = mailAuth.getPasswordAuthentication();
        assertEquals("smtp-user", mailPassword.getUserName());
        assertEquals("smtp-pass", mailPassword.getPassword());

        PopupAuthenticator popupAuth = new PopupAuthenticator("pop-user", "pop-pass");
        PasswordAuthentication popupPassword = popupAuth.getPasswordAuthentication();
        assertEquals("pop-user", popupPassword.getUserName());
        assertEquals("pop-pass", popupPassword.getPassword());
    }

    @Test
    void emailPropertiesReadClasspathConfigAndKeepPlainCredentials() {
        assertEquals("smtp.example.com", EmailProperties.getMailServer());
        assertEquals("plain-user", EmailProperties.getMailUserName());
        assertEquals("plain-pass", EmailProperties.getMailUserPassword());
        assertEquals("noreply@example.com", EmailProperties.getMailFromAddress());
        assertEquals("587", EmailProperties.getMailSmtpPort());
        assertEquals(true, EmailProperties.isMailSmtpAuthEnabled());
        assertEquals(10000, EmailProperties.getMailSmtpTimeout());
    }
}
