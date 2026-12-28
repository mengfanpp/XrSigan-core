package com.appsbj.sigan.system.util;

import com.appsbj.sigan.base.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermsRuleSlugUtilTest {

    @Test
    void normalizeAndValidatePublicSlugs() {
        assertEquals("user-agreement", TermsRuleSlugUtil.normalize(" User-Agreement "));
        TermsRuleSlugUtil.validate("user-agreement");
        assertThrows(ValidationException.class, () -> TermsRuleSlugUtil.validate(""));
        assertThrows(ValidationException.class, () -> TermsRuleSlugUtil.validate("User_Agreement"));
        assertThrows(ValidationException.class, () -> TermsRuleSlugUtil.validate("a".repeat(65)));
    }

    @Test
    void deletedSlugStaysWithinMaxLength() {
        UUID id = UUID.fromString("12345678-1234-1234-1234-1234567890ab");
        String deleted = TermsRuleSlugUtil.slugForDeleted("user-agreement", id);
        assertTrue(deleted.startsWith("user-agreement-d-"));
        assertTrue(deleted.length() <= TermsRuleSlugUtil.MAX_LENGTH);
        assertTrue(TermsRuleSlugUtil.slugForDeleted(" ", id).startsWith("deleted-"));
    }
}
