package com.gestionpresences.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * Hachage des mots de passe avec PBKDF2-HMAC-SHA256.
 *
 * Format stocke dans mot_de_passe : "pbkdf2$<iterations>$<hash hex>" (le sel reste dans la colonne sel).
 * Les anciens hash (SHA-256 simple, sans prefixe) sont encore acceptes a la connexion,
 * puis remplaces par un hash PBKDF2 (voir AuthService).
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
    private static final String PREFIXE = "pbkdf2$";
    /** Nombre d'iterations recommande par l'OWASP pour PBKDF2-HMAC-SHA256. */
    static final int ITERATIONS = 210_000;
    private static final int TAILLE_CLE_BITS = 256;

    private PasswordUtil() {}

    public static String generateSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return bytesToHex(salt);
    }

    public static String hashPassword(String password, String salt) {
        byte[] hash = pbkdf2(password, hexToBytes(salt), ITERATIONS);
        return PREFIXE + ITERATIONS + "$" + bytesToHex(hash);
    }

    public static boolean checkPassword(String password, String storedHash, String storedSalt) {
        if (password == null || storedHash == null || storedSalt == null) return false;
        try {
            byte[] attendu;
            byte[] calcule;
            if (storedHash.startsWith(PREFIXE)) {
                String[] parties = storedHash.split("\\$");
                if (parties.length != 3) return false;
                int iterations = Integer.parseInt(parties[1]);
                attendu = hexToBytes(parties[2]);
                calcule = pbkdf2(password, hexToBytes(storedSalt), iterations);
            } else {
                attendu = hexToBytes(storedHash);
                calcule = sha256Ancien(password, storedSalt);
            }
            // Comparaison en temps constant
            return MessageDigest.isEqual(attendu, calcule);
        } catch (IllegalArgumentException e) {
            return false; // hash ou sel mal forme en base
        }
    }

    /** Vrai si le hash stocke doit etre recalcule (ancien SHA-256 ou nombre d'iterations depasse). */
    public static boolean needsRehash(String storedHash) {
        return storedHash == null || !storedHash.startsWith(PREFIXE + ITERATIONS + "$");
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        char[] chars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, iterations, TAILLE_CLE_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHME).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(ALGORITHME + " non disponible", e);
        } finally {
            spec.clearPassword();
            Arrays.fill(chars, '\0');
        }
    }

    /** Ancien algorithme (SHA-256 simple), garde uniquement pour verifier les comptes existants. */
    private static byte[] sha256Ancien(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(hexToBytes(salt));
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("SHA-256 non disponible", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static byte[] hexToBytes(String hex) {
        if (hex.length() % 2 != 0) throw new IllegalArgumentException("Hexadecimal invalide");
        byte[] data = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            int haut = Character.digit(hex.charAt(i), 16);
            int bas = Character.digit(hex.charAt(i + 1), 16);
            if (haut < 0 || bas < 0) throw new IllegalArgumentException("Hexadecimal invalide");
            data[i / 2] = (byte) ((haut << 4) + bas);
        }
        return data;
    }
}
