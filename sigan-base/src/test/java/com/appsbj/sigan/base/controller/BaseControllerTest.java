package com.appsbj.sigan.base.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BaseControllerTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void readsCurrentUsernameAndWritesPageMessages() {
        TestController controller = new TestController();
        ConcurrentModel model = new ConcurrentModel();
        controller.addPageInfo(model, "Users", "User list");
        assertEquals("Users", model.getAttribute("pageTitle"));
        assertEquals("User list", model.getAttribute("pageDescription"));

        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
        controller.addSuccessMessage(redirect, "saved");
        controller.addErrorMessage(redirect, "failed");
        assertEquals("saved", redirect.getFlashAttributes().get("successMessage"));
        assertEquals("failed", redirect.getFlashAttributes().get("errorMessage"));

        assertNull(controller.currentUsername());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "n/a", List.of()));
        assertEquals("admin", controller.currentUsername());
        controller.addCurrentUserInfo(model);
        assertEquals("admin", model.getAttribute("currentUsername"));
    }

    private static final class TestController extends BaseController {
        String currentUsername() {
            return getCurrentUsername();
        }
    }
}
