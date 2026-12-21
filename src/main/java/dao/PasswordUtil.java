package dao;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private PasswordUtil() {
    }

    public static String generateSalt() {
    	// Generate a cryptographically secure random salt.
        byte[] salt = new byte[SALT_LENGTH];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);
        // Encode the salt as Base64
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(
            String password,
            String salt,
            int iterations,
            int keyLength) throws GeneralSecurityException {
    	// Decode the stored Base64 salt into bytes
        byte[] saltBytes = Base64.getDecoder().decode(salt);
        // Configure password hashing with the supplied salt and parameters
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                saltBytes,
                iterations,
                keyLength);
        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verifyPassword(
            String password,
            String storedHash,
            String storedSalt,
            int iterations,
            int keyLength) throws GeneralSecurityException {
        String hash = hashPassword(
                password,
                storedSalt,
                iterations,
                keyLength);
        return java.security.MessageDigest.isEqual(
                Base64.getDecoder().decode(storedHash),
                Base64.getDecoder().decode(hash));
    }
}