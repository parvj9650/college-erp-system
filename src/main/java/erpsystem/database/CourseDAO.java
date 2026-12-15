package erpsystem.database;

import erpsystem.AppException;
import erpsystem.model.Course;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class CourseDAO {
    private static final String SELECT = """
            SELECT c.course_id, c.course_code, c.course_name, c.credits, c.capacity, c.enrolled,
                   c.faculty_id, f.name AS faculty_name
            FROM courses c
            LEFT JOIN faculty f ON c.faculty_id = f.faculty_id
            """;
    // Counts the real rows, instead of adding or subtracting 1 and hoping it stays right.
    private static final String RECOUNT = """
            UPDATE courses
            SET enrolled = (SELECT COUNT(*) FROM enrollments WHERE enrollments.course_id = courses.course_id)
            """;
    private static final String DUPLICATE = "That course code is already in use.";

    private CourseDAO() {
    }

    private static Course read(ResultSet rs) throws SQLException {
        return new Course(rs.getInt("course_id"), rs.getString("course_code"), rs.getString("course_name"),
                rs.getInt("credits"), rs.getInt("capacity"), rs.getInt("enrolled"),
                rs.getObject("faculty_id", Integer.class), rs.getString("faculty_name"));
    }

    public static List<Course> listAll() throws SQLException, AppException {
        UserSession.requireLogin();
        return Database.query(CourseDAO::read, SELECT + "ORDER BY c.course_code");
    }

    /** The courses the logged-in faculty member teaches. */
    public static List<Course> taughtByMe() throws SQLException, AppException {
        UserSession.require(Role.FACULTY);
        return Database.query(CourseDAO::read,
                SELECT + "WHERE f.user_id = ? ORDER BY c.course_code", UserSession.userId());
    }

    /** The courses the logged-in student is registered for. */
    public static List<Course> myCourses() throws SQLException, AppException {
        UserSession.require(Role.STUDENT);
        return Database.query(CourseDAO::read, SELECT + """
                JOIN enrollments e ON e.course_id = c.course_id
                JOIN students s ON s.student_id = e.student_id
                WHERE s.user_id = ? ORDER BY c.course_code
                """, UserSession.userId());
    }

    public static void add(Course course) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        try (Connection conn = Database.getConnection()) {
            Database.update(conn, """
                    INSERT INTO courses (course_code, course_name, credits, capacity, enrolled, faculty_id)
                    VALUES (?, ?, ?, ?, 0, ?)
                    """, course.code(), course.name(), course.credits(), course.capacity(), course.facultyId());
        } catch (SQLException e) {
            Database.rethrow(e, DUPLICATE);
        }
    }

    public static void update(int courseId, Course course) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        try {
            Database.inTransaction(conn -> {
                lockCapacity(conn, courseId);
                int enrolled = Database.count(conn, "SELECT COUNT(*) FROM enrollments WHERE course_id = ?", courseId);
                if (course.capacity() < enrolled) {
                    throw new AppException("Capacity cannot be below " + enrolled
                            + ", the number of students already registered.");
                }
                ScheduleDAO.requireFacultyFree(conn, course.facultyId(), courseId);
                Database.update(conn, """
                        UPDATE courses
                        SET course_code = ?, course_name = ?, credits = ?, capacity = ?, faculty_id = ?
                        WHERE course_id = ?
                        """, course.code(), course.name(), course.credits(), course.capacity(),
                        course.facultyId(), courseId);
            });
        } catch (SQLException e) {
            Database.rethrow(e, DUPLICATE);
        }
    }

    /** Section allotment: gives an existing course to a faculty member. */
    public static void assignFaculty(String courseCode, Integer facultyId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        Database.inTransaction(conn -> {
            List<Integer> ids = Database.query(conn, rs -> rs.getInt(1),
                    "SELECT course_id FROM courses WHERE course_code = ? FOR UPDATE", courseCode);
            if (ids.isEmpty()) {
                throw new AppException("There is no course with the code " + courseCode + ".");
            }
            ScheduleDAO.requireFacultyFree(conn, facultyId, ids.get(0));
            Database.update(conn, "UPDATE courses SET faculty_id = ? WHERE course_id = ?", facultyId, ids.get(0));
        });
    }

    /** Deletes a course nobody is using. Courses with students or grades are kept, to protect the records. */
    public static void delete(int courseId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        Database.inTransaction(conn -> {
            lockCapacity(conn, courseId);
            int enrolled = Database.count(conn, "SELECT COUNT(*) FROM enrollments WHERE course_id = ?", courseId);
            int graded = Database.count(conn, "SELECT COUNT(*) FROM grades WHERE course_id = ?", courseId);
            if (enrolled > 0 || graded > 0) {
                throw new AppException("This course has students or grades, so it cannot be deleted.");
            }
            Database.update(conn, "DELETE FROM courses_schedule WHERE course_id = ?", courseId);
            Database.update(conn, "DELETE FROM courses WHERE course_id = ?", courseId);
        });
    }

    /** Reads the capacity and locks the course, so two students cannot take the same last seat. */
    static int lockCapacity(Connection conn, int courseId) throws SQLException, AppException {
        List<Integer> capacity = Database.query(conn, rs -> rs.getInt(1),
                "SELECT COALESCE(capacity, 60) FROM courses WHERE course_id = ? FOR UPDATE", courseId);
        if (capacity.isEmpty()) {
            throw new AppException("This course no longer exists.");
        }
        return capacity.get(0);
    }

    static void recountSeats(Connection conn, int courseId) throws SQLException {
        Database.update(conn, RECOUNT + "WHERE course_id = ?", courseId);
    }

    static void recountAllSeats(Connection conn) throws SQLException {
        Database.update(conn, RECOUNT);
    }
}
