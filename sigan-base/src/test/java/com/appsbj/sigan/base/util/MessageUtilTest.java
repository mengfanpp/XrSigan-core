package com.appsbj.sigan.base.util;

import com.appsbj.sigan.base.exception.EntityNotFoundException;
import com.appsbj.sigan.base.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MessageUtilTest {

    @Test
    void replacesBracePlaceholders() {
        assertEquals("用户 admin 不存在，ID: 7", MessageUtil.format("用户 {} 不存在，ID: {}", "admin", 7));
        assertEquals("plain", MessageUtil.format("plain"));
        assertNull(MessageUtil.format(null, "x"));
    }

    @Test
    void exceptionsUseFormattedMessages() {
        assertEquals("用户ID格式错误: 9", ValidationException.format("用户ID格式错误: {}", 9).getMessage());
        assertEquals("用户不存在，ID: 3", EntityNotFoundException.format("用户不存在，ID: {}", 3).getMessage());
    }
}
