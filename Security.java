
package com.abccompany;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class Security {

    public static String generateSalt() {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(
            String password, String salt) {

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            digest.update(
                Base64.getDecoder().decode(salt)
            );

            byte[] hashed = digest.digest(
                password.getBytes(
                    java.nio.charset.StandardCharsets.UTF_8
                )
            );

            return Base64.getEncoder()
                    .encodeToString(hashed);

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }

    public static boolean verifyPassword(
            String password,
            String salt,
            String savedHash) {

        String newHash = hashPassword(password, salt);

        return MessageDigest.isEqual(
            newHash.getBytes(),
            savedHash.getBytes()
        );
    }
}