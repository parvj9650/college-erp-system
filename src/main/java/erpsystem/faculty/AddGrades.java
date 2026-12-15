package erpsystem.faculty;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.database.GradeDAO;
import erpsystem.model.Course;
import erpsystem.model.Marks;
import erpsystem.model.StudentMarks;
import erpsystem.ui.DataTable;
import erpsystem.ui.Dialogs;
import erpsystem.ui.Theme;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

/** Marks for every student in a course. The total and letter appear once all four marks are in. */
final class AddGrades extends FacultyPage {
    private static final String CHOOSE = "-- Select Course --";
    private static final int QUIZ = 2;
    private static final int TOTAL = 6;
    private static final int LETTER = 7;

    private final JComboBox<Object> courses = new JComboBox<>();
    private final DataTable table = new DataTable("Student Name", "Roll No", "Quiz", "Midterm", "EndSem",
            "Assignment", "Total", "Letter", "Action");
    private List<StudentMarks> students = List.of();

    AddGrades() throws SQLException, AppException {
        super("Add Grades");
        table.allowEditing("Quiz", "Midterm", "EndSem", "Assignment");
        table.addButtons("Action", "Save", Theme.GREEN, this::save);

        courses.addItem(CHOOSE);
        CourseDAO.taughtByMe().forEach(courses::addItem);
        courses.setFont(Theme.plain(20));
        courses.addActionListener(e -> Dialogs.attempt(this, this::load));

        JLabel label = new JLabel("Course:");
        label.setFont(Theme.bold(22));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        controls.setOpaque(false);
        controls.add(label);
        controls.add(courses);
        showTable("Enter Grades", controls, table);
    }

    private void load() throws SQLException, AppException {
        table.clear();
        students = List.of();
        if (courses.getSelectedItem() instanceof Course course) {
            students = GradeDAO.forCourse(course.id());
            for (StudentMarks student : students) {
                Marks marks = student.marks();
                table.addRow(student.name(), student.rollNo(), show(marks.quiz()), show(marks.midterm()),
                        show(marks.endsem()), show(marks.assignment()), show(student.total()), show(student.letter()));
            }
        }
    }

    private void save(int row) {
        Dialogs.attempt(this, () -> {
            Course course = (Course) courses.getSelectedItem();
            StudentMarks student = students.get(row);
            Marks marks = Marks.fromForm(cell(row, QUIZ), cell(row, QUIZ + 1), cell(row, QUIZ + 2), cell(row, QUIZ + 3));
            GradeDAO.save(course.id(), student.studentId(), marks);
            table.setValueAt(show(marks.total()), row, TOTAL);
            table.setValueAt(show(marks.letter()), row, LETTER);
            Dialogs.info(this, marks.isComplete()
                    ? "Saved. " + student.name() + " has a final grade of " + marks.letter() + "."
                    : "Saved. The final grade appears once all four marks are entered.");
        });
    }

    private String cell(int row, int column) {
        Object value = table.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private static String show(Object value) {
        return value == null ? "" : value.toString();
    }
}
