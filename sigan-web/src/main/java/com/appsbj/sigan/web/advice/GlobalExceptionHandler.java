package com.appsbj.sigan.web.advice;

import com.appsbj.sigan.base.exception.EntityNotFoundException;
import com.appsbj.sigan.base.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.InvalidCsrfTokenException;
import org.springframework.security.web.csrf.MissingCsrfTokenException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器
 * 统一处理所有Controller抛出的异常
 *
 * @author XrSigan
 * @version 2.0.0
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * 判断是否为AJAX请求
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        String requestedWith = request.getHeader("X-Requested-With");
        String contentType = request.getContentType();
        return "XMLHttpRequest".equals(requestedWith) 
            || (contentType != null && contentType.contains("application/json"));
    }

    private boolean isApiRequest(HttpServletRequest request) {
        if (request == null || request.getRequestURI() == null) {
            return false;
        }
        return request.getRequestURI().startsWith("/api/");
    }
    
    /**
     * 处理实体不存在异常
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public Object handleEntityNotFound(EntityNotFoundException e, 
                                      HttpServletRequest request,
                                      HttpServletResponse response,
                                      Model model) {
        logger.warn("实体不存在: {}", e.getMessage());
        
        String errorMessage = e.getMessage() != null && !e.getMessage().isEmpty() 
            ? e.getMessage() 
            : "资源不存在";
        
        // AJAX请求返回JSON
        if (isAjaxRequest(request)) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "EntityNotFound",
                errorMessage
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        
        // 普通请求返回404错误页面
        String homeUrl = "/";
        
        model.addAttribute("pageTitle", "页面未找到");
        model.addAttribute("pageDescription", "您访问的资源不存在");
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", "页面未找到");
        model.addAttribute("errorDescription", errorMessage);
        model.addAttribute("homeUrl", homeUrl);
        
        response.setStatus(HttpStatus.NOT_FOUND.value());
        request.setAttribute("jakarta.servlet.error.status_code", HttpStatus.NOT_FOUND.value());
        
        return "portal/error/404";
    }

    /**
     * 处理带 HTTP 状态的业务异常，例如门户页面不存在。
     */
    @ExceptionHandler(ResponseStatusException.class)
    public Object handleResponseStatus(ResponseStatusException e,
                                       HttpServletRequest request,
                                       HttpServletResponse response,
                                       Model model) {
        HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String errorMessage = e.getReason() != null && !e.getReason().isBlank()
            ? e.getReason()
            : status.getReasonPhrase();

        if (isAjaxRequest(request) || isApiRequest(request)) {
            return ResponseEntity.status(status).body(new ErrorResponse(
                status.value(),
                status.name(),
                errorMessage
            ));
        }

        response.setStatus(status.value());
        request.setAttribute("jakarta.servlet.error.status_code", status.value());
        model.addAttribute("homeUrl", "/");
        if (status == HttpStatus.NOT_FOUND) {
            model.addAttribute("pageTitle", "页面未找到");
            model.addAttribute("pageDescription", "您访问的资源不存在");
            model.addAttribute("errorCode", 404);
            model.addAttribute("errorMessage", "页面未找到");
            model.addAttribute("errorDescription", errorMessage);
            return "portal/error/404";
        }
        if (status == HttpStatus.FORBIDDEN || status == HttpStatus.UNAUTHORIZED) {
            model.addAttribute("pageTitle", "访问被拒绝");
            model.addAttribute("pageDescription", "您没有权限访问该页面");
            model.addAttribute("errorCode", status.value());
            model.addAttribute("errorMessage", "访问被拒绝");
            model.addAttribute("errorDescription", errorMessage);
            return "portal/error/403";
        }
        model.addAttribute("pageTitle", "服务器错误");
        model.addAttribute("pageDescription", "服务器遇到了一个错误");
        model.addAttribute("errorCode", status.value());
        model.addAttribute("errorMessage", "服务器错误");
        model.addAttribute("errorDescription", errorMessage);
        return "portal/error/500";
    }
    
    /**
     * 处理验证异常
     */
    @ExceptionHandler(ValidationException.class)
    public Object handleValidation(ValidationException e,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        logger.warn("验证失败: {}", e.getMessage());
        
        String errorMessage = e.getMessage() != null && !e.getMessage().isEmpty() 
            ? e.getMessage() 
            : "数据验证失败";
        
        if (isApiRequest(request) || isAjaxRequest(request)) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "ValidationError",
                errorMessage
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
        
        redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        return safeRefererRedirect(request);
    }
    
    /**
     * 处理访问被拒绝异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException e,
                                    HttpServletRequest request,
                                    HttpServletResponse response,
                                    Model model) {
        logger.warn("访问被拒绝: {}", e.getMessage());
        
        String errorMessage = "您没有权限访问该资源";
        
        // AJAX请求返回JSON
        if (isAjaxRequest(request)) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "AccessDenied",
                errorMessage
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        }
        
        // 普通请求返回403错误页面
        String homeUrl = "/";
        
        model.addAttribute("pageTitle", "访问被拒绝");
        model.addAttribute("pageDescription", "您没有权限访问该页面");
        model.addAttribute("errorCode", 403);
        model.addAttribute("errorMessage", "访问被拒绝");
        model.addAttribute("errorDescription", "抱歉，您没有权限访问此页面。请联系系统管理员获取相应权限。");
        model.addAttribute("homeUrl", homeUrl);
        
        response.setStatus(HttpStatus.FORBIDDEN.value());
        request.setAttribute("jakarta.servlet.error.status_code", HttpStatus.FORBIDDEN.value());
        
        return "portal/error/403";
    }
    
    /**
     * 处理CSRF异常
     */
    @ExceptionHandler({CsrfException.class, InvalidCsrfTokenException.class, MissingCsrfTokenException.class})
    public Object handleCsrfException(CsrfException e,
                                     HttpServletRequest request,
                                     HttpServletResponse response,
                                     Model model) {
        logger.warn("CSRF验证失败: {} - {}", request.getRequestURI(), e.getMessage());
        
        String errorMessage = "CSRF验证失败，请刷新页面后重试";
        
        // AJAX请求返回JSON
        if (isAjaxRequest(request)) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "CsrfError",
                errorMessage
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        }
        
        // 普通请求返回403错误页面
        String homeUrl = "/";
        
        model.addAttribute("pageTitle", "安全验证失败");
        model.addAttribute("pageDescription", "CSRF验证失败");
        model.addAttribute("errorCode", 403);
        model.addAttribute("errorMessage", "安全验证失败");
        model.addAttribute("errorDescription", "抱歉，安全验证失败。请刷新页面后重试。");
        model.addAttribute("homeUrl", homeUrl);
        
        response.setStatus(HttpStatus.FORBIDDEN.value());
        request.setAttribute("jakarta.servlet.error.status_code", HttpStatus.FORBIDDEN.value());
        
        return "portal/error/403";
    }
    
    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleIllegalArgument(IllegalArgumentException e,
                                       HttpServletRequest request,
                                       RedirectAttributes redirectAttributes) {
        logger.warn("非法参数: {}", e.getMessage());
        
        String errorMessage = e.getMessage() != null && !e.getMessage().isEmpty() 
            ? e.getMessage() 
            : "参数错误";
        
        if (isApiRequest(request) || isAjaxRequest(request)) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "IllegalArgument",
                errorMessage
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
        
        redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
        return safeRefererRedirect(request);
    }

    private String safeRefererRedirect(HttpServletRequest request) {
        if (request == null) {
            return "redirect:/";
        }
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return "redirect:/";
        }
        try {
            java.net.URI uri = java.net.URI.create(referer);
            if (uri.getHost() != null && request.getServerName() != null
                    && !uri.getHost().equalsIgnoreCase(request.getServerName())) {
                return "redirect:/";
            }
            String path = uri.getRawPath();
            if (path == null || path.isEmpty() || path.charAt(0) != '/' || path.startsWith("//")
                    || path.indexOf('\\') >= 0 || path.indexOf(':') >= 0) {
                return "redirect:/";
            }
            String query = uri.getRawQuery();
            if (query != null && (query.indexOf('\r') >= 0 || query.indexOf('\n') >= 0)) {
                query = null;
            }
            return "redirect:" + path + (query != null ? "?" + query : "");
        } catch (Exception e) {
            return "redirect:/";
        }
    }
    
    /**
     * 处理静态资源未找到异常（如favicon.ico）
     * 静默处理，不记录错误日志
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResourceFound(NoResourceFoundException e,
                                       HttpServletRequest request,
                                       HttpServletResponse response,
                                       Model model) {
        String requestURI = request != null ? request.getRequestURI() : "unknown";
        if (requestURI != null && (requestURI.equals("/favicon.ico") ||
                                   requestURI.startsWith("/favicon"))) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return null;
        }
        logger.debug("静态资源未找到: {}", requestURI);
        if (isAjaxRequest(request) || isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "NotFound",
                "资源不存在"
            ));
        }
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("pageTitle", "页面未找到");
        model.addAttribute("pageDescription", "您访问的资源不存在");
        model.addAttribute("errorCode", 404);
        model.addAttribute("errorMessage", "页面未找到");
        model.addAttribute("errorDescription", "您访问的页面不存在。");
        model.addAttribute("homeUrl", "/");
        return "portal/error/404";
    }
    
    /**
     * 处理所有未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e,
                                 HttpServletRequest request,
                                 HttpServletResponse response,
                                 Model model) {
        if (e instanceof NoResourceFoundException noResourceFoundException) {
            return handleNoResourceFound(noResourceFoundException, request, response, model);
        }
        if (e instanceof ResponseStatusException responseStatusException) {
            return handleResponseStatus(responseStatusException, request, response, model);
        }
        
        logger.error("未处理的异常: " + (request != null ? request.getRequestURI() : "unknown"), e);
        
        String errorMessage = "系统错误，请稍后重试";
        
        // AJAX请求返回JSON
        if (isAjaxRequest(request)) {
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "InternalError",
                errorMessage
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
        
        // 普通请求返回500错误页面
        String homeUrl = "/";
        
        model.addAttribute("pageTitle", "服务器错误");
        model.addAttribute("pageDescription", "服务器遇到了一个错误");
        model.addAttribute("errorCode", 500);
        model.addAttribute("errorMessage", "服务器错误");
        model.addAttribute("errorDescription", "抱歉，服务器遇到了一个错误。请稍后重试或联系系统管理员。");
        model.addAttribute("homeUrl", homeUrl);
        
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        request.setAttribute("jakarta.servlet.error.status_code", HttpStatus.INTERNAL_SERVER_ERROR.value());
        
        return "portal/error/500";
    }
    
    /**
     * 错误响应对象
     */
    public static class ErrorResponse {
        private int code;
        private String type;
        private String message;
        
        public ErrorResponse(int code, String type, String message) {
            this.code = code;
            this.type = type;
            this.message = message;
        }
        
        public int getCode() {
            return code;
        }
        
        public void setCode(int code) {
            this.code = code;
        }
        
        public String getType() {
            return type;
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
