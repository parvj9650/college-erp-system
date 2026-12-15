package erpsystem.faculty;

import erpsystem.AppException;
import erpsystem.database.GradeDAO;
import erpsystem.model.CourseStats;
import erpsystem.ui.DataTable;

import java.sql.SQLException;

/** Average marks for each course. */
final class ClassStats extends FacultyPage {
    ClassStats() throws SQLException, AppException {
        super("Class Statistics");
        DataTable table = new DataTable("Course Code", "Course Name", "Avg Quiz", "Avg Midterm", "Avg Endsem",
                "Avg Assignment", "Overall Avg");
        for (CourseStats stats : GradeDAO.classStats()) {
            table.addRow(stats.courseCode(), stats.courseName(), format(stats.quiz()), format(stats.midterm()),
                    format(stats.endsem()), format(stats.assignment()), format(stats.total()));
        }
        showTable("Average Class Statistics", null, table);
    }

    private static String format(Double average) {
        return average == null ? "-" : String.format("%.2f", average);
    }
}
