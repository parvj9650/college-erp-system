package erpsystem.ui;

import erpsystem.database.UserDAO;
import erpsystem.security.Passwords;

import javax.swing.JPasswordField;
import java.awt.Component;

/** Lets any logged-in user change their own password. */
final class ChangePassword {
    private ChangePassword() {
    }

    static void show(Component parent) {
        JPasswordField current = new JPasswordField();
        JPasswordField password = new JPasswordField();
        JPasswordField repeated = new JPasswordField();
        FormPanel form = new FormPanel()
                .row("Current password:", current)
                .row("New password:", password)
                .note(Passwords.RULES)
                .row("Repeat new password:", repeated);

        if (Dialogs.form(parent, "Change Password", form, () -> UserDAO.changeMyPassword(
                new String(current.getPassword()),
                new String(password.getPassword()),
                new String(repeated.getPassword())))) {
            Dialogs.info(parent, "Your password has been changed.");
        }
    }
}
