package com.appsbj.sigan.security.password;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnhancedPasswordEncoderTest {

    private final EnhancedPasswordEncoder encoder = new EnhancedPasswordEncoder(4);

    @Test
    void sha256HelpersRecognizeFrontendHashes() {
        String hash = EnhancedPasswordEncoder.sha256("aaaaaa");
        assertEquals(64, hash.length());
        assertTrue(EnhancedPasswordEncoder.isSha256Hash(hash));
        assertFalse(EnhancedPasswordEncoder.isSha256Hash("aaaaaa"));
        assertFalse(EnhancedPasswordEncoder.isSha256Hash(null));
        assertNull(EnhancedPasswordEncoder.sha256(null));
    }

    @Test
    void encodesPlainAndSha256InputAndMatchesBoth() {
        String encodedPlain = encoder.encode("secret");
        String encodedHash = encoder.encode(EnhancedPasswordEncoder.sha256("secret"));
        assertTrue(encoder.matches("secret", encodedPlain));
        assertTrue(encoder.matches(EnhancedPasswordEncoder.sha256("secret"), encodedPlain));
        assertTrue(encoder.matches("secret", encodedHash));
        assertFalse(encoder.matches("other", encodedPlain));
        assertFalse(encoder.matches(null, encodedPlain));
        assertNull(encoder.encode(null));
    }

    @Test
    void bcryptStringsAreRehashedInsteadOfReturnedAsIs() {
        String first = encoder.encode("secret");
        String second = encoder.encode(first);
        assertNotEquals(first, second);
        assertTrue(second.startsWith("$2"));
        assertFalse(encoder.matches("secret", second));
    }
}
