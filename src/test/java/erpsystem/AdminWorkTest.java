package erpsystem;

import erpsystem.database.CourseDAO;
import erpsystem.database.EnrollmentDAO;
import erpsystem.database.FacultyDAO;
import erpsystem.database.ScheduleDAO;
import erpsystem.database.StudentDAO;
import erpsystem.database.UserDAO;
import erpsystem.model.ClassTiming;
import erpsystem.model.Course;
import erpsystem.model.FacultyChoice;
import erpsystem.model.FacultyProfile;
import erpsystem.model.NewLogin;
import erpsystem.model.StudentProfile;
import erpsystem.security.LoginService;
import erpsystem.security.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Adding, editing and deleting users, courses and class timings. */
class AdminWorkTest extends TestDatabase {

    @BeforeEach
    void logIn() throws Exception {
        loginAdmin();
    }

    private static NewLogin login(String username, Role role) throws Exception {
        return NewLogin.fromForm(username, "welcome123", "welcome123", role);
    }

    private static StudentProfile student(String rollNo) throws Exception {
        return StudentProfile.fromForm(rollNo, "New Student", "B.Tech", "1", "new@example.com", "0000000009");
    }

    private static FacultyProfile faculty(String empId, String name) throws Exception {
        return FacultyProfile.fromForm(empId, name, "CSE", "new@example.com", "0000000009");
    }

    private static Course course(int id) throws Exception {
        return CourseDAO.listAll().stream().filter(course -> course.id() == id).findFirst().orElseThrow();
    }

    // ---------- Users ----------

    @Test
    void aNewStudentCanLogIn() throws Exception {
        UserDAO.createStudent(login("newbie", Role.STUDENT), student("2025001"));
        LoginService.login("newbie", "welcome123");
        assertEquals("2025001", StudentDAO.myProfile().orElseThrow().rollNo());
    }

    /** The first version saved the login first, so a failed second step left a login with no details. */
    @Test
    void aFailedAddLeavesNothingBehind() throws Exception {
        assertRefused("already in use",
                () -> UserDAO.createStudent(login("newbie", Role.STUDENT), student("2024001")));
        assertRefused("already in use",
                () -> UserDAO.createFaculty(login("newbie", Role.FACULTY), faculty("F001", "New Person")));
        assertEquals(0, number("SELECT COUNT(*) FROM users_auth WHERE username = 'newbie'"));
        assertDoesNotThrow(() -> UserDAO.requireUsernameFree("newbie"));
        assertRefused("already taken", () -> UserDAO.requireUsernameFree("student1"));
    }

    @Test
    void editingAUserKeepsCodesUnique() throws Exception {
        StudentDAO.update(2, student("2025001"));
        assertEquals("New Student", StudentDAO.find(2).orElseThrow().name());
        assertRefused("roll number is already", () -> StudentDAO.update(2, student("2024002")));
        assertRefused("employee ID is already", () -> FacultyDAO.update(3, faculty("F002", "New Name")));
    }

    @Test
    void deletingAStudentFreesTheirSeats() throws Exception {
        UserDAO.delete(2);
        assertEquals(0, number("SELECT COUNT(*) FROM students WHERE student_id = 1"));
        assertEquals(0, number("SELECT COUNT(*) FROM grades WHERE student_id = 1"));
        assertEquals(1, course(1).enrolled());
        assertEquals(0, course(4).enrolled());
    }

    @Test
    void deletingAFacultyMemberKeepsTheirCourses() throws Exception {
        UserDAO.delete(3);
        assertNull(course(1).facultyName());
        assertEquals(2, course(1).enrolled());
    }

    @Test
    void adminAccountsCannotBeDeleted() {
        assertRefused("Admin accounts", () -> UserDAO.delete(1));
    }

    // ---------- Courses ----------

