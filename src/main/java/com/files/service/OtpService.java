package com.files.service;

import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import javax.servlet.http.HttpSession;

public final class OtpService {

    private static final SecureRandom RANDOM =
        new SecureRandom();

    private static final long EXPIRY =
        5 * 60 * 1000L;

    private static final int MAX_ATTEMPTS = 5;

    private OtpService() {
    }

    private static final class Challenge {

        private final String otp;
        private final String email;
        private final long expiresAt;
        private int attempts;

        private Challenge(String otp, String email) {
            this.otp = otp;
            this.email = email;
            this.expiresAt =
                System.currentTimeMillis() + EXPIRY;
        }
    }

    public static String generateOtp(
            HttpSession session,
            String purpose,
            String email) {

        String otp = String.valueOf(
            100000 + RANDOM.nextInt(900000)
        );

        synchronized (session) {
            session.setAttribute(
                "OTP_" + purpose,
                new Challenge(otp, email)
            );
        }

        return otp;
    }

    public static boolean verifyOtp(
            HttpSession session,
            String purpose,
            String email,
            String enteredOtp) {

        if (session == null) {
            return false;
        }

        String key = "OTP_" + purpose;

        synchronized (session) {

            Challenge challenge =
                (Challenge) session.getAttribute(key);

            if (challenge == null) {
                return false;
            }

            if (System.currentTimeMillis()
                    >= challenge.expiresAt
                    || challenge.attempts >= MAX_ATTEMPTS) {

                session.removeAttribute(key);
                return false;
            }

            challenge.attempts++;

            boolean valid =
                email != null
                && email.equals(challenge.email)
                && enteredOtp != null
                && enteredOtp.matches("[0-9]{6}")
                && MessageDigest.isEqual(
                    challenge.otp.getBytes(
                        StandardCharsets.UTF_8),
                    enteredOtp.getBytes(
                        StandardCharsets.UTF_8)
                );

            if (valid
                    || challenge.attempts >= MAX_ATTEMPTS) {
                session.removeAttribute(key);
            }

            return valid;
        }
    }

    public static void clearOtp(
            HttpSession session,
            String purpose) {

        if (session != null) {
            synchronized (session) {
                session.removeAttribute("OTP_" + purpose);
            }
        }
    }
}
