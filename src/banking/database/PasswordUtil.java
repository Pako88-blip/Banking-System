
package banking.database;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    // GENERATE A RANDOM SALT
    public static String generateSalt() {

        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // HASH A PASSWORD
    public static String hashPassword(String password, String salt) {

        if (password == null || salt == null) {
            throw new IllegalArgumentException(
                "Password and salt cannot be null."
            );
        }

        byte[] saltBytes = Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            saltBytes,
            ITERATIONS,
            KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                "Unable to hash password.", exception
            );

        } finally {
            spec.clearPassword();
        }
    }

    // VERIFY A PASSWORD
    public static boolean verifyPassword(
            String password,
            String storedHash,
            String storedSalt) {

        if (password == null || storedHash == null || storedSalt == null) {
            return false;
        }

        try {
            String calculatedHash = hashPassword(password, storedSalt);

            byte[] expected = Base64.getDecoder().decode(storedHash);
            byte[] actual = Base64.getDecoder().decode(calculatedHash);

            return MessageDigest.isEqual(expected, actual);

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}

