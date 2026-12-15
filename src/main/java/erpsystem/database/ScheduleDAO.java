package erpsystem.database;

import erpsystem.AppException;
import erpsystem.model.ClassTiming;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;

/** Class timings, and the checks that stop two classes from overlapping. */
public final class ScheduleDAO {
    private static final String SELECT = """
            SELECT cs.schedule_id, c.course_code, c.course_name, cs.day, cs.start_time, cs.end_time, cs.room
            FROM courses_schedule cs
            JOIN courses c ON c.course_id = cs.course_id
            """;

    private ScheduleDAO() {
    }

    private static ClassTiming read(ResultSet rs) throws SQLException {
        return new ClassTiming(rs.getInt("schedule_id"), rs.getString("course_code"), rs.getString("course_name"),
                rs.getString("day"), rs.getObject("start_time", LocalTime.class),
                rs.getObject("end_time", LocalTime.class), rs.getString("room"));
    }

    /** The logged-in student's week, in order. */
    public static List<ClassTiming> myTimeTable() throws SQLException, AppException {
        UserSession.require(Role.STUDENT);
        List<ClassTiming> week = Database.query(ScheduleDAO::read, SELECT + """
                JOIN enrollments e ON e.course_id = cs.course_id
                JOIN students s ON s.student_id = e.student_id
                WHERE s.user_id = ?
                """, UserSession.userId());
        week.sort(ClassTiming.WEEK_ORDER);
        return week;
    }

    public static List<ClassTiming> forCourse(int courseId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        List<ClassTiming> week = Database.query(ScheduleDAO::read, SELECT + "WHERE cs.course_id = ?", courseId);
        week.sort(ClassTiming.WEEK_ORDER);
        return week;
    }

    public static void add(int courseId, ClassTiming timing) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        Database.inTransaction(conn -> {
            CourseDAO.lockCapacity(conn, courseId);
            List<String> clash = Database.query(conn, rs -> rs.getString(1), """
                    SELECT c.course_code
                    FROM courses_schedule cs
                    JOIN courses c ON c.course_id = cs.course_id
                    WHERE cs.day = ? AND cs.start_time < ? AND cs.end_time > ?
                      AND (cs.course_id = ? OR cs.room = ?
                           OR c.faculty_id = (SELECT faculty_id FROM courses WHERE course_id = ?))
                    """, timing.day(), timing.end(), timing.start(), courseId, timing.room(), courseId);
            if (!clash.isEmpty()) {
                throw new AppException("This clashes with " + clash.get(0)
                        + ": the room, the faculty member or the course is already busy then.");
            }
            int students = Database.count(conn, """
                    SELECT COUNT(DISTINCT mine.student_id)
                    FROM enrollments mine
                    JOIN enrollments other ON other.student_id = mine.student_id
                    JOIN courses_schedule cs ON cs.course_id = other.course_id
                    WHERE mine.course_id = ? AND cs.day = ? AND cs.start_time < ? AND cs.end_time > ?
                    """, courseId, timing.day(), timing.end(), timing.start());
            if (students > 0) {
                throw new AppException(students + " registered student(s) already have another class at that time.");
            }
            Database.update(conn, """
                    INSERT INTO courses_schedule (course_id, day, start_time, end_time, room)
                    VALUES (?, ?, ?, ?, ?)
                    """, courseId, timing.day(), timing.start(), timing.end(), timing.room());
        });
    }

    public static void delete(int timingId) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        try (Connection conn = Database.getConnection()) {
            Database.update(conn, "DELETE FROM courses_schedule WHERE schedule_id = ?", timingId);
        }
    }

    /** Stops a student from registering for a course that overlaps one they already have. */
    static void requireStudentFree(Connection conn, int studentId, int courseId) throws SQLException, AppException {
        List<String> clash = Database.query(conn,
                rs -> rs.getString("course_code") + " on " + rs.getString("day"), """
                SELECT c.course_code, mine.day
                FROM enrollments e
                JOIN courses_schedule mine ON mine.course_id = e.course_id
                JOIN courses c ON c.course_id = mine.course_id
                JOIN courses_schedule wanted ON wanted.day = mine.day
                     AND wanted.start_time < mine.end_time AND wanted.end_time > mine.start_time
                WHERE e.student_id = ? AND wanted.course_id = ?
                """, studentId, courseId);
        if (!clash.isEmpty()) {
            throw new AppException("This course clashes with " + clash.get(0) + " in your time table.");
        }
    }

    /** Stops an admin from giving a faculty member two courses at the same time. */
    static void requireFacultyFree(Connection conn, Integer facultyId, int courseId)
            throws SQLException, AppException {
        if (facultyId == null) {
            return;
        }
        List<String> clash = Database.query(conn,
                rs -> rs.getString("course_code") + " on " + rs.getString("day"), """
                SELECT c.course_code, theirs.day
                FROM courses c
                JOIN courses_schedule theirs ON theirs.course_id = c.course_id
                JOIN courses_schedule wanted ON wanted.day = theirs.day
                     AND wanted.start_time < theirs.end_time AND wanted.end_time > theirs.start_time
                WHERE c.faculty_id = ? AND c.course_id <> ? AND wanted.course_id = ?
                """, facultyId, courseId, courseId);
        if (!clash.isEmpty()) {
            throw new AppException("This faculty member already teaches " + clash.get(0) + " at the same time.");
        }
    }
}
