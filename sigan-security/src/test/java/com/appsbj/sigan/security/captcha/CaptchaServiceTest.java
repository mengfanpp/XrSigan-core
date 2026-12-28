package com.appsbj.sigan.security.captcha;

import com.google.code.kaptcha.Producer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CaptchaServiceTest {

    private CaptchaService service;
    private Producer producer;

    @BeforeEach
    void setUp() {
        service = new CaptchaService();
        producer = mock(Producer.class);
        ReflectionTestUtils.setField(service, "kaptchaProducer", producer);
        ReflectionTestUtils.setField(service, "defaultCaptchaEnabled", true);
    }

    @Test
    void generateAndValidateCaptchaIgnoringCase() {
        when(producer.createText()).thenReturn("Ab12");
        when(producer.createImage("Ab12")).thenReturn(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB));
        MockHttpSession session = new MockHttpSession();

        assertNotNull(service.generateCaptchaImage(session));
        assertEquals("AB12", session.getAttribute("CAPTCHA_CODE"));
        assertTrue(service.validateCaptcha(session, "ab12"));
        assertNull(session.getAttribute("CAPTCHA_CODE"));
        assertFalse(service.validateCaptcha(session, "ab12"));
    }

    @Test
    void disabledCaptchaSkipsValidation() {
        ReflectionTestUtils.setField(service, "defaultCaptchaEnabled", false);
        assertNull(service.generateCaptchaImage(new MockHttpSession()));
        assertTrue(service.validateCaptcha(new MockHttpSession(), null));
    }
}
