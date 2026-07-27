package com.meroidea.atm.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Small helper responsible for turning a plain PIN into a salted hash and for
 * verifying candidates against a stored hash.
 *
 * <p>This is intentionally lightweight: it demonstrates the principle of never
 * persisting secrets in clear text while keeping the project dependency free.
 * A production system would use a purpose built password hashing function such
 * as PBKDF2, bcrypt or Argon2.
 */
final class PinSecurity {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;

    private PinSecurity() {
    }

    /**
     * Produces a {@code salt:hash} token for the supplied PIN.
     */
    static String hash(String pin) {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] digest = digest(pin, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(digest);
    }

    /**
     * @return {@code true} when the candidate PIN reproduces the stored hash.
     */
    static boolean matches(String candidate, String stored) {
        if (candidate == null || stored == null) {
            return false;
        }
        String[] parts = stored.split(":");
        if (parts.length != 2) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = digest(candidate, salt);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] digest(String pin, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            return md.digest(pin.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ALGORITHM + " is required but unavailable", e);
        }
    }
}
