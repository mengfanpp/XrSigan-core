package com.appsbj.sigan.util.http;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserAgentUtilTest {

    @Test
    void detectsMobileKeywords() {
        assertTrue(UserAgentUtil.isMobileDevice("Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X)"));
        assertFalse(UserAgentUtil.isMobileDevice("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7)"));
        assertFalse(UserAgentUtil.isMobileDevice(" "));
    }

    @Test
    void sanitizeKeepsPreviewLengthAndHash() {
        String sanitized = UserAgentUtil.sanitize("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36");
        assertTrue(sanitized.contains("len="));
        assertTrue(sanitized.contains("sha256="));
        assertTrue(sanitized.startsWith("Mozilla/5.0 (Macintosh; Intel M"));
        assertEquals("null", UserAgentUtil.sanitize(null));
    }
}
