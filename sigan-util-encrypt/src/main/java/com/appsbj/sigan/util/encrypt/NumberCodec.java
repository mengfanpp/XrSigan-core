package com.appsbj.sigan.util.encrypt;

/**
 * 大端整数编解码与十六进制转换工具。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class NumberCodec {

    public static final int BYTE_BYTES = 1;
    public static final int SHORT_BYTES = 2;
    public static final int INT_BYTES = 4;
    public static final int LONG_BYTES = 8;

    public static final int BYTE_BITS = 8;
    public static final int SHORT_BITS = 16;
    public static final int INT_BITS = 32;
    public static final int LONG_BITS = 64;

    public static final short BYTE_MASK = 0xFF;
    public static final int SHORT_MASK = 0xFFFF;
    public static final long INT_MASK = 0xFFFFFFFFL;

    private static final char[] HEX_UPPER = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
    };
    private static final byte[] HEX_UPPER_BYTES = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
    };
    private static final char[] HEX_LOWER = {
            '0', '1', '2', '3', '4', '5', '6', '7',
            '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };
    private static final byte[] HEX_VALUE = new byte[128];

    static {
        for (int i = 0; i < HEX_VALUE.length; i++) {
            HEX_VALUE[i] = -1;
        }
        for (int i = 0; i <= 9; i++) {
            HEX_VALUE['0' + i] = (byte) i;
        }
        for (int i = 0; i < 6; i++) {
            HEX_VALUE['A' + i] = (byte) (10 + i);
            HEX_VALUE['a' + i] = (byte) (10 + i);
        }
    }

    private NumberCodec() {
    }

    public static void encodeByteUnchecked(byte b, byte[] buffer, int offset) {
        buffer[offset] = b;
    }

    public static void encodeByte(byte b, byte[] buffer, int offset, int length) {
        checkRange(BYTE_BYTES, buffer, offset, length);
        encodeByteUnchecked(b, buffer, offset);
    }

    public static void encodeShortUnchecked(short s, byte[] buffer, int offset) {
        buffer[offset] = (byte) (s >>> 8);
        buffer[offset + 1] = (byte) s;
    }

    public static void encodeShort(short s, byte[] buffer, int offset, int length) {
        checkRange(SHORT_BYTES, buffer, offset, length);
        encodeShortUnchecked(s, buffer, offset);
    }

    public static void encodeIntUnchecked(int i, byte[] buffer, int offset) {
        buffer[offset] = (byte) (i >>> 24);
        buffer[offset + 1] = (byte) (i >>> 16);
        buffer[offset + 2] = (byte) (i >>> 8);
        buffer[offset + 3] = (byte) i;
    }

    public static void encodeInt(int i, byte[] buffer, int offset, int length) {
        checkRange(INT_BYTES, buffer, offset, length);
        encodeIntUnchecked(i, buffer, offset);
    }

    public static void encodeLongUnchecked(long l, byte[] buffer, int offset) {
        buffer[offset] = (byte) (l >>> 56);
        buffer[offset + 1] = (byte) (l >>> 48);
        buffer[offset + 2] = (byte) (l >>> 40);
        buffer[offset + 3] = (byte) (l >>> 32);
        buffer[offset + 4] = (byte) (l >>> 24);
        buffer[offset + 5] = (byte) (l >>> 16);
        buffer[offset + 6] = (byte) (l >>> 8);
        buffer[offset + 7] = (byte) l;
    }

    public static void encodeLong(long l, byte[] buffer, int offset, int length) {
        checkRange(LONG_BYTES, buffer, offset, length);
        encodeLongUnchecked(l, buffer, offset);
    }

    public static byte decodeByteUnchecked(byte[] buffer, int offset) {
        return buffer[offset];
    }

    public static byte decodeByte(byte[] buffer, int offset, int length) {
        checkRange(BYTE_BYTES, buffer, offset, length);
        return decodeByteUnchecked(buffer, offset);
    }

    public static short decodeShortUnchecked(byte[] buffer, int offset) {
        return (short) (((buffer[offset] & 0xFF) << 8) | (buffer[offset + 1] & 0xFF));
    }

    public static short decodeShort(byte[] buffer, int offset, int length) {
        checkRange(SHORT_BYTES, buffer, offset, length);
        return decodeShortUnchecked(buffer, offset);
    }

    public static int decodeIntUnchecked(byte[] buffer, int offset) {
        return ((buffer[offset] & 0xFF) << 24)
                | ((buffer[offset + 1] & 0xFF) << 16)
                | ((buffer[offset + 2] & 0xFF) << 8)
                | (buffer[offset + 3] & 0xFF);
    }

    public static int decodeInt(byte[] buffer, int offset, int length) {
        checkRange(INT_BYTES, buffer, offset, length);
        return decodeIntUnchecked(buffer, offset);
    }

    public static long decodeLongUnchecked(byte[] buffer, int offset) {
        return ((long) decodeIntUnchecked(buffer, offset) << 32)
                | (decodeIntUnchecked(buffer, offset + 4) & INT_MASK);
    }

    public static long decodeLong(byte[] buffer, int offset, int length) {
        checkRange(LONG_BYTES, buffer, offset, length);
        return decodeLongUnchecked(buffer, offset);
    }

    public static void checkRange(int minLength, byte[] buffer, int offset, int length) {
        if (buffer == null) {
            throw new IllegalArgumentException("Buffer is null.");
        }
        if (offset < 0 || length < 0 || offset + length > buffer.length) {
            throw new IllegalArgumentException(
                    "Writeable region does not fit: " + offset + "," + length + "," + buffer.length);
        }
        if (minLength > length) {
            throw new IllegalArgumentException("Writeable region is too small: " + minLength + ">" + length);
        }
    }

    public static String toHexString(byte b) {
        return toHexString(b & 0xFFL, BYTE_BYTES);
    }

    public static String toHexString(short s) {
        return toHexString(s & 0xFFFFL, SHORT_BYTES);
    }

    public static String toHexString(int i) {
        return toHexString(i & INT_MASK, INT_BYTES);
    }

    public static String toHexString(long l) {
        return toHexString(l, LONG_BYTES);
    }

    public static void writeHexString(byte b, StringBuffer buf) {
        writeHexString(b & 0xFFL, BYTE_BYTES, buf);
    }

    public static void writeHexString(short s, StringBuffer buf) {
        writeHexString(s & 0xFFFFL, SHORT_BYTES, buf);
    }

    public static void writeHexString(int i, StringBuffer buf) {
        writeHexString(i & INT_MASK, INT_BYTES, buf);
    }

    public static void writeHexString(long l, StringBuffer buf) {
        writeHexString(l, LONG_BYTES, buf);
    }

    public static void writeHexString(byte b, byte[] bytes, int offset) {
        writeHexBytes(b & 0xFFL, bytes, offset, BYTE_BYTES);
    }

    public static void writeHexString(short value, byte[] bytes, int offset) {
        writeHexBytes(value & 0xFFFFL, bytes, offset, SHORT_BYTES);
    }

    public static void writeHexString(int value, byte[] bytes, int offset) {
        writeHexBytes(value & INT_MASK, bytes, offset, INT_BYTES);
    }

    public static void writeHexString(long value, byte[] bytes, int offset) {
        writeHexBytes(value, bytes, offset, LONG_BYTES);
    }

    public static String byteArrayToHexString(byte[] bytes, int offset, int length) {
        checkRange(length, bytes, offset, length);
        char[] out = new char[length * 2];
        int p = 0;
        int end = offset + length;
        for (int i = offset; i < end; i++) {
            int value = bytes[i] & 0xFF;
            out[p++] = HEX_LOWER[value >>> 4];
            out[p++] = HEX_LOWER[value & 0x0F];
        }
        return new String(out);
    }

    public static String byteArrayToHexString(byte[] bytes) {
        if (bytes == null) {
            throw new IllegalArgumentException("Buffer is null.");
        }
        return byteArrayToHexString(bytes, 0, bytes.length);
    }

    public static byte[] hexStringToByteArray(String hex) {
        if (hex == null || (hex.length() & 1) != 0) {
            return null;
        }
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0, j = 0; i < hex.length(); i += 2, j++) {
            int hi = hexValue(hex.charAt(i));
            int lo = hexValue(hex.charAt(i + 1));
            if (hi < 0 || lo < 0) {
                return null;
            }
            out[j] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    public static byte byteFromHexString(String s) {
        return (byte) parseUnsignedHex(s, 2);
    }

    public static short shortFromHexString(String s) {
        return (short) parseUnsignedHex(s, 4);
    }

    public static int intFromHexString(String s) {
        return (int) parseUnsignedHex(s, 8);
    }

    public static long longFromHexString(String s) {
        return parseUnsignedHex(s, 16);
    }

    public static long decodeLong(byte[] bytes) {
        if (bytes == null) {
            throw new NumberFormatException("Null byte array passed");
        }
        if (bytes.length != LONG_BYTES) {
            throw new NumberFormatException("Expecting byte array length of: " + LONG_BYTES + " got: " + bytes.length);
        }
        return decodeLongUnchecked(bytes, 0);
    }

    public static byte[] encodeLong(long value) {
        byte[] bytes = new byte[LONG_BYTES];
        encodeLongUnchecked(value, bytes, 0);
        return bytes;
    }

    public static int decodeInt(byte[] bytes) {
        if (bytes == null) {
            throw new NumberFormatException("Null byte array passed");
        }
        if (bytes.length != INT_BYTES) {
            throw new NumberFormatException("Expecting byte array length of: " + INT_BYTES + " got: " + bytes.length);
        }
        return decodeIntUnchecked(bytes, 0);
    }

    public static byte[] encodeInt(int value) {
        byte[] bytes = new byte[INT_BYTES];
        encodeIntUnchecked(value, bytes, 0);
        return bytes;
    }

    private static String toHexString(long value, int numBytes) {
        int nibbles = numBytes << 1;
        char[] out = new char[nibbles];
        for (int i = nibbles - 1; i >= 0; i--) {
            out[i] = HEX_UPPER[(int) (value & 0x0F)];
            value >>>= 4;
        }
        return new String(out);
    }

    private static void writeHexString(long value, int numBytes, StringBuffer buf) {
        int nibbles = numBytes << 1;
        int start = buf.length();
        buf.setLength(start + nibbles);
        for (int i = nibbles - 1; i >= 0; i--) {
            buf.setCharAt(start + i, HEX_UPPER[(int) (value & 0x0F)]);
            value >>>= 4;
        }
    }

    private static void writeHexBytes(long value, byte[] bytes, int offset, int numBytes) {
        int nibbles = numBytes << 1;
        for (int i = nibbles - 1; i >= 0; i--) {
            bytes[offset + i] = HEX_UPPER_BYTES[(int) (value & 0x0F)];
            value >>>= 4;
        }
    }

    private static long parseUnsignedHex(String text, int maxDigits) {
        if (text == null || text.isEmpty() || text.length() > maxDigits) {
            throw new NumberFormatException("Invalid hex string: " + text);
        }
        long value = 0L;
        for (int i = 0; i < text.length(); i++) {
            int digit = hexValue(text.charAt(i));
            if (digit < 0) {
                throw new NumberFormatException("Invalid hex string: " + text);
            }
            value = (value << 4) | digit;
        }
        return value;
    }

    private static int hexValue(char ch) {
        return ch < HEX_VALUE.length ? HEX_VALUE[ch] : -1;
    }
}
