package erpsystem.database;

import erpsystem.AppException;
import erpsystem.model.StudentProfile;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public final class StudentDAO {
    private StudentDAO() {
    }

    public static Optional<StudentProfile> myProfile() throws SQLException, AppException {
        UserSession.require(Role.STUDENT);
        return byUserId(UserSession.userId());
    }

    public static Optional<StudentProfile> find(int userId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        return byUserId(userId);
    }

    private static Optional<StudentProfile> byUserId(int userId) throws SQLException, AppException {
        return Database.query(rs -> new StudentProfile(
                        rs.getString("roll_no"), rs.getString("name"), rs.getString("program"),
                        rs.getInt("year"), rs.getString("email"), rs.getString("phone")),
                "SELECT roll_no, name, program, year, email, phone FROM students WHERE user_id = ?", userId)
                .stream().findFirst();
    }

    public static void update(int userId, StudentProfile student) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        try (Connection conn = Database.getConnection()) {
            Database.update(conn, """
                    UPDATE students SET roll_no = ?, name = ?, program = ?, year = ?, email = ?, phone = ?
                    WHERE user_id = ?
                    """, student.rollNo(), student.name(), student.program(), student.year(),
                    student.email(), student.phone(), userId);
        } catch (SQLException e) {
            Database.rethrow(e, "That roll number is already in use.");
        }
    }

    static void insert(Connection conn, int userId, StudentProfile student) throws SQLException {
        Database.update(conn, """
                INSERT INTO students (roll_no, name, program, year, email, phone, user_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, student.rollNo(), student.name(), student.program(), student.year(),
                student.email(), student.phone(), userId);
    }

    /** Finds the student and locks the row, so two windows cannot register the same student at once. */
    static int lockStudentId(Connection conn, int userId) throws SQLException, AppException {
        List<Integer> ids = Database.query(conn, rs -> rs.getInt(1),
                "SELECT student_id FROM students WHERE user_id = ? FOR UPDATE", userId);
        if (ids.isEmpty()) {
            throw new AppException("Student record not found!");
        }
        return ids.get(0);
    }
}
