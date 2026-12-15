package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.CourseDAO;
import erpsystem.database.FacultyDAO;
import erpsystem.model.FacultyChoice;
import erpsystem.security.Validator;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.sql.SQLException;

/** Gives a course to a faculty member. */
final class SectionAllotment extends AdminPage {
    private final JTextField courseCode = new JTextField();
    private final JComboBox<FacultyChoice> faculty = new JComboBox<>();

    SectionAllotment() throws SQLException, AppException {
        super("Section Allotment");
        FacultyDAO.choices().forEach(faculty::addItem);
        JButton save = Theme.button("Section Allotment", Theme.BLUE);
        save.addActionListener(e -> save());
        showCard(new FormPanel()
                .title("Section Allotment")
                .row("Course Code:", courseCode)
                .row("Faculty:", faculty)
                .buttons(save));
    }

    private void save() {
        if (Dialogs.attempt(this, () -> {
            String code = Validator.text("Course code", courseCode.getText(), 20).toUpperCase();
            FacultyChoice chosen = (FacultyChoice) faculty.getSelectedItem();
            if (chosen == null) {
                throw new AppException("Add a faculty member first.");
            }
            CourseDAO.assignFaculty(code, chosen.id());
        })) {
            Dialogs.info(this, "Subject Allotment Successful!");
        }
    }
}
