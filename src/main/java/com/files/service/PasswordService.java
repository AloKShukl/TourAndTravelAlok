package com.files.service;

import org.mindrot.jbcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

public final class PasswordService {

    private PasswordService() {
    }

    public static String hashPassword(String password) {

        if (password == null || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.indexOf('\0') >= 0) {
            throw new IllegalArgumentException(
                "Invalid password length or characters."
            );
        }

        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    public static boolean verifyPassword(
            String password, String hashedPassword) {

        if (password == null || hashedPassword == null
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.indexOf('\0') >= 0) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
