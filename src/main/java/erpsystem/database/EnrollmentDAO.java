package erpsystem.database;

import erpsystem.AppException;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.SQLException;

/** Registering for courses and dropping them. */
public final class EnrollmentDAO {
    public static final int MAX_COURSES = 5;

    private EnrollmentDAO() {
    }

    public static void register(int courseId) throws SQLException, AppException {
        UserSession.require(Role.STUDENT);
        register(UserSession.userId(), courseId);
    }

    /** All the checks and the insert run in one transaction, with the student and the course locked. */
    static void register(int userId, int courseId) throws SQLException, AppException {
        Database.inTransaction(conn -> {
            MaintenanceDAO.requireOff(conn);
            int studentId = StudentDAO.lockStudentId(conn, userId);
            int capacity = CourseDAO.lockCapacity(conn, courseId);

            if (Database.count(conn, "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND course_id = ?",
                    studentId, courseId) > 0) {
                throw new AppException("You are already registered for this course!");
            }
            if (Database.count(conn, "SELECT COUNT(*) FROM enrollments WHERE student_id = ?", studentId)
                    >= MAX_COURSES) {
                throw new AppException("You cannot register for more than " + MAX_COURSES + " courses!");
            }
            if (Database.count(conn, "SELECT COUNT(*) FROM enrollments WHERE course_id = ?", courseId) >= capacity) {
                throw new AppException("No seats available! Course is full.");
            }
            ScheduleDAO.requireStudentFree(conn, studentId, courseId);

            Database.update(conn, "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)",
                    studentId, courseId);
            CourseDAO.recountSeats(conn, courseId);
        });
    }

    public static void drop(int courseId) throws SQLException, AppException {
        UserSession.require(Role.STUDENT);
        int userId = UserSession.userId();
        Database.inTransaction(conn -> {
            MaintenanceDAO.requireOff(conn);
            int studentId = StudentDAO.lockStudentId(conn, userId);
            CourseDAO.lockCapacity(conn, courseId);

            // Otherwise a student could hide a bad grade by dropping the course.
            if (Database.count(conn, """
                    SELECT COUNT(*) FROM grades
                    WHERE student_id = ? AND course_id = ? AND letter_grade IS NOT NULL
                    """, studentId, courseId) > 0) {
                throw new AppException("This course already has a final grade, so it cannot be dropped.");
            }
            if (Database.update(conn, "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?",
                    studentId, courseId) == 0) {
                throw new AppException("You are not registered for this course.");
            }
            CourseDAO.recountSeats(conn, courseId);
        });
    }
}
