package com.appsbj.sigan.base.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiResponseTest {

    @Test
    void successAndErrorFactoriesSetExpectedFields() {
        ApiResponse<String> ok = ApiResponse.success("ok", "data");
        assertTrue(ok.isSuccess());
        assertEquals("ok", ok.getMessage());
        assertEquals("data", ok.getData());
        assertNull(ok.getErrorCode());

        ApiResponse<Void> error = ApiResponse.error("failed", "PasswordExpired");
        assertFalse(error.isSuccess());
        assertEquals("failed", error.getMessage());
        assertEquals("PasswordExpired", error.getErrorCode());
    }
}
