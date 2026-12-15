package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.UserDAO;
import erpsystem.model.NewLogin;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.sql.SQLException;

/** Step 2 of adding a student: their details. Saves the login and the details together. */
final class AddStudent extends AdminPage {
    AddStudent(NewLogin login) throws SQLException, AppException {
        super("Add New Student");
        StudentForm student = new StudentForm();
        JButton save = Theme.button("Add Student", Theme.BLUE);
        JButton back = Theme.button("Back", Color.GRAY);
        save.addActionListener(e -> {
            if (Dialogs.attempt(this, () -> UserDAO.createStudent(login, student.read()))) {
                Dialogs.info(this, "Student added successfully!");
                open(AdminHomePage::new);
            }
        });
        back.addActionListener(e -> open(AddUser::new));

        FormPanel form = new FormPanel().title("Add Student Details");
        student.addTo(form);
        showCard(form.buttons(save, back));
    }
}
