package com.appsbj.sigan.base.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusManageableTest {

    @Test
    void defaultMethodsFollowStatusConstants() {
        SampleStatus entity = new SampleStatus();
        assertTrue(entity.isEnabled());
        assertFalse(entity.isDisabled());
        assertFalse(entity.isDeleted());

        entity.disable();
        assertTrue(entity.isDisabled());
        entity.delete();
        assertTrue(entity.isDeleted());
        entity.enable();
        assertTrue(entity.isEnabled());
    }

    private static final class SampleStatus extends BaseObj {
    }
}
