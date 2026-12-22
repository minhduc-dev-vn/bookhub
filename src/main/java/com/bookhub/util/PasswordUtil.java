package com.bookhub.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Random;

public class PasswordUtil {

    private static final int SALT_BYTES = 32;
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final String DELIMITER = "$";

    private PasswordUtil() {
    }

    public static String getSalt() {
        Random random = new SecureRandom();
        byte[] saltBytes = new byte[SALT_BYTES];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    public static String hashPassword(String password) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.reset();
        md.update(password.getBytes(StandardCharsets.UTF_8));
        byte[] mdArray = md.digest();
        StringBuilder sb = new StringBuilder(mdArray.length * 2);
        for (byte b : mdArray) {
            int v = b & 0xff;
            if (v < 16) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(v));
        }
        return sb.toString();
    }

    public static String hashAndSaltPassword(String password) throws NoSuchAlgorithmException {
        String salt = getSalt();
        String hash = hashPassword(password + salt);
        return salt + DELIMITER + hash;
    }

    public static boolean verifyPassword(String rawPassword, String storedPasswordHash) {
        if (rawPassword == null || storedPasswordHash == null) {
            return false;
        }
        int sepIndex = storedPasswordHash.indexOf(DELIMITER);
        if (sepIndex <= 0 || sepIndex == storedPasswordHash.length() - 1) {
            return false;
        }
        String salt = storedPasswordHash.substring(0, sepIndex);
        String expectedHash = storedPasswordHash.substring(sepIndex + 1);
        try {
            String actualHash = hashPassword(rawPassword + salt);
            return MessageDigest.isEqual(
                    expectedHash.getBytes(StandardCharsets.UTF_8),
                    actualHash.getBytes(StandardCharsets.UTF_8)
            );
        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }

    public static void checkPasswordStrength(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự.");
        }
    }
}
