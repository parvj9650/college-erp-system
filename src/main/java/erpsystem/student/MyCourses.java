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

/** The student's registered courses, with a button to drop each one. */
final class MyCourses extends StudentPage {
    private final DataTable table = new DataTable("Course Code", "Course Name", "Credits", "Faculty", "Action");
    private List<Course> courses = List.of();

    MyCourses() throws SQLException, AppException {
        super("My Courses");
        table.addButtons("Action", "Drop", Theme.RED, row -> drop(courses.get(row)));
        load();
        showTable("My Courses", null, table);
    }

    private void load() throws SQLException, AppException {
        courses = CourseDAO.myCourses();
        table.clear();
        for (Course course : courses) {
            table.addRow(course.code(), course.name(), course.credits(), course.facultyName());
        }
    }

    private void drop(Course course) {
        if (Dialogs.confirm(this, "Drop " + course + "?")) {
            Dialogs.attempt(this, () -> {
                EnrollmentDAO.drop(course.id());
                load();
                Dialogs.info(this, "Course Dropped Successfully!");
            });
        }
    }
}
