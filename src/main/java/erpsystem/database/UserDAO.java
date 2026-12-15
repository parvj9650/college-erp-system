package erpsystem.database;

import erpsystem.AppException;
import erpsystem.model.FacultyProfile;
import erpsystem.model.NewLogin;
import erpsystem.model.StudentProfile;
import erpsystem.model.UserAccount;
import erpsystem.security.Passwords;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Accounts: creating, listing, resetting and deleting them. */
public final class UserDAO {
    private UserDAO() {
    }

    public static void requireUsernameFree(String username) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        try (Connection conn = Database.getConnection()) {
            if (Database.count(conn, "SELECT COUNT(*) FROM users_auth WHERE username = ?", username) > 0) {
                throw new AppException("That username is already taken.");
            }
        }
    }

    /** Saves the login and the student's details together, so one never exists without the other. */
    public static void createStudent(NewLogin login, StudentProfile student) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        create(login, "roll number", (conn, userId) -> StudentDAO.insert(conn, userId, student));
    }

    /** Saves the login and the faculty member's details together. */
    public static void createFaculty(NewLogin login, FacultyProfile faculty) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        create(login, "employee ID", (conn, userId) -> FacultyDAO.insert(conn, userId, faculty));
    }

    @FunctionalInterface
    private interface ProfileInsert {
        void run(Connection conn, int userId) throws SQLException;
    }

    private static void create(NewLogin login, String codeLabel, ProfileInsert insertProfile)
            throws SQLException, AppException {
        try {
            Database.inTransaction(conn -> {
                Database.update(conn, "INSERT INTO users_auth (username, password_hash, role) VALUES (?, ?, ?)",
                        login.username(), login.passwordHash(), login.role().toString());
                int userId = Database.query(conn, rs -> rs.getInt(1),
                        "SELECT id FROM users_auth WHERE username = ?", login.username()).get(0);
                insertProfile.run(conn, userId);
            });
        } catch (SQLException e) {
            Database.rethrow(e, "That username or " + codeLabel + " is already in use.");
        }
    }

    public static List<UserAccount> listAll() throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        return Database.query(rs -> new UserAccount(
                        rs.getInt("id"), rs.getString("username"), Role.fromLabel(rs.getString("role")),
                        rs.getString("full_name"), rs.getString("code"), rs.getBoolean("is_locked")),
                """
                SELECT u.id, u.username, u.role,
                       COALESCE(s.name, f.name) AS full_name,
                       COALESCE(s.roll_no, f.emp_id) AS code,
                       u.locked_until > CURRENT_TIMESTAMP AS is_locked
                FROM users_auth u
                LEFT JOIN students s ON s.user_id = u.id
                LEFT JOIN faculty f ON f.user_id = u.id
                ORDER BY u.role, u.username
                """);
    }

    /** Gives the user a new password and unlocks the account. */
    public static void resetPassword(UserAccount account, String password, String repeated)
            throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        savePassword(account.id(), account.username(), password, repeated);
    }

    public static void changeMyPassword(String current, String password, String repeated)
            throws SQLException, AppException {
        UserSession.requireLogin();
        try (Connection conn = Database.getConnection()) {
            if (UserSession.role() != Role.ADMIN) {
                MaintenanceDAO.requireOff(conn);
            }
            List<String> stored = Database.query(conn, rs -> rs.getString(1),
                    "SELECT password_hash FROM users_auth WHERE id = ?", UserSession.userId());
            if (stored.isEmpty() || !Passwords.matches(current, stored.get(0))) {
                throw new AppException("Your current password is not correct.");
            }
        }
        if (password.equals(current)) {
            throw new AppException("The new password must be different from the current one.");
        }
        savePassword(UserSession.userId(), UserSession.username(), password, repeated);
    }

    private static void savePassword(int userId, String username, String password, String repeated)
            throws SQLException, AppException {
        if (!password.equals(repeated)) {
            throw new AppException("The two passwords do not match.");
        }
        Passwords.requireStrong(username, password);
        try (Connection conn = Database.getConnection()) {
            Database.update(conn, """
                    UPDATE users_auth SET password_hash = ?, failed_attempts = 0, locked_until = NULL WHERE id = ?
                    """, Passwords.hash(password), userId);
        }
    }

    /** Deletes a student or faculty member. The database removes their details, enrollments and grades too. */
    public static void delete(int userId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        Database.inTransaction(conn -> {
            if (Database.update(conn, "DELETE FROM users_auth WHERE id = ? AND role <> 'Admin'", userId) == 0) {
                throw new AppException("Admin accounts cannot be deleted here.");
            }
            CourseDAO.recountAllSeats(conn);
        });
    }
}
