package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.security.Role;
import erpsystem.ui.BasePage;

import java.sql.SQLException;

/** A page with the admin menu. */
abstract class AdminPage extends BasePage {
    protected AdminPage(String title) throws SQLException, AppException {
        super(title, Role.ADMIN, AdminHomePage::new);
        addMenu("Maintenance", Maintenance::new);
        addMenu("Add Users", AddUser::new);
        addMenu("Manage Users", ManageUsers::new);
        addMenu("Section Allotment", SectionAllotment::new);
        addMenu("Add Course", AddCourse::new);
        addMenu("Manage Courses", ManageCourses::new);
        addMenu("Class Timings", ClassTimings::new);
        addAccountMenu();
    }
}
