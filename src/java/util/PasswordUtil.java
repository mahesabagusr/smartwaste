package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Salted password hashing helper.
 *
 * <p>Uses SHA-256 with a per-password random salt. Stored format is
 * {@code base64(salt):base64(hash)}. This relies only on the JDK so the
 * Ant project needs no extra dependency. For production-grade security a
 * dedicated KDF (bcrypt/scrypt/argon2) would be preferable, but that would
 * require adding an external library.</p>
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SALT_LENGTH = 16;
    private static final String ALGORITHM = "SHA-256";
    private static final String SEPARATOR = ":";

    private PasswordUtil() {
        // Prevent instantiation.
    }

    /**
     * Hashes a plain-text password with a freshly generated salt.
     *
     * @param plainPassword the raw password
     * @return storable string {@code base64(salt):base64(hash)}
     */
    public static String hash(String plainPassword) {
        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] hash = digest(plainPassword, salt);
        return Base64.getEncoder().encodeToString(salt)
                + SEPARATOR
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a plain-text password against a stored hash.
     *
     * @param plainPassword the raw password to check
     * @param stored        the stored {@code salt:hash} string
     * @return {@code true} if the password matches
     */
    public static boolean verify(String plainPassword, String stored) {
        if (plainPassword == null || stored == null || !stored.contains(SEPARATOR)) {
            return false;
        }
        String[] parts = stored.split(SEPARATOR, 2);
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = digest(plainPassword, salt);
        return MessageDigest.isEqual(expected, actual);
    }

    private static byte[] digest(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            // SHA-256 is guaranteed to be available on every JVM.
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
