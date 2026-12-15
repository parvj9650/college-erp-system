package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.ui.Theme;

import javax.swing.JLabel;
import java.sql.SQLException;

public final class AdminHomePage extends AdminPage {
    public AdminHomePage() throws SQLException, AppException {
        super("Admin Homepage");
        JLabel welcome = new JLabel("--Welcome Admin--");
        welcome.setFont(Theme.bold(56));
        showCard(welcome);
    }
}
