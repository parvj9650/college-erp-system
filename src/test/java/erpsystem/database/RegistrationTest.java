package erpsystem.database;

import erpsystem.AppException;
import erpsystem.TestDatabase;
import erpsystem.model.Course;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Registering for courses and dropping them. */
class RegistrationTest extends TestDatabase {
    private static final int STUDENT1_USER = 2;
    private static final int STUDENT2_USER = 4;
    private static final int NETWORKS = 3;

    private static int seats(int courseId) throws Exception {
        return number("SELECT enrolled FROM courses WHERE course_id = ?", courseId);
    }

    private static List<String> myCodes() throws Exception {
        return CourseDAO.myCourses().stream().map(Course::code).toList();
    }

    /** The first version used "row number + 1" as the course id, so a gap in the ids picked the wrong course. */
    @Test
    void theChosenCourseIsRegisteredEvenWhenIdsHaveGaps() throws Exception {
        loginAdmin();
        CourseDAO.delete(5);
        CourseDAO.add(Course.fromForm("AAA100", "First in the list", "2", "10", null));

        loginStudent(1);
        Course firstRow = CourseDAO.listAll().get(0);
        assertEquals("AAA100", firstRow.code());
        EnrollmentDAO.register(firstRow.id());
        assertEquals(List.of("AAA100", "CSE101", "CSE201", "MTH101"), myCodes());
    }

    @Test
    void registeringAndDroppingKeepTheSeatCountRight() throws Exception {
        loginStudent(1);
        EnrollmentDAO.register(NETWORKS);
        assertEquals(1, seats(NETWORKS));
        assertRefused("already registered", () -> EnrollmentDAO.register(NETWORKS));
        assertEquals(1, seats(NETWORKS));

        EnrollmentDAO.drop(NETWORKS);
        assertEquals(0, seats(NETWORKS));
        assertRefused("not registered", () -> EnrollmentDAO.drop(NETWORKS));
        assertEquals(0, seats(NETWORKS));
    }

    @Test
    void aStudentCannotTakeMoreThanFiveCourses() throws Exception {
        loginStudent(1); // already has three
        EnrollmentDAO.register(NETWORKS);
        EnrollmentDAO.register(5);
        assertRefused("more than 5", () -> EnrollmentDAO.register(7));
        assertEquals(5, myCodes().size());
    }

    @Test
    void overlappingCoursesAreRefused() throws Exception {
        loginStudent(1);
        assertRefused("clashes with CSE201 on Tuesday", () -> EnrollmentDAO.register(6));
    }

    @Test
    void aCourseWithAFinalGradeCannotBeDropped() throws Exception {
        loginStudent(1);
        assertRefused("final grade", () -> EnrollmentDAO.drop(1));
        EnrollmentDAO.drop(2); // only some marks are in
        assertEquals(List.of("CSE101", "MTH101"), myCodes());
    }

    @Test
    void droppedCoursesLeaveTheGradesPageAndTheAverages() throws Exception {
        loginStudent(1);
        assertEquals(2, GradeDAO.myGrades().size());
        EnrollmentDAO.drop(2);
        assertEquals(1, GradeDAO.myGrades().size());
        loginFaculty(1);
        assertEquals(1, GradeDAO.classStats().size());
    }

    @Test
    void unknownCourseIsRefused() throws Exception {
        loginStudent(1);
        assertRefused("no longer exists", () -> EnrollmentDAO.register(999));
    }

    /** Two students press Register for the last seat at the same moment, many times over. */
    @Test
    void onlyOneStudentGetsTheLastSeat() throws Exception {
        sql("UPDATE courses SET capacity = 1 WHERE course_id = ?", NETWORKS);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int round = 0; round < 20; round++) {
                sql("DELETE FROM enrollments WHERE course_id = ?", NETWORKS);
                List<Future<Boolean>> results = new ArrayList<>();
                for (int user : new int[]{STUDENT1_USER, STUDENT2_USER}) {
                    results.add(pool.submit(() -> {
                        try {
                            EnrollmentDAO.register(user, NETWORKS);
                            return true;
                        } catch (AppException full) {
                            return false;
                        }
                    }));
                }
                int registered = 0;
                for (Future<Boolean> result : results) {
                    registered += result.get() ? 1 : 0;
                }
                assertEquals(1, registered);
                assertEquals(1, number("SELECT COUNT(*) FROM enrollments WHERE course_id = ?", NETWORKS));
                assertEquals(1, seats(NETWORKS));
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
