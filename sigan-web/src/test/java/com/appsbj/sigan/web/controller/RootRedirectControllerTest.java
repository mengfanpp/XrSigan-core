package com.appsbj.sigan.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RootRedirectControllerTest {

    @Test
    void redirectsToConfiguredHomeOrAdminBase() {
        RootRedirectController controller = new RootRedirectController();
        ReflectionTestUtils.setField(controller, "adminBasePath", "/console");
        ReflectionTestUtils.setField(controller, "homeRedirect", "");
        assertEquals("redirect:/console/", controller.redirectToHome());

        ReflectionTestUtils.setField(controller, "homeRedirect", "portal");
        assertEquals("redirect:/portal", controller.redirectToHome());

        ReflectionTestUtils.setField(controller, "homeRedirect", "https://example.com");
        assertEquals("redirect:https://example.com", controller.redirectToHome());
    }
}
