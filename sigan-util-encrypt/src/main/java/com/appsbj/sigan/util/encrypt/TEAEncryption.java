package com.appsbj.sigan.util.encrypt;

import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;

/**
 * TEA block cipher in CBC mode.
 * <p>
 * Wire format is little-endian 32-bit words, an 8-byte IV prefix, zero padding
 * to an 8-byte boundary with an extra block when the plaintext length is
 * already aligned, and lowercase hex output. {@code encryption.key} may
 * override the built-in default key.
 */
public class TEAEncryption implements EncryptionIF {

    private static final String DEFAULT_ENCODING = "8859_1";
    private static final Charset DEFAULT_CHARSET = StandardCharsets.ISO_8859_1;
    private static final int[] DEFAULT_KEY = { 0x9a7b832e, 0x08fc263c, 0x319edc56, 0x85c6fe72 };
    private static final int DELTA = 0x9e3779b9;
    private static final int ROUNDS = 32;
    private static final char[] HEX_PAIR = new char[512];
    private static final byte[] HEX_VALUE = new byte[256];
    private static boolean debug = false;

    static {
        char[] digits = {
                '0', '1', '2', '3', '4', '5', '6', '7',
                '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
        };
        for (int i = 0; i < 256; i++) {
            HEX_PAIR[i << 1] = digits[i >>> 4];
            HEX_PAIR[(i << 1) + 1] = digits[i & 0x0F];
        }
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

    private String encoding = DEFAULT_ENCODING;
    private Charset charset = DEFAULT_CHARSET;
    private int[] key = DEFAULT_KEY;

    public static void code(int[] v, int[] k) {
        requireEvenData(v);
        requireKey(k);

        int iv = currentIv();
        v[0] = iv;
        v[1] = iv;
        encryptWords(v, k, iv, iv);
    }

    public static void decode(int[] v, int[] k) {
        requireEvenData(v);
        requireKey(k);
        decryptWords(v, k);
    }

    public static int[] toIntArrayFromString(String message, String encoding)
            throws UnsupportedEncodingException {
        if (message == null || encoding == null) {
            throw new IllegalArgumentException("Message and encoding may not be null.");
        }
        return packPlaintext(message.getBytes(charsetOf(encoding)));
    }

    public static String toStringFromIntArray(int[] v, String encoding)
            throws UnsupportedEncodingException {
        if (v == null || encoding == null) {
            throw new IllegalArgumentException("Data buffer and encoding may not be null.");
        }
        byte[] bytes = unpackPlaintext(v);
        int end = terminatorIndex(bytes, 0);
        return new String(bytes, 0, end, charsetOf(encoding));
    }

    public static String toHexStringFromIntArray(int[] v) {
        if (v == null) {
            throw new IllegalArgumentException("Data buffer may not be null.");
        }
        char[] hex = new char[v.length << 3];
        int p = 0;
        for (int value : v) {
            p = writeWordHex(hex, p, value);
        }
        return new String(hex);
    }

    public static int[] toIntArrayFromHexString(String hex) {
        if (hex == null) {
            throw new IllegalArgumentException("Hex string may not be null.");
        }
        if ((hex.length() & 7) != 0) {
            throw new IllegalArgumentException(
                    "Hex string must have length a multiple of 8 to convert to int.");
        }
        int[] values = new int[hex.length() >>> 3];
        for (int i = 0, p = 0; i < values.length; i++, p += 8) {
            values[i] = parseWord(hex, p);
        }
        return values;
    }

    public static String encryptStatic(String message) throws EncryptionException {
        return encryptStatic(message, resolveKey(), DEFAULT_ENCODING);
    }

    public static String decryptStatic(String message) throws EncryptionException {
        return decryptStatic(message, resolveKey(), DEFAULT_ENCODING);
    }

    public static String encryptStatic(String message, int[] key, String encoding)
            throws EncryptionException {
        try {
            if (debug) {
                System.out.println("Encrypt: [" + message + "]");
            }
            String encrypted = encryptToHex(message, key, encoding);
            if (debug) {
                System.out.println("Encrypted: [" + encrypted + "]");
            }
            return encrypted;
        } catch (Exception e) {
            throw new EncryptionException("TEA encryption error " + e, e);
        }
    }

    public static String decryptStatic(String message, int[] key, String encoding)
            throws EncryptionException {
        try {
            if (debug) {
                System.out.println("Decrypt: [" + message + "]");
            }
            String decrypted = decryptFromHex(message, key, encoding);
            if (debug) {
                System.out.println("Decrypted: [" + decrypted + "]");
            }
            return decrypted;
        } catch (Exception e) {
            throw new EncryptionException("TEA decryption error " + e, e);
        }
    }

    public static void printIntArray(PrintStream out, int[] v) {
        int i = 0;
        for (; i + 3 < v.length; i += 4) {
            out.println(NumberCodec.toHexString(v[i]) + " , "
                    + NumberCodec.toHexString(v[i + 1]) + " , "
                    + NumberCodec.toHexString(v[i + 2]) + " , "
                    + NumberCodec.toHexString(v[i + 3]));
        }
        for (; i < v.length - 1; i++) {
            out.print(NumberCodec.toHexString(v[i]) + " , ");
        }
        if (i < v.length) {
            out.println(NumberCodec.toHexString(v[i]));
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java TEAEncryption <string to test with>");
            System.exit(1);
        }
        debug = true;
        try {
            decryptStatic(encryptStatic(args[0]));
        } catch (Exception e) {
            e.printStackTrace(System.out);
        }
    }

    public void setEncoding(String newEncoding) {
        if (newEncoding == null) {
            throw new IllegalArgumentException("Encoding may not be null.");
        }
        this.encoding = newEncoding;
        this.charset = charsetOf(newEncoding);
    }

    public String getEncoding() {
        return encoding;
    }

    @Override
    public void setKey(int[] newKey) throws EncryptionException {
        if (newKey == null || newKey.length != 4) {
            throw new EncryptionException("Key must be non-null and length 4.");
        }
        this.key = newKey;
    }

    @Override
    public String encrypt(String message) throws EncryptionException {
        return encryptStatic(message, key, encoding);
    }

    @Override
    public String decrypt(String message) throws EncryptionException {
        return decryptStatic(message, key, encoding);
    }

    private static String encryptToHex(String message, int[] key, String encoding)
            throws UnsupportedEncodingException {
        if (message == null || encoding == null) {
            throw new IllegalArgumentException("Message and encoding may not be null.");
        }
        requireKey(key);
        byte[] plain = message.getBytes(charsetOf(encoding));
        int padded = (plain.length & ~7) + 8;
        byte[] buf = new byte[8 + padded];
        System.arraycopy(plain, 0, buf, 8, plain.length);

        int iv = currentIv();
        writeLeInt(buf, 0, iv);
        writeLeInt(buf, 4, iv);
        encryptBytes(buf, key, iv, iv);
        return hexFromLeWords(buf);
    }

    private static String decryptFromHex(String hex, int[] key, String encoding)
            throws UnsupportedEncodingException {
        if (hex == null) {
            throw new IllegalArgumentException("Hex string may not be null.");
        }
        if (encoding == null) {
            throw new IllegalArgumentException("Data buffer and encoding may not be null.");
        }
        if ((hex.length() & 7) != 0) {
            throw new IllegalArgumentException(
                    "Hex string must have length a multiple of 8 to convert to int.");
        }
        requireKey(key);
        byte[] buf = new byte[hex.length() >>> 1];
        for (int i = 0, p = 0; i < buf.length; i += 4, p += 8) {
            writeLeInt(buf, i, parseWord(hex, p));
        }
        decryptBytes(buf, key);
        int end = terminatorIndex(buf, 8);
        return new String(buf, 8, end - 8, charsetOf(encoding));
    }

    private static void encryptWords(int[] v, int[] k, int prev0, int prev1) {
        int k0 = k[0];
        int k1 = k[1];
        int k2 = k[2];
        int k3 = k[3];
        for (int i = 2; i < v.length; i += 2) {
            int y = v[i] ^ prev0;
            int z = v[i + 1] ^ prev1;
            int sum = 0;
            for (int r = 0; r < ROUNDS; r++) {
                sum += DELTA;
                y += ((z << 4) + k0) ^ (z + sum) ^ ((z >>> 5) + k1);
                z += ((y << 4) + k2) ^ (y + sum) ^ ((y >>> 5) + k3);
            }
            v[i] = y;
            v[i + 1] = z;
            prev0 = y;
            prev1 = z;
        }
    }

    private static void decryptWords(int[] v, int[] k) {
        int prev0 = v[0];
        int prev1 = v[1];
        int k0 = k[0];
        int k1 = k[1];
        int k2 = k[2];
        int k3 = k[3];
        for (int i = 2; i < v.length; i += 2) {
            int y = v[i];
            int z = v[i + 1];
            int cipher0 = y;
            int cipher1 = z;
            int sum = DELTA << 5;
            for (int r = 0; r < ROUNDS; r++) {
                z -= ((y << 4) + k2) ^ (y + sum) ^ ((y >>> 5) + k3);
                y -= ((z << 4) + k0) ^ (z + sum) ^ ((z >>> 5) + k1);
                sum -= DELTA;
            }
            v[i] = y ^ prev0;
            v[i + 1] = z ^ prev1;
            prev0 = cipher0;
            prev1 = cipher1;
        }
    }

    private static void encryptBytes(byte[] buf, int[] k, int prev0, int prev1) {
        int k0 = k[0];
        int k1 = k[1];
        int k2 = k[2];
        int k3 = k[3];
        for (int i = 8; i < buf.length; i += 8) {
            int y = readLeInt(buf, i) ^ prev0;
            int z = readLeInt(buf, i + 4) ^ prev1;
            int sum = 0;
            for (int r = 0; r < ROUNDS; r++) {
                sum += DELTA;
                y += ((z << 4) + k0) ^ (z + sum) ^ ((z >>> 5) + k1);
                z += ((y << 4) + k2) ^ (y + sum) ^ ((y >>> 5) + k3);
            }
            writeLeInt(buf, i, y);
            writeLeInt(buf, i + 4, z);
            prev0 = y;
            prev1 = z;
        }
    }

    private static void decryptBytes(byte[] buf, int[] k) {
        int prev0 = readLeInt(buf, 0);
        int prev1 = readLeInt(buf, 4);
        int k0 = k[0];
        int k1 = k[1];
        int k2 = k[2];
        int k3 = k[3];
        for (int i = 8; i < buf.length; i += 8) {
            int y = readLeInt(buf, i);
            int z = readLeInt(buf, i + 4);
            int cipher0 = y;
            int cipher1 = z;
            int sum = DELTA << 5;
            for (int r = 0; r < ROUNDS; r++) {
                z -= ((y << 4) + k2) ^ (y + sum) ^ ((y >>> 5) + k3);
                y -= ((z << 4) + k0) ^ (z + sum) ^ ((z >>> 5) + k1);
                sum -= DELTA;
            }
            writeLeInt(buf, i, y ^ prev0);
            writeLeInt(buf, i + 4, z ^ prev1);
            prev0 = cipher0;
            prev1 = cipher1;
        }
    }

    private static int[] resolveKey() {
        String sysKey = System.getProperty("encryption.key");
        if (sysKey == null || sysKey.isEmpty()) {
            return DEFAULT_KEY;
        }
        return toIntArrayFromHexString(sysKey);
    }

    private static int[] packPlaintext(byte[] bytes) {
        int padded = (bytes.length & ~7) + 8;
        int[] data = new int[(padded >>> 2) + 2];
        data[0] = 0x20202020;
        data[1] = 0x20202020;
        int word = 2;
        int i = 0;
        int limit = bytes.length - 3;
        for (; i < limit; i += 4, word++) {
            data[word] = (bytes[i] & 0xFF)
                    | ((bytes[i + 1] & 0xFF) << 8)
                    | ((bytes[i + 2] & 0xFF) << 16)
                    | ((bytes[i + 3] & 0xFF) << 24);
        }
        if (i < bytes.length) {
            int tail = bytes[i] & 0xFF;
            if (i + 1 < bytes.length) {
                tail |= (bytes[i + 1] & 0xFF) << 8;
            }
            if (i + 2 < bytes.length) {
                tail |= (bytes[i + 2] & 0xFF) << 16;
            }
            data[word] = tail;
        }
        return data;
    }

    private static byte[] unpackPlaintext(int[] data) {
        byte[] bytes = new byte[(data.length - 2) << 2];
        for (int word = 2, i = 0; word < data.length; word++, i += 4) {
            writeLeInt(bytes, i, data[word]);
        }
        return bytes;
    }

    private static String hexFromLeWords(byte[] buf) {
        char[] hex = new char[buf.length << 1];
        int p = 0;
        for (int i = 0; i < buf.length; i += 4) {
            p = writeWordHex(hex, p, readLeInt(buf, i));
        }
        return new String(hex);
    }

    private static int writeWordHex(char[] hex, int p, int value) {
        int b3 = (value >>> 24) & 0xFF;
        int b2 = (value >>> 16) & 0xFF;
        int b1 = (value >>> 8) & 0xFF;
        int b0 = value & 0xFF;
        hex[p++] = HEX_PAIR[b3 << 1];
        hex[p++] = HEX_PAIR[(b3 << 1) + 1];
        hex[p++] = HEX_PAIR[b2 << 1];
        hex[p++] = HEX_PAIR[(b2 << 1) + 1];
        hex[p++] = HEX_PAIR[b1 << 1];
        hex[p++] = HEX_PAIR[(b1 << 1) + 1];
        hex[p++] = HEX_PAIR[b0 << 1];
        hex[p++] = HEX_PAIR[(b0 << 1) + 1];
        return p;
    }

    private static int parseWord(String hex, int offset) {
        int d0 = hexValue(hex.charAt(offset));
        int d1 = hexValue(hex.charAt(offset + 1));
        int d2 = hexValue(hex.charAt(offset + 2));
        int d3 = hexValue(hex.charAt(offset + 3));
        int d4 = hexValue(hex.charAt(offset + 4));
        int d5 = hexValue(hex.charAt(offset + 5));
        int d6 = hexValue(hex.charAt(offset + 6));
        int d7 = hexValue(hex.charAt(offset + 7));
        if ((d0 | d1 | d2 | d3 | d4 | d5 | d6 | d7) < 0) {
            throw new IllegalArgumentException("Hex string contains a non-hex character.");
        }
        return (d0 << 28) | (d1 << 24) | (d2 << 20) | (d3 << 16)
                | (d4 << 12) | (d5 << 8) | (d6 << 4) | d7;
    }

    private static int terminatorIndex(byte[] bytes, int payloadOffset) {
        int end = bytes.length - 8;
        if (end < payloadOffset) {
            end = payloadOffset;
        }
        while (end < bytes.length && bytes[end] != 0) {
            end++;
        }
        return end;
    }

    private static int currentIv() {
        return (int) (System.currentTimeMillis() / 1000L);
    }

    private static int readLeInt(byte[] buf, int offset) {
        return (buf[offset] & 0xFF)
                | ((buf[offset + 1] & 0xFF) << 8)
                | ((buf[offset + 2] & 0xFF) << 16)
                | ((buf[offset + 3] & 0xFF) << 24);
    }

    private static void writeLeInt(byte[] buf, int offset, int value) {
        buf[offset] = (byte) value;
        buf[offset + 1] = (byte) (value >>> 8);
        buf[offset + 2] = (byte) (value >>> 16);
        buf[offset + 3] = (byte) (value >>> 24);
    }

    private static void requireEvenData(int[] data) {
        if (data == null || (data.length & 1) != 0) {
            throw new IllegalArgumentException("Data array must be non-null, have an even length.");
        }
    }

    private static void requireKey(int[] key) {
        if (key == null || key.length != 4) {
            throw new IllegalArgumentException("Key array must be non-null, length 4.");
        }
    }

    private static Charset charsetOf(String encoding) {
        if (DEFAULT_ENCODING.equals(encoding) || "ISO-8859-1".equalsIgnoreCase(encoding)) {
            return DEFAULT_CHARSET;
        }
        try {
            return Charset.forName(encoding);
        } catch (UnsupportedCharsetException e) {
            throw new IllegalArgumentException("Unsupported encoding: " + encoding, e);
        }
    }

    private static int hexValue(char ch) {
        return ch < HEX_VALUE.length ? HEX_VALUE[ch] : -1;
    }
}
