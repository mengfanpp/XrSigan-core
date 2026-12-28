package com.appsbj.sigan.web.interceptor;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreInterceptorExcludePathContributorTest {

    @Test
    void excludesStaticAssetsAndLoginPaths() {
        CoreInterceptorExcludePathContributor contributor = new CoreInterceptorExcludePathContributor();
        ReflectionTestUtils.setField(contributor, "adminBasePath", "/console");
        Collection<String> patterns = contributor.excludePathPatterns();
        assertTrue(patterns.contains("/css/**"));
        assertTrue(patterns.contains("/console/login"));
        assertTrue(patterns.contains("/error"));
    }
}
