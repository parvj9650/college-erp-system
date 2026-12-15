package erpsystem.database;

import erpsystem.AppException;
import erpsystem.security.Role;
import erpsystem.security.UserSession;

import java.sql.Connection;
import java.sql.SQLException;

/** Maintenance mode: students and faculty can look at pages but cannot change anything. */
public final class MaintenanceDAO {
    private MaintenanceDAO() {
    }

    public static boolean isOn() throws SQLException, AppException {
        UserSession.requireLogin();
        try (Connection conn = Database.getConnection()) {
            return isOn(conn);
        }
    }

    private static boolean isOn(Connection conn) throws SQLException {
        return Database.count(conn,
                "SELECT COUNT(*) FROM maintenance_settings WHERE id = 1 AND is_maintenance = 1") > 0;
    }

    public static void set(boolean on) throws SQLException, AppException {
        UserSession.require(Role.ADMIN);
        int value = on ? 1 : 0;
        Database.inTransaction(conn -> {
            if (Database.update(conn, "UPDATE maintenance_settings SET is_maintenance = ? WHERE id = 1", value) == 0) {
                Database.update(conn, "INSERT INTO maintenance_settings (id, is_maintenance) VALUES (1, ?)", value);
            }
        });
    }

    /** Called before every change a student or faculty member makes. */
    static void requireOff(Connection conn) throws SQLException, AppException {
        if (isOn(conn)) {
            throw new AppException("The system is currently under maintenance. You can view pages but not make changes.");
        }
    }
}
