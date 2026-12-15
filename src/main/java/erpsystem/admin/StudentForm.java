package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.model.StudentProfile;
import erpsystem.ui.FormPanel;

import javax.swing.JTextField;

/** The student's details, used both for adding and for editing. */
final class StudentForm {
    private final JTextField rollNo = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField program = new JTextField();
    private final JTextField year = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField phone = new JTextField();

    void addTo(FormPanel form) {
        form.row("Roll No:", rollNo).row("Name:", name).row("Program:", program)
                .row("Year:", year).row("Email:", email).row("Phone:", phone);
    }

    void fill(StudentProfile student) {
        rollNo.setText(student.rollNo());
        name.setText(student.name());
        program.setText(student.program());
        year.setText(String.valueOf(student.year()));
        email.setText(student.email());
        phone.setText(student.phone());
    }

    StudentProfile read() throws AppException {
        return StudentProfile.fromForm(rollNo.getText(), name.getText(), program.getText(),
                year.getText(), email.getText(), phone.getText());
    }
}
