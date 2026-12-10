import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password hashing and field validation for the colon-separated text files.
 *
 * New passwords are stored as {@code sha256$<salt>$<hash>} (Base64 never
 * contains ':' so the file format is unchanged). Older plain-text entries are
 * still accepted so existing accounts keep working.
 */
public final class Credentials {
    private static final String PREFIX = "sha256$";
    private static final SecureRandom RANDOM = new SecureRandom();
    public static final String[] ACCOUNT_FILES = {"passenger_credentials.txt", "manager.txt", "Driver.txt"};

    private Credentials() {
    }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder b64 = Base64.getEncoder().withoutPadding();
        return PREFIX + b64.encodeToString(salt) + "$" + b64.encodeToString(digest(salt, password));
    }

    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        if (!stored.startsWith(PREFIX)) {
            // legacy plain-text entry
            return MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8), password.getBytes(StandardCharsets.UTF_8));
        }
        String[] parts = stored.substring(PREFIX.length()).split("\\$");
        if (parts.length != 2) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            return MessageDigest.isEqual(expected, digest(salt, password));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] digest(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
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
