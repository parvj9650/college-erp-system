package erpsystem.faculty;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.model.Course;
import erpsystem.ui.DataTable;

import java.sql.SQLException;

/** The courses this faculty member teaches. */
final class FacultyCourses extends FacultyPage {
    FacultyCourses() throws SQLException, AppException {
        super("My Courses");
        DataTable table = new DataTable("Course Code", "Course Name", "Credits");
        for (Course course : CourseDAO.taughtByMe()) {
            table.addRow(course.code(), course.name(), course.credits());
        }
        showTable("My Courses", null, table);
    }
}
