package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.FacultyDAO;
import erpsystem.database.StudentDAO;
import erpsystem.database.UserDAO;
import erpsystem.model.UserAccount;
import erpsystem.security.Passwords;
import erpsystem.security.Role;
import erpsystem.ui.DataTable;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JPasswordField;
import java.sql.SQLException;
import java.util.List;

/** Lists every account and lets the admin edit it, reset its password or delete it. */
final class ManageUsers extends AdminPage {
    private final DataTable table = new DataTable("Username", "Role", "Name", "Roll / Emp ID", "Status",
            "Edit", "Password", "Delete");
    private List<UserAccount> users = List.of();

    ManageUsers() throws SQLException, AppException {
        super("Manage Users");
        table.addButtons("Edit", "Edit", Theme.BLUE, row -> edit(users.get(row)));
        table.addButtons("Password", "Reset", Theme.BLUE, row -> resetPassword(users.get(row)));
        table.addButtons("Delete", "Delete", Theme.RED, row -> delete(users.get(row)));
        load();
        showTable("Manage Users", null, table);
    }

    private void load() throws SQLException, AppException {
        users = UserDAO.listAll();
        table.clear();
        for (UserAccount user : users) {
            table.addRow(user.username(), user.role(), user.name(), user.code(), user.locked() ? "Locked" : "Active");
        }
    }

    private void edit(UserAccount user) {
        Dialogs.attempt(this, () -> {
            FormPanel form = new FormPanel();
            boolean saved;
            if (user.role() == Role.ADMIN) {
                throw new AppException("Admin accounts have no details to edit.");
            } else if (user.name() == null) {
                throw new AppException("This login has no details saved. Delete it and add the user again.");
            } else if (user.role() == Role.STUDENT) {
                StudentForm student = new StudentForm();
                student.fill(StudentDAO.find(user.id()).orElseThrow(ManageUsers::gone));
                student.addTo(form);
                saved = Dialogs.form(this, "Edit " + user.username(), form,
                        () -> StudentDAO.update(user.id(), student.read()));
            } else {
                FacultyForm faculty = new FacultyForm();
                faculty.fill(FacultyDAO.find(user.id()).orElseThrow(ManageUsers::gone));
                faculty.addTo(form);
                saved = Dialogs.form(this, "Edit " + user.username(), form,
                        () -> FacultyDAO.update(user.id(), faculty.read()));
            }
            if (saved) {
                load();
            }
        });
    }

    private static AppException gone() {
        return new AppException("This user no longer exists.");
    }

    private void resetPassword(UserAccount user) {
        JPasswordField password = new JPasswordField();
        JPasswordField repeated = new JPasswordField();
        FormPanel form = new FormPanel()
                .row("New password:", password)
                .note(Passwords.RULES)
                .row("Repeat password:", repeated);
        if (Dialogs.form(this, "New password for " + user.username(), form, () -> UserDAO.resetPassword(user,
                new String(password.getPassword()), new String(repeated.getPassword())))) {
            Dialogs.info(this, "Password changed. The account is also unlocked if it was locked.");
            Dialogs.attempt(this, this::load);
        }
    }

    private void delete(UserAccount user) {
        String warning = user.role() == Role.STUDENT
                ? "This also deletes the student's registrations and grades. "
                : "Courses taught by this user will have no faculty. ";
        if (user.role() == Role.ADMIN) {
            warning = "";
        }
        if (Dialogs.confirm(this, "Delete " + user.username() + "? " + warning + "This cannot be undone.")) {
            Dialogs.attempt(this, () -> {
                UserDAO.delete(user.id());
                load();
            });
        }
    }
}
