package erpsystem.student;

import erpsystem.AppException;
import erpsystem.database.GradeDAO;
import erpsystem.model.CourseGrade;
import erpsystem.model.Marks;
import erpsystem.ui.DataTable;

import java.sql.SQLException;

final class MyGrades extends StudentPage {
    MyGrades() throws SQLException, AppException {
        super("My Grades");
        DataTable table = new DataTable("Course Code", "Course Name", "Quiz", "Midterm", "EndSem", "Assignment",
                "Total", "Grade");
        for (CourseGrade grade : GradeDAO.myGrades()) {
            Marks marks = grade.marks();
            table.addRow(grade.courseCode(), grade.courseName(), show(marks.quiz()), show(marks.midterm()),
                    show(marks.endsem()), show(marks.assignment()), show(grade.total()), show(grade.letter()));
        }
        showTable("My Grades", null, table);
    }

    /** A dash means the mark has not been entered yet, which is not the same as 0. */
    private static String show(Object value) {
        return value == null ? "-" : value.toString();
    }
}
