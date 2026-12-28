package com.appsbj.sigan.util.encrypt;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TEAEncryptionTest {

    @Test
    void encryptThenDecryptRestoresPlaintext() throws Exception {
        String plain = "XrSigan-core";
        String encrypted = TEAEncryption.encryptStatic(plain);
        assertTrue(encrypted.matches("[0-9a-f]+"));
        assertEquals(0, encrypted.length() % 8);
        assertEquals(plain, TEAEncryption.decryptStatic(encrypted));
    }

    @Test
    void emptyAndAlignedPlaintextStillRoundTrip() throws Exception {
        assertEquals("", TEAEncryption.decryptStatic(TEAEncryption.encryptStatic("")));
        assertEquals("12345678", TEAEncryption.decryptStatic(TEAEncryption.encryptStatic("12345678")));
    }

    @Test
    void instanceApiUsesConfiguredKey() throws Exception {
        TEAEncryption encryption = new TEAEncryption();
        encryption.setKey(new int[]{1, 2, 3, 4});
        String encrypted = encryption.encrypt("secret");
        assertEquals("secret", encryption.decrypt(encrypted));
        assertNotEquals(encrypted, TEAEncryption.encryptStatic("secret"));
    }

    @Test
    void hexHelpersRoundTripWords() {
        int[] words = {0x01020304, 0xA0B0C0D0};
        String hex = TEAEncryption.toHexStringFromIntArray(words);
        assertEquals("01020304a0b0c0d0", hex);
        assertEquals(words[0], TEAEncryption.toIntArrayFromHexString(hex)[0]);
        assertEquals(words[1], TEAEncryption.toIntArrayFromHexString(hex)[1]);
    }

    @Test
    void rejectsInvalidKeyAndCiphertext() {
        TEAEncryption encryption = new TEAEncryption();
        assertThrows(EncryptionException.class, () -> encryption.setKey(new int[]{1, 2, 3}));
        assertThrows(EncryptionException.class, () -> TEAEncryption.decryptStatic("abc"));
        assertThrows(IllegalArgumentException.class, () -> TEAEncryption.toIntArrayFromHexString("xyz"));
    }
}
