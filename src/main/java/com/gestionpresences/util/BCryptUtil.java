package com.gestionpresences.util;

import org.mindrot.jbcrypt.BCrypt;

public class BCryptUtil {

    private static final int ROUNDS = 12;

    public static String hashPassword(String plainText) {
        return BCrypt.hashpw(plainText, BCrypt.gensalt(ROUNDS));
    }

    public static boolean checkPassword(String plainText, String hashed) {
        return BCrypt.checkpw(plainText, hashed);
    }
}
