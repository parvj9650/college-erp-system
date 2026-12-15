package erpsystem.security;

import erpsystem.AppException;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Password rules and hashing. Passwords are stored only as BCrypt hashes. */
public final class Passwords {
    public static final String RULES = "At least 8 characters, with a letter and a number.";

    private static final int COST = 12;
    private static final int MIN_LENGTH = 8;
    private static final int MAX_BYTES = 72; // BCrypt ignores everything after 72 bytes

    private Passwords() {
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(COST));
    }

    /** False for rows from the first version of the app, which stored plain text. */
    public static boolean isHashed(String stored) {
        return stored.startsWith("$2");
    }

    public static boolean matches(String password, String stored) {
        if (!isHashed(stored)) {
            return MessageDigest.isEqual(
                    password.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
        }
        try {
            return BCrypt.checkpw(password, stored);
        } catch (IllegalArgumentException | StringIndexOutOfBoundsException damagedHash) {
            return false;
        }
    }

    public static void requireStrong(String username, String password) throws AppException {
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (password.length() < MIN_LENGTH || !hasLetter || !hasDigit) {
            throw new AppException("Password is too weak. " + RULES);
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new AppException("Password is too long. Use 72 characters or fewer.");
        }
        if (password.equalsIgnoreCase(username)) {
            throw new AppException("Password must not be the same as the username.");
        }
    }
}