    @Test
    void sectionAllotmentReportsAnUnknownCourse() throws Exception {
        assertRefused("no course with the code XYZ999", () -> CourseDAO.assignFaculty("XYZ999", 1));
        CourseDAO.assignFaculty("ECE102", 2);
        assertEquals("Dr. Arun Nair", course(6).facultyName());
    }

    @Test
    void twoPeopleWithTheSameNameAreToldApart() throws Exception {
        UserDAO.createFaculty(login("meera2", Role.FACULTY), faculty("F777", "Dr. Meera Rao"));
        FacultyChoice second = FacultyDAO.choices().stream()
                .filter(choice -> choice.empId().equals("F777")).findFirst().orElseThrow();
        assertEquals("Dr. Meera Rao (F777)", second.toString());
        CourseDAO.assignFaculty("HSS101", second.id());
        assertEquals(second.id(), course(7).facultyId());
    }

    @Test
    void facultyCannotTeachTwoClassesAtOnce() {
        // ECE102 overlaps CSE201, which F001 already teaches
        assertRefused("already teaches CSE201 on Tuesday", () -> CourseDAO.assignFaculty("ECE102", 1));
    }

    @Test
    void courseCodesStayUniqueAndCapacityCoversTheStudents() throws Exception {
        assertRefused("already in use", () -> CourseDAO.add(Course.fromForm("cse101", "Copy", "4", "10", null)));
        assertRefused("already in use",
                () -> CourseDAO.update(2, Course.fromForm("CSE101", "Copy", "4", "10", 1)));
        assertRefused("below 2", () -> CourseDAO.update(1, Course.fromForm("CSE101", "Intro", "4", "1", 1)));
        CourseDAO.update(1, Course.fromForm("CSE101", "Intro", "3", "2", 1));
        assertEquals("CSE101 - Intro", course(1).toString());
    }

    @Test
    void onlyUnusedCoursesCanBeDeleted() throws Exception {
        assertRefused("cannot be deleted", () -> CourseDAO.delete(1));
        CourseDAO.delete(7);
        assertEquals(6, CourseDAO.listAll().size());
        assertEquals(0, number("SELECT COUNT(*) FROM courses_schedule WHERE course_id = 7"));
    }

    // ---------- Class timings ----------

    @Test
    void aNewCourseAppearsInTheTimeTable() throws Exception {
        CourseDAO.add(Course.fromForm("NEW101", "New Course", "4", "10", null));
        int id = number("SELECT course_id FROM courses WHERE course_code = 'NEW101'");
        ScheduleDAO.add(id, ClassTiming.fromForm("Saturday", "9:00", "10:30", "B-201"));
        ScheduleDAO.add(id, ClassTiming.fromForm("Monday", "16:00", "17:00", "B-201"));

        loginStudent(1);
        EnrollmentDAO.register(id);
        var week = ScheduleDAO.myTimeTable();
        assertEquals(8, week.size());
        assertEquals("MTH101", week.get(0).courseCode()); // Monday 09:00 comes first
        assertEquals("Saturday", week.get(7).day());
        assertEquals("09:00", week.get(7).start().toString());
    }

    @Test
    void clashingTimingsAreRefused() throws Exception {
        // the room is taken by CSE101
        assertRefused("clashes with CSE101",
                () -> ScheduleDAO.add(7, ClassTiming.fromForm("Monday", "12:00", "13:00", "B-201")));
        // F001 is teaching CSE101
        assertRefused("clashes with CSE101",
                () -> ScheduleDAO.add(3, ClassTiming.fromForm("Monday", "12:00", "13:00", "Z-1")));
        // student1 is in both CSE101 and MTH101
        assertRefused("1 registered student(s)",
                () -> ScheduleDAO.add(4, ClassTiming.fromForm("Monday", "12:00", "13:00", "Z-1")));
        // starting exactly when the other class ends is fine
        ScheduleDAO.add(7, ClassTiming.fromForm("Monday", "12:30", "13:30", "B-201"));
        assertEquals(2, ScheduleDAO.forCourse(7).size());
    }
}
