package erpsystem;

import erpsystem.database.CourseDAO;
import erpsystem.database.EnrollmentDAO;
import erpsystem.database.FacultyDAO;
import erpsystem.database.GradeDAO;
import erpsystem.database.MaintenanceDAO;
import erpsystem.database.ScheduleDAO;
import erpsystem.database.StudentDAO;
import erpsystem.database.UserDAO;
import erpsystem.model.Course;
import erpsystem.model.Marks;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Each role can do its own work and nothing else. */
class PermissionTest extends TestDatabase {
    private static final String DENIED = "permission";
    private static final Marks MARKS = new Marks(10, 20, 30, 20);

    @Test
    void nothingWorksWithoutLoggingIn() {
        assertRefused("log in", CourseDAO::listAll);
        assertRefused("log in", UserDAO::listAll);
        assertRefused("log in", MaintenanceDAO::isOn);
        assertRefused("log in", () -> EnrollmentDAO.register(3));
        assertRefused("log in", () -> GradeDAO.save(1, 1, MARKS));
        assertRefused("log in", () -> MaintenanceDAO.set(true));
        assertRefused("log in", () -> UserDAO.changeMyPassword("a", "b", "b"));
    }

    @Test
    void studentsCannotDoAdminOrFacultyWork() throws Exception {
        Course course = Course.fromForm("NEW1", "New", "4", "10", null);
        loginStudent(1);
        assertRefused(DENIED, UserDAO::listAll);
        assertRefused(DENIED, () -> UserDAO.delete(4));
        assertRefused(DENIED, () -> CourseDAO.add(course));
        assertRefused(DENIED, () -> CourseDAO.update(1, course));
        assertRefused(DENIED, () -> CourseDAO.delete(7));
        assertRefused(DENIED, () -> CourseDAO.assignFaculty("CSE101", 2));
        assertRefused(DENIED, () -> ScheduleDAO.delete(1));
        assertRefused(DENIED, () -> StudentDAO.find(4));
        assertRefused(DENIED, () -> MaintenanceDAO.set(true));
        assertRefused(DENIED, () -> GradeDAO.save(1, 1, MARKS));
        assertRefused(DENIED, () -> GradeDAO.forCourse(1));
    }

    @Test
    void facultyCannotDoAdminOrStudentWork() throws Exception {
        loginFaculty(1);
        assertRefused(DENIED, UserDAO::listAll);
        assertRefused(DENIED, FacultyDAO::choices);
        assertRefused(DENIED, () -> MaintenanceDAO.set(true));
        assertRefused(DENIED, () -> EnrollmentDAO.register(3));
        assertRefused(DENIED, GradeDAO::myGrades);
    }

    @Test
    void facultyCanOnlyGradeTheirOwnCoursesAndStudents() throws Exception {
        loginFaculty(2); // teaches MTH101 (4) and MTH203 (5)
        assertRefused("courses that you teach", () -> GradeDAO.forCourse(1));
        assertRefused("courses that you teach", () -> GradeDAO.save(1, 1, MARKS));
        assertRefused("no longer registered", () -> GradeDAO.save(4, 2, MARKS));
        assertDoesNotThrow(() -> GradeDAO.save(4, 1, MARKS));
    }

    @Test
    void maintenanceModeAllowsViewingButNotChanges() throws Exception {
        loginAdmin();
        MaintenanceDAO.set(true);

        loginStudent(1);
        assertEquals(7, CourseDAO.listAll().size());
        assertEquals(3, CourseDAO.myCourses().size());
        assertEquals(2, GradeDAO.myGrades().size());
        assertRefused("under maintenance", () -> EnrollmentDAO.register(3));
        assertRefused("under maintenance", () -> EnrollmentDAO.drop(4));
        assertRefused("under maintenance", () -> UserDAO.changeMyPassword("student123", "newpass99", "newpass99"));
        assertEquals(3, CourseDAO.myCourses().size());

        loginFaculty(1);
        assertEquals(2, GradeDAO.forCourse(1).size());
        assertRefused("under maintenance", () -> GradeDAO.save(1, 1, MARKS));

        loginAdmin();
        assertDoesNotThrow(() -> CourseDAO.assignFaculty("HSS101", 1));
        MaintenanceDAO.set(false);
        loginStudent(1);
        assertDoesNotThrow(() -> EnrollmentDAO.register(3));
    }

    @Test
    void maintenanceModeWorksEvenIfItsRowIsMissing() throws Exception {
        sql("DELETE FROM maintenance_settings");
        loginAdmin();
        assertEquals(false, MaintenanceDAO.isOn());
        MaintenanceDAO.set(true);
        assertEquals(true, MaintenanceDAO.isOn());
    }
}
