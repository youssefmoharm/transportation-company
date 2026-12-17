import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing and field validation for the colon-separated text files.
 *
 * Passwords are stored as {@code pbkdf2$<iterations>$<salt>$<hash>} using
 * PBKDF2-HMAC-SHA256 with a random salt. Base64 never contains ':' so the
 * file format is unchanged. Plain-text entries are never accepted.
 */
public final class Credentials {
    private static final String PREFIX = "pbkdf2$";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final String[] ACCOUNT_FILES = {"passenger_credentials.txt", "manager.txt", "Driver.txt"};

    private Credentials() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder b64 = Base64.getEncoder().withoutPadding();
        return PREFIX + ITERATIONS + "$" + b64.encodeToString(salt) + "$"
                + b64.encodeToString(derive(password, salt, ITERATIONS));
    }

    public static boolean matches(String password, String stored) {
        if (password == null || stored == null || !stored.startsWith(PREFIX)) {
            return false;
        }
        String[] parts = stored.substring(PREFIX.length()).split("\\$");
        if (parts.length != 3) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[0]);
            if (iterations < 1) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            return MessageDigest.isEqual(expected, derive(password, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 not available", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** A value is safe to store if it is non-blank and cannot break the ':'-separated format. */
    public static boolean isSafeField(String value) {
        return value != null && !value.isBlank() && value.indexOf(':') < 0
                && value.indexOf('\n') < 0 && value.indexOf('\r') < 0;
    }

    /** True if the username is already used in any account file. */
    public static boolean usernameTaken(String username) {
        return valueInColumn(username, 0);
    }

    /** True if the ID is already used in any account file. */
    public static boolean idTaken(String id) {
        return valueInColumn(id, 2);
    }

    private static boolean valueInColumn(String value, int column) {
        for (String file : ACCOUNT_FILES) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(":");
                    if (parts.length > column && parts[column].equalsIgnoreCase(value)) {
                        return true;
                    }
                }
            } catch (IOException ignored) {
                // a missing file simply has no accounts yet
            }
        }
        return false;
    }
}
