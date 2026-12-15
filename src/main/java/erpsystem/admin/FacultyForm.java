package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.model.FacultyProfile;
import erpsystem.ui.FormPanel;

import javax.swing.JTextField;

/** The faculty member's details, used both for adding and for editing. */
final class FacultyForm {
    private final JTextField empId = new JTextField();
    private final JTextField name = new JTextField();
    private final JTextField department = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField phone = new JTextField();

    void addTo(FormPanel form) {
        form.row("Employee ID:", empId).row("Name:", name).row("Department:", department)
                .row("Email:", email).row("Phone:", phone);
    }

    void fill(FacultyProfile faculty) {
        empId.setText(faculty.empId());
        name.setText(faculty.name());
        department.setText(faculty.department());
        email.setText(faculty.email());
        phone.setText(faculty.phone());
    }

    FacultyProfile read() throws AppException {
        return FacultyProfile.fromForm(empId.getText(), name.getText(), department.getText(),
                email.getText(), phone.getText());
    }
}
