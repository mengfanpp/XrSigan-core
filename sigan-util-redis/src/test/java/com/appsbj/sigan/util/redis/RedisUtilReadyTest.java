package com.appsbj.sigan.util.redis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class RedisUtilReadyTest {

    @Test
    void poolIsNotReadyBeforeInitialization() {
        assertFalse(RedisUtil.isPoolReady());
    }
}
