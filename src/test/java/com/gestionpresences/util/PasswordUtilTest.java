package com.gestionpresences.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void testGenerateSalt() {
        String salt1 = PasswordUtil.generateSalt();
        String salt2 = PasswordUtil.generateSalt();
        assertNotNull(salt1);
        assertNotNull(salt2);
        assertEquals(32, salt1.length()); // 16 bytes = 32 hex chars
        assertNotEquals(salt1, salt2);
    }

    @Test
    void testHashPassword() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("monMotDePasse", salt);
        assertNotNull(hash);
        assertEquals(64, hash.length()); // SHA-256 = 32 bytes = 64 hex chars
    }

    @Test
    void testCheckPasswordValid() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("admin123", salt);
        assertTrue(PasswordUtil.checkPassword("admin123", hash, salt));
    }

    @Test
    void testCheckPasswordInvalid() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword("admin123", salt);
        assertFalse(PasswordUtil.checkPassword("mauvaisMotDePasse", hash, salt));
    }

    @Test
    void testSameSaltSameHash() {
        String salt = PasswordUtil.generateSalt();
        String hash1 = PasswordUtil.hashPassword("test", salt);
        String hash2 = PasswordUtil.hashPassword("test", salt);
        assertEquals(hash1, hash2);
    }

    @Test
    void testDifferentSaltDifferentHash() {
        String salt1 = PasswordUtil.generateSalt();
        String salt2 = PasswordUtil.generateSalt();
        String hash1 = PasswordUtil.hashPassword("test", salt1);
        String hash2 = PasswordUtil.hashPassword("test", salt2);
        assertNotEquals(hash1, hash2);
    }
}
