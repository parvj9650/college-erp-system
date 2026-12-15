package erpsystem.faculty;

import erpsystem.AppException;
import erpsystem.security.Role;
import erpsystem.ui.BasePage;

import java.sql.SQLException;

/** A page with the faculty menu. */
abstract class FacultyPage extends BasePage {
    protected FacultyPage(String title) throws SQLException, AppException {
        super(title, Role.FACULTY, FacultyHomePage::new);
        addMenu("My Courses", FacultyCourses::new);
        addMenu("Class Stats", ClassStats::new);
        addMenu("Add Grades", AddGrades::new);
        addAccountMenu();
    }
}
