package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.model.Course;
import erpsystem.ui.DataTable;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import java.sql.SQLException;
import java.util.List;

/** Lists every course and lets the admin edit or delete it. */
final class ManageCourses extends AdminPage {
    private final DataTable table = new DataTable("Course Code", "Course Name", "Credits", "Registered", "Capacity",
            "Faculty", "Edit", "Delete");
    private List<Course> courses = List.of();

    ManageCourses() throws SQLException, AppException {
        super("Manage Courses");
        table.addButtons("Edit", "Edit", Theme.BLUE, row -> edit(courses.get(row)));
        table.addButtons("Delete", "Delete", Theme.RED, row -> delete(courses.get(row)));
        load();
        showTable("Manage Courses", null, table);
    }

    private void load() throws SQLException, AppException {
        courses = CourseDAO.listAll();
        table.clear();
        for (Course course : courses) {
            table.addRow(course.code(), course.name(), course.credits(), course.enrolled(), course.capacity(),
                    course.facultyName());
        }
    }

    private void edit(Course course) {
        Dialogs.attempt(this, () -> {
            CourseForm fields = new CourseForm();
            fields.fill(course);
            FormPanel form = new FormPanel();
            fields.addTo(form);
            if (Dialogs.form(this, "Edit " + course.code(), form, () -> CourseDAO.update(course.id(), fields.read()))) {
                load();
            }
        });
    }

    private void delete(Course course) {
        if (Dialogs.confirm(this, "Delete " + course + " and its class timings? This cannot be undone.")) {
            Dialogs.attempt(this, () -> {
                CourseDAO.delete(course.id());
                load();
            });
        }
    }
}
