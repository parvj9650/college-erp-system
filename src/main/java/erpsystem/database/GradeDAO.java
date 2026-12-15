package erpsystem.database;

import erpsystem.AppException;
import erpsystem.model.CourseGrade;
import erpsystem.model.CourseStats;
import erpsystem.model.Marks;
import erpsystem.model.StudentMarks;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Marks and grades. Only students who are still registered for a course are included. */
public final class GradeDAO {
    private GradeDAO() {
    }

    private static Marks readMarks(ResultSet rs) throws SQLException {
        return new Marks(
                rs.getObject("quiz_marks", Integer.class), rs.getObject("midterm_marks", Integer.class),
                rs.getObject("endsem_marks", Integer.class), rs.getObject("assignment_marks", Integer.class));
    }

    /** The logged-in student's own grades. */
    public static List<CourseGrade> myGrades() throws SQLException, AppException {
        UserSession.require(Role.STUDENT);
        return Database.query(rs -> new CourseGrade(
                        rs.getString("course_code"), rs.getString("course_name"), readMarks(rs),
                        rs.getObject("total_marks", Integer.class), rs.getString("letter_grade")),
                """
                SELECT c.course_code, c.course_name, g.quiz_marks, g.midterm_marks, g.endsem_marks,
                       g.assignment_marks, g.total_marks, g.letter_grade
                FROM students s
                JOIN enrollments e ON e.student_id = s.student_id
                JOIN grades g ON g.student_id = e.student_id AND g.course_id = e.course_id
                JOIN courses c ON c.course_id = g.course_id
                WHERE s.user_id = ?
                ORDER BY c.course_code
                """, UserSession.userId());
    }

    /** Everyone registered for one of the logged-in faculty member's courses. */
    public static List<StudentMarks> forCourse(int courseId) throws SQLException, AppException {
        UserSession.require(Role.FACULTY);
        try (Connection conn = Database.getConnection()) {
            requireMyCourse(conn, courseId);
            return Database.query(conn, rs -> new StudentMarks(
                            rs.getInt("student_id"), rs.getString("name"), rs.getString("roll_no"), readMarks(rs),
                            rs.getObject("total_marks", Integer.class), rs.getString("letter_grade")),
                    """
                    SELECT s.student_id, s.name, s.roll_no, g.quiz_marks, g.midterm_marks, g.endsem_marks,
                           g.assignment_marks, g.total_marks, g.letter_grade
                    FROM enrollments e
                    JOIN students s ON s.student_id = e.student_id
                    LEFT JOIN grades g ON g.student_id = e.student_id AND g.course_id = e.course_id
                    WHERE e.course_id = ?
                    ORDER BY s.roll_no
                    """, courseId);
        }
    }

    public static void save(int courseId, int studentId, Marks marks) throws SQLException, AppException {
        UserSession.require(Role.FACULTY);
        Database.inTransaction(conn -> {
            MaintenanceDAO.requireOff(conn);
            CourseDAO.lockCapacity(conn, courseId);
            requireMyCourse(conn, courseId);
            if (Database.count(conn, "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?",
                    studentId, courseId) == 0) {
                throw new AppException("This student is no longer registered for the course.");
            }
            int updated = Database.update(conn, """
                    UPDATE grades SET quiz_marks = ?, midterm_marks = ?, endsem_marks = ?, assignment_marks = ?,
                                      total_marks = ?, letter_grade = ?
                    WHERE student_id = ? AND course_id = ?
                    """, marks.quiz(), marks.midterm(), marks.endsem(), marks.assignment(),
                    marks.total(), marks.letter(), studentId, courseId);
            if (updated == 0) {
                Database.update(conn, """
                        INSERT INTO grades (quiz_marks, midterm_marks, endsem_marks, assignment_marks,
                                            total_marks, letter_grade, student_id, course_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                        """, marks.quiz(), marks.midterm(), marks.endsem(), marks.assignment(),
                        marks.total(), marks.letter(), studentId, courseId);
            }
        });
    }

    /** Class averages for each course the logged-in faculty member teaches. */
    public static List<CourseStats> classStats() throws SQLException, AppException {
        UserSession.require(Role.FACULTY);
        return Database.query(rs -> new CourseStats(
                        rs.getString("course_code"), rs.getString("course_name"),
                        rs.getObject("avg_quiz", Double.class), rs.getObject("avg_mid", Double.class),
                        rs.getObject("avg_end", Double.class), rs.getObject("avg_assign", Double.class),
                        rs.getObject("avg_total", Double.class)),
                """
                SELECT c.course_code, c.course_name,
                       AVG(g.quiz_marks) AS avg_quiz, AVG(g.midterm_marks) AS avg_mid,
                       AVG(g.endsem_marks) AS avg_end, AVG(g.assignment_marks) AS avg_assign,
                       AVG(g.total_marks) AS avg_total
                FROM courses c
                JOIN faculty f ON f.faculty_id = c.faculty_id
                JOIN enrollments e ON e.course_id = c.course_id
                JOIN grades g ON g.student_id = e.student_id AND g.course_id = e.course_id
                WHERE f.user_id = ?
                GROUP BY c.course_id, c.course_code, c.course_name
                ORDER BY c.course_code
                """, UserSession.userId());
    }

    private static void requireMyCourse(Connection conn, int courseId) throws SQLException, AppException {
        if (Database.count(conn, """
                SELECT COUNT(*) FROM courses c JOIN faculty f ON f.faculty_id = c.faculty_id
                WHERE c.course_id = ? AND f.user_id = ?
                """, courseId, UserSession.userId()) == 0) {
            throw new AppException("You can only grade courses that you teach.");
        }
    }
}
