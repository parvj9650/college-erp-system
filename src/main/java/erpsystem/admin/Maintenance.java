package erpsystem.admin;

import erpsystem.AppException;
import erpsystem.database.MaintenanceDAO;
import erpsystem.ui.Dialogs;
import erpsystem.ui.FormPanel;
import erpsystem.ui.Theme;

import javax.swing.JButton;
import java.sql.SQLException;

/** Turns maintenance mode on and off. */
final class Maintenance extends AdminPage {
    Maintenance() throws SQLException, AppException {
        super("Maintenance");
        JButton on = Theme.button("Set under maintenance", Theme.BLUE);
        JButton off = Theme.button("Maintenance off", Theme.BLUE);
        on.addActionListener(e -> set(true));
        off.addActionListener(e -> set(false));
        showCard(new FormPanel()
                .title(MaintenanceDAO.isOn() ? "Maintenance mode is ON" : "Maintenance mode is OFF")
                .buttons(on, off));
    }

    private void set(boolean on) {
        if (Dialogs.attempt(this, () -> MaintenanceDAO.set(on))) {
            Dialogs.info(this, on ? "The system is now under maintenance!" : "Maintenance disabled.");
            open(Maintenance::new);
        }
    }
}
