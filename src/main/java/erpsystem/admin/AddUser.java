package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.UserDAO;
import erpsystem.model.NewLogin;
import erpsystem.security.Passwords;
import erpsystem.security.Role;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.sql.SQLException;

/** Step 1 of adding a user: the login. Nothing is saved until step 2 is finished. */
final class AddUser extends AdminPage {
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPasswordField repeated = new JPasswordField();
    private final JComboBox<Role> role = new JComboBox<>(new Role[]{Role.FACULTY, Role.STUDENT});

    AddUser() throws SQLException, AppException {
        super("Add Users");
        JButton next = Theme.button("Add User", Theme.BLUE);
        next.addActionListener(e -> next());
        showCard(new FormPanel()
                .title("Add User")
                .row("Username:", username)
                .row("Password:", password)
                .note(Passwords.RULES)
                .row("Repeat password:", repeated)
                .row("Role:", role)
                .buttons(next));
    }

    private void next() {
        Dialogs.attempt(this, () -> {
            NewLogin login = NewLogin.fromForm(username.getText(), new String(password.getPassword()),
                    new String(repeated.getPassword()), (Role) role.getSelectedItem());
            UserDAO.requireUsernameFree(login.username());
            if (login.role() == Role.FACULTY) {
                open(() -> new AddFaculty(login));
            } else {
                open(() -> new AddStudent(login));
            }
        });
    }
}
