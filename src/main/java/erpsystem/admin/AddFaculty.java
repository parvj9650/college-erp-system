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

/** Step 2 of adding a faculty member: their details. Saves the login and the details together. */
final class AddFaculty extends AdminPage {
    AddFaculty(NewLogin login) throws SQLException, AppException {
        super("Add Faculty");
        FacultyForm faculty = new FacultyForm();
        JButton save = Theme.button("Add Faculty", Theme.BLUE);
        JButton back = Theme.button("Back", Color.GRAY);
        save.addActionListener(e -> {
            if (Dialogs.attempt(this, () -> UserDAO.createFaculty(login, faculty.read()))) {
                Dialogs.info(this, "Faculty added successfully!");
                open(AdminHomePage::new);
            }
        });
        back.addActionListener(e -> open(AddUser::new));

        FormPanel form = new FormPanel().title("Add Faculty Details");
        faculty.addTo(form);
        showCard(form.buttons(save, back));
    }
}
