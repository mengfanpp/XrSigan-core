package com.appsbj.sigan.util.encrypt;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumberCodecTest {

    @Test
    void encodesAndDecodesIntegersAsBigEndian() {
        byte[] buffer = new byte[16];
        NumberCodec.encodeByte((byte) 0xAB, buffer, 0, 1);
        NumberCodec.encodeShort((short) 0x1234, buffer, 1, 2);
        NumberCodec.encodeInt(0x89ABCDEF, buffer, 3, 4);
        NumberCodec.encodeLong(0x0123456789ABCDEFL, buffer, 7, 8);

        assertEquals((byte) 0xAB, NumberCodec.decodeByte(buffer, 0, 1));
        assertEquals((short) 0x1234, NumberCodec.decodeShort(buffer, 1, 2));
        assertEquals(0x89ABCDEF, NumberCodec.decodeInt(buffer, 3, 4));
        assertEquals(0x0123456789ABCDEFL, NumberCodec.decodeLong(buffer, 7, 8));
    }

    @Test
    void encodeAndDecodeHelpersRoundTrip() {
        assertArrayEquals(new byte[]{0x01, 0x02, 0x03, 0x04}, NumberCodec.encodeInt(0x01020304));
        assertEquals(0x01020304, NumberCodec.decodeInt(new byte[]{0x01, 0x02, 0x03, 0x04}));
        assertEquals(0x0102030405060708L, NumberCodec.decodeLong(NumberCodec.encodeLong(0x0102030405060708L)));
    }

    @Test
    void hexConversionUsesUppercaseForFixedWidthAndLowercaseForArrays() {
        assertEquals("0A", NumberCodec.toHexString((byte) 0x0A));
        assertEquals("00FF", NumberCodec.toHexString((short) 0x00FF));
        assertEquals("0000000F", NumberCodec.toHexString(15));
        assertEquals("00000000000000FF", NumberCodec.toHexString(255L));
        assertEquals("0a0b", NumberCodec.byteArrayToHexString(new byte[]{0x0A, 0x0B}));
        assertArrayEquals(new byte[]{0x0A, 0x0B}, NumberCodec.hexStringToByteArray("0A0b"));
    }

    @Test
    void hexParsersRejectInvalidInput() {
        assertNull(NumberCodec.hexStringToByteArray(null));
        assertNull(NumberCodec.hexStringToByteArray("abc"));
        assertNull(NumberCodec.hexStringToByteArray("zz"));
        assertEquals(255, NumberCodec.intFromHexString("FF"));
        assertThrows(NumberFormatException.class, () -> NumberCodec.intFromHexString(""));
        assertThrows(NumberFormatException.class, () -> NumberCodec.decodeInt(new byte[]{1, 2}));
    }

    @Test
    void checkRangeRejectsOutOfBoundsWrites() {
        byte[] buffer = new byte[4];
        assertThrows(IllegalArgumentException.class, () -> NumberCodec.encodeInt(1, buffer, 2, 4));
        assertThrows(IllegalArgumentException.class, () -> NumberCodec.checkRange(4, null, 0, 4));
    }
}
