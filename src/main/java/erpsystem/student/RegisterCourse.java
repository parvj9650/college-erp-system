package erpsystem.student;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.database.EnrollmentDAO;
import erpsystem.model.Course;
import erpsystem.ui.DataTable;
import erpsystem.ui.Dialogs;
import erpsystem.ui.Theme;

import java.sql.SQLException;
import java.util.List;

final class RegisterCourse extends StudentPage {
    RegisterCourse() throws SQLException, AppException {
        super("Register Course");
        DataTable table = new DataTable("Course Code", "Course Name", "Credits", "Faculty", "Action");
        List<Course> courses = CourseDAO.listAll();
        for (Course course : courses) {
            table.addRow(course.code(), course.name(), course.credits(), course.facultyName());
        }
        table.addButtons("Action", "Register", Theme.GREEN, row -> register(courses.get(row)));
        showTable("Available Courses", null, table);
    }

    private void register(Course course) {
        if (Dialogs.attempt(this, () -> EnrollmentDAO.register(course.id()))) {
            Dialogs.info(this, "Registered for " + course + " successfully!");
        }
    }
}
