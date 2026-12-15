package erpsystem.security;

import erpsystem.AppException;
import erpsystem.database.Database;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Checks a username and password, and locks the account after too many wrong tries. */
public final class LoginService {
    public static final int MAX_ATTEMPTS = 5;
    public static final int LOCK_MINUTES = 10;

    private static final String WRONG = "Invalid username or password!";
    // Checked when the username does not exist, so both cases take the same time
    // and nobody can find valid usernames by timing the reply.
    private static final String DUMMY_HASH = Passwords.hash("no-such-user");

    private LoginService() {
    }

    private record Account(int id, String username, String stored, Role role, boolean locked) {
    }

    /** Starts a session, or throws an AppException that says why not. */
    public static void login(String username, String password) throws SQLException, AppException {
        UserSession.clear();
        try (Connection conn = Database.getConnection()) {
            List<Account> found = Database.query(conn, rs -> new Account(
                            rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                            Role.fromLabel(rs.getString("role")), rs.getBoolean("is_locked")),
                    """
                    SELECT id, username, password_hash, role, locked_until > CURRENT_TIMESTAMP AS is_locked
                    FROM users_auth WHERE username = ?
                    """, username.trim());

            if (found.isEmpty()) {
                Passwords.matches(password, DUMMY_HASH);
                throw new AppException(WRONG);
            }
            Account account = found.get(0);
            if (account.locked()) {
                throw new AppException("Too many wrong passwords. This account is locked for "
                        + LOCK_MINUTES + " minutes.");
            }
            if (!Passwords.matches(password, account.stored())) {
                recordFailure(conn, account.id());
                throw new AppException(WRONG);
            }

            Database.update(conn,
                    "UPDATE users_auth SET failed_attempts = 0, locked_until = NULL WHERE id = ?", account.id());
            if (!Passwords.isHashed(account.stored())) {
                Database.update(conn, "UPDATE users_auth SET password_hash = ? WHERE id = ?",
                        Passwords.hash(password), account.id());
            }
            UserSession.start(account.id(), account.username(), account.role());
        }
    }

    private static void recordFailure(Connection conn, int userId) throws SQLException {
        Database.update(conn,
                "UPDATE users_auth SET failed_attempts = failed_attempts + 1 WHERE id = ?", userId);
        Database.update(conn, """
                UPDATE users_auth
                SET failed_attempts = 0, locked_until = TIMESTAMPADD(MINUTE, ?, CURRENT_TIMESTAMP)
                WHERE id = ? AND failed_attempts >= ?
                """, LOCK_MINUTES, userId, MAX_ATTEMPTS);
    }
}
