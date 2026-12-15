package erpsystem.database;

import erpsystem.AppException;
import erpsystem.model.FacultyChoice;
import erpsystem.model.FacultyProfile;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class FacultyDAO {
    private FacultyDAO() {
    }

    public static Optional<FacultyProfile> myProfile() throws SQLException, AppException {
        UserSession.require(Role.FACULTY);
        return byUserId(UserSession.userId());
    }

    public static Optional<FacultyProfile> find(int userId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        return byUserId(userId);
    }

    private static Optional<FacultyProfile> byUserId(int userId) throws SQLException, AppException {
        return Database.query(rs -> new FacultyProfile(
                        rs.getString("emp_id"), rs.getString("name"), rs.getString("department"),
                        rs.getString("email"), rs.getString("phone")),
                "SELECT emp_id, name, department, email, phone FROM faculty WHERE user_id = ?", userId)
                .stream().findFirst();
    }

    /** Everyone an admin can give a course to. */
    public static List<FacultyChoice> choices() throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        return Database.query(rs -> new FacultyChoice(
                        rs.getInt("faculty_id"), rs.getString("emp_id"), rs.getString("name")),
                "SELECT faculty_id, emp_id, name FROM faculty ORDER BY name, emp_id");
    }

    public static void update(int userId, FacultyProfile faculty) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        try (Connection conn = Database.getConnection()) {
            Database.update(conn, """
                    UPDATE faculty SET emp_id = ?, name = ?, department = ?, email = ?, phone = ?
                    WHERE user_id = ?
                    """, faculty.empId(), faculty.name(), faculty.department(),
                    faculty.email(), faculty.phone(), userId);
        } catch (SQLException e) {
            Database.rethrow(e, "That employee ID is already in use.");
        }
    }

    static void insert(Connection conn, int userId, FacultyProfile faculty) throws SQLException {
        Database.update(conn, """
                INSERT INTO faculty (emp_id, name, department, email, phone, user_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """, faculty.empId(), faculty.name(), faculty.department(),
                faculty.email(), faculty.phone(), userId);
    }
}
