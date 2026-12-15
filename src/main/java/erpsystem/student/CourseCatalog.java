package erpsystem.student;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.model.Course;
import erpsystem.ui.DataTable;

import java.sql.SQLException;

final class CourseCatalog extends StudentPage {
    CourseCatalog() throws SQLException, AppException {
        super("Course Catalog");
        DataTable table = new DataTable("Course Code", "Course Name", "Credits", "Faculty");
        for (Course course : CourseDAO.listAll()) {
            table.addRow(course.code(), course.name(), course.credits(), course.facultyName());
        }
        showTable("Course Catalog", null, table);
    }
}
