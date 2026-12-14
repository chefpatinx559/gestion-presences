package com.gestionpresences.util;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilTest {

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
        // Format : pbkdf2$<iterations>$<64 caracteres hex (256 bits)>
        assertTrue(hash.startsWith("pbkdf2$" + PasswordUtil.ITERATIONS + "$"));
        assertEquals(64, hash.substring(hash.lastIndexOf('$') + 1).length());
        assertFalse(PasswordUtil.needsRehash(hash));
    }

    @Test
    void testAncienHashSha256EncoreAccepte() throws Exception {
        String salt = PasswordUtil.generateSalt();
        String ancienHash = ancienSha256("admin123", salt);

        assertTrue(PasswordUtil.checkPassword("admin123", ancienHash, salt));
        assertFalse(PasswordUtil.checkPassword("mauvais", ancienHash, salt));
        assertTrue(PasswordUtil.needsRehash(ancienHash));
    }

    @Test
    void testHashMalFormeRefuseSansException() {
        assertFalse(PasswordUtil.checkPassword("x", "pbkdf2$abc$zz", "00"));
        assertFalse(PasswordUtil.checkPassword("x", "abc", "0"));
    }

    /** Reproduit l'ancien algorithme (SHA-256 simple) pour simuler un compte existant. */
    public static String ancienSha256(String password, String saltHex) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(HexFormat.of().parseHex(saltHex));
        return HexFormat.of().formatHex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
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
