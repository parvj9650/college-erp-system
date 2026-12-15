package erpsystem.database;

import erpsystem.AppException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Opens connections and runs SQL. Values always go in as parameters, never joined into the SQL. */
public final class Database {
    private static final int CONNECT_TIMEOUT_SECONDS = 5;

    private Database() {
    }

    /** Turns the current row of a result into an object. */
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Steps that must all succeed or all be undone. */
    @FunctionalInterface
    interface Work {
        void run(Connection conn) throws SQLException, AppException;
    }

    public static Connection getConnection() throws SQLException, AppException {
        AppConfig config = AppConfig.load();
        DriverManager.setLoginTimeout(CONNECT_TIMEOUT_SECONDS);
        return DriverManager.getConnection(config.url(), config.user(), config.password());
    }

    public static <T> List<T> query(Connection conn, RowMapper<T> mapper, String sql, Object... values)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, values);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapper.map(rs));
                }
                return rows;
            }
        }
    }

    static <T> List<T> query(RowMapper<T> mapper, String sql, Object... values) throws SQLException, AppException {
        try (Connection conn = getConnection()) {
            return query(conn, mapper, sql, values);
        }
    }

    /** Runs an INSERT, UPDATE or DELETE and returns how many rows matched. */
    public static int update(Connection conn, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            fill(ps, values);
            return ps.executeUpdate();
        }
    }

    /** Runs a SELECT COUNT(*). */
    static int count(Connection conn, String sql, Object... values) throws SQLException {
        return query(conn, rs -> rs.getInt(1), sql, values).get(0);
    }

    static void inTransaction(Work work) throws SQLException, AppException {
        try (Connection conn = getConnection()) {
            // After waiting for a lock, a count must see what the other user just saved.
            conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conn.setAutoCommit(false);
            try {
                work.run(conn);
                conn.commit();
            } catch (SQLException | AppException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackFailed) {
                    e.addSuppressed(rollbackFailed);
                }
                throw e;
            }
        }
    }

    /** Shows this message if a UNIQUE rule was broken. Any other error is passed on unchanged. */
    static void rethrow(SQLException e, String duplicateMessage) throws SQLException, AppException {
        if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
            throw new AppException(duplicateMessage);
        }
        throw e;
    }

    private static void fill(PreparedStatement ps, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
    }
}
