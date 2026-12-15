package erpsystem.ui;

import erpsystem.AppException;

import javax.swing.JComponent;
import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Messages, questions and error handling shared by every page. */
public final class Dialogs {
    private static final Logger LOG = Logger.getLogger(Dialogs.class.getName());

    private Dialogs() {
    }

    /** Something a button does that may fail. */
    @FunctionalInterface
    public interface Action {
        void run() throws Exception;
    }

    /** Runs the action. If it fails, shows why and returns false. */
    public static boolean attempt(Component parent, Action action) {
        try {
            action.run();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, messageFor(e), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message);
    }

    public static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Shows a form until it is saved without an error or cancelled. Returns true if it was saved. */
    public static boolean form(Component parent, String title, JComponent form, Action onSave) {
        while (JOptionPane.showConfirmDialog(parent, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (attempt(parent, onSave)) {
                return true;
            }
        }
        return false;
    }

    /** A clear message for the user. Technical details go to the log, not the screen. */
    public static String messageFor(Exception e) {
        if (e instanceof AppException) {
            return e.getMessage();
        }
        LOG.log(Level.SEVERE, "Unexpected error", e);
        String state = e instanceof SQLException sql && sql.getSQLState() != null ? sql.getSQLState() : "";
        if (state.startsWith("08") || state.startsWith("28")) {
            return "Cannot connect to the database. Check that MySQL is running and config.properties is correct.";
        }
        if (state.equals("42S02") || state.equals("42S22") || state.equals("42000")) {
            return "The database is not set up for this version. See 'Set up the database' in the README.";
        }
        return "Something went wrong. Please try again.";
    }
}
