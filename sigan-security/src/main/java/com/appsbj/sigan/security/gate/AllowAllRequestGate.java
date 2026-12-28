package com.appsbj.sigan.security.gate;

import com.appsbj.sigan.security.api.gate.RequestGate;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

/**
 * 社区版默认门禁：一律放行。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
@ConditionalOnMissingBean(RequestGate.class)
public class AllowAllRequestGate implements RequestGate {

    @Override
    public boolean allow(HttpServletRequest request, HttpServletResponse response) {
        return true;
    }
}
