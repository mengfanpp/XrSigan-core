package com.appsbj.sigan.util.redis;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SerializeUtilTest {

    @Test
    void javaSerializationIsDisabled() {
        assertThrows(UnsupportedOperationException.class, () -> SerializeUtil.serialize("x"));
        assertThrows(UnsupportedOperationException.class, () -> SerializeUtil.unSerialize(new byte[]{1}));
    }
}
