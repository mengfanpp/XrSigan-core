package com.appsbj.sigan.user.validation;

import com.appsbj.sigan.base.exception.ValidationException;
import com.appsbj.sigan.user.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GenderValuesTest {

    @Test
    void acceptsNullZeroAndOne() {
        GenderValues.validateOptional(null);
        GenderValues.validateOptional(0);
        GenderValues.validateOptional(1);
        assertThrows(ValidationException.class, () -> GenderValues.validateOptional(2));
    }

    @Test
    void applyToUserOnlyWritesNonNullValues() {
        User user = new User();
        GenderValues.applyToUser(user, null);
        assertNull(user.getGender());
        GenderValues.applyToUser(user, 1);
        assertEquals(1, user.getGender());
        GenderValues.applyToUser(null, 0);
    }
}
