package com.appsbj.starter.user.validation;

import com.appsbj.starter.base.exception.ValidationException;
import com.appsbj.starter.user.entity.User;

/**
 * 性别取值：0 女，1 男。
 */
public final class GenderValues {

    private GenderValues() {
    }

    public static void validateOptional(Integer gender) {
        if (gender == null) {
            return;
        }
        if (!Integer.valueOf(0).equals(gender) && !Integer.valueOf(1).equals(gender)) {
            throw new ValidationException("性别只能为 0（女）或 1（男）");
        }
    }

    public static void applyToUser(User user, Integer gender) {
        if (user == null) {
            return;
        }
        validateOptional(gender);
        if (gender != null) {
            user.setGender(gender);
        }
    }
}
