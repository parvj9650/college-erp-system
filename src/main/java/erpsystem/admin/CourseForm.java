package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.FacultyDAO;
import erpsystem.model.Course;
import erpsystem.model.FacultyChoice;
import erpsystem.ui.FormPanel;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.sql.SQLException;

/** The course's details, used both for adding and for editing. */
final class CourseForm {
    private final JTextField code = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField credits = new JTextField();
    private final JTextField capacity = new JTextField();
    private final JComboBox<FacultyChoice> faculty = new JComboBox<>();

    CourseForm() throws SQLException, AppException {
        faculty.addItem(FacultyChoice.NONE);
        FacultyDAO.choices().forEach(faculty::addItem);
    }

    void addTo(FormPanel form) {
        form.row("Course Code:", code).row("Course Name:", name).row("Credits:", credits)
                .row("Capacity:", capacity).row("Faculty:", faculty);
    }

    void fill(Course course) {
        code.setText(course.code());
        name.setText(course.name());
        credits.setText(String.valueOf(course.credits()));
        capacity.setText(String.valueOf(course.capacity()));
        for (int i = 0; i < faculty.getItemCount(); i++) {
            if (course.facultyId() != null && course.facultyId().equals(faculty.getItemAt(i).id())) {
                faculty.setSelectedIndex(i);
            }
        }
    }

    Course read() throws AppException {
        return Course.fromForm(code.getText(), name.getText(), credits.getText(), capacity.getText(),
                ((FacultyChoice) faculty.getSelectedItem()).id());
    }

    void clear() {
        code.setText("");
        name.setText("");
        credits.setText("");
        capacity.setText("");
        faculty.setSelectedIndex(0);
    }
}
