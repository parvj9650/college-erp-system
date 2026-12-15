package erpsystem.student;

import erpsystem.AppException;
import erpsystem.security.Role;
import erpsystem.ui.BasePage;

import java.sql.SQLException;

/** A page with the student menu. */
abstract class StudentPage extends BasePage {
    protected StudentPage(String title) throws SQLException, AppException {
        super(title, Role.STUDENT, StudentHomePage::new);
        addMenu("Time Table", TimeTable::new);
        addMenu("Course Catalog", CourseCatalog::new);
        addMenu("Register for courses", RegisterCourse::new);
        addMenu("My Courses", MyCourses::new);
        addMenu("Grades", MyGrades::new);
        addAccountMenu();
    }
}
