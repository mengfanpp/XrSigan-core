package com.appsbj.sigan.web.advice;

import com.appsbj.sigan.base.exception.EntityNotFoundException;
import com.appsbj.sigan.base.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ConcurrentModel;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void ajaxRequestsReturnJsonErrorBodies() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Requested-With", "XMLHttpRequest");
        Object notFound = handler.handleEntityNotFound(
                new EntityNotFoundException("missing"), request, new MockHttpServletResponse(), new ConcurrentModel());
        ResponseEntity<?> notFoundResponse = assertInstanceOf(ResponseEntity.class, notFound);
        assertEquals(HttpStatus.NOT_FOUND, notFoundResponse.getStatusCode());

        Object validation = handler.handleValidation(
                new ValidationException("bad"), request, new RedirectAttributesModelMap());
        ResponseEntity<?> validationResponse = assertInstanceOf(ResponseEntity.class, validation);
        assertEquals(HttpStatus.BAD_REQUEST, validationResponse.getStatusCode());
    }

    @Test
    void pageRequestsRenderErrorViews() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users/1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        ConcurrentModel model = new ConcurrentModel();
        Object view = handler.handleEntityNotFound(new EntityNotFoundException("missing"), request, response, model);
        assertEquals("portal/error/404", view);
        assertEquals(404, response.getStatus());
    }

    @Test
    void apiValidationAlwaysReturnsJson() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/admin/users");
        Object validation = handler.handleValidation(
                new ValidationException("bad"), request, new RedirectAttributesModelMap());
        ResponseEntity<?> validationResponse = assertInstanceOf(ResponseEntity.class, validation);
        assertEquals(HttpStatus.BAD_REQUEST, validationResponse.getStatusCode());
    }

    @Test
    void validationRedirectIgnoresForeignReferer() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/console/users");
        request.setServerName("localhost");
        request.addHeader("Referer", "https://evil.example/phish");
        Object view = handler.handleValidation(
                new ValidationException("bad"), request, new RedirectAttributesModelMap());
        assertEquals("redirect:/", view);
    }
}
