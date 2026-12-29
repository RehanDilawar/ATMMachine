import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite JDBC connections and initializes database tables and sample data.
 */
public class DatabaseConnection {

    // Database file will be created inside the project working directory
    private static final String DB_URL = "jdbc:sqlite:atm.db";

    /**
     * Opens and returns a new connection to the SQLite database.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "SQLite JDBC driver not found. Add sqlite-jdbc JAR to project libraries.", e);
        }

        Connection connection = DriverManager.getConnection(DB_URL);

        // Enforce foreign keys and avoid brief lock errors
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 3000;");
        }
        return connection;
    }

    /**
     * Creates required tables if they do not exist and seeds sample data if Accounts is empty.
     */
    public static void initializeDatabase() throws SQLException {
        String createAccountsTable = "CREATE TABLE IF NOT EXISTS Accounts ("
                + "account_number TEXT PRIMARY KEY, "
                + "account_holder TEXT NOT NULL, "
                + "pin TEXT NOT NULL, "
                + "balance REAL NOT NULL DEFAULT 0.0 CHECK (balance >= 0)"
                + ");";

        String createTransactionsTable = "CREATE TABLE IF NOT EXISTS Transactions ("
                + "transaction_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "account_number TEXT NOT NULL, "
                + "transaction_type TEXT NOT NULL, "
                + "amount REAL NOT NULL CHECK (amount > 0), "
                + "transaction_date TEXT NOT NULL, "
                + "FOREIGN KEY (account_number) REFERENCES Accounts(account_number)"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createAccountsTable);
            stmt.execute(createTransactionsTable);

            // Seed sample records only when the Accounts table has no rows yet
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Accounts")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    seedSampleData(conn);
                }
            }
        }
    }

    /**
     * Inserts sample accounts and matching transaction history in one atomic transaction.
     */
    private static void seedSampleData(Connection conn) throws SQLException {
        conn.setAutoCommit(false);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT OR IGNORE INTO Accounts (account_number, account_holder, pin, balance) VALUES "
                    + "('1001', 'Ali Raza', '1234', 75000.00), "
                    + "('1002', 'Ayesha Khan', '2468', 45000.00), "
                    + "('1003', 'Usman Tariq', '0567', 12000.00);");

            stmt.execute("INSERT INTO Transactions (account_number, transaction_type, amount, transaction_date) VALUES "
                    + "('1001', 'Deposit',    100000.00, '2026-12-18 10:15:00'), "
                    + "('1001', 'Withdrawal',  15000.00, '2026-12-20 14:30:22'), "
                    + "('1001', 'Deposit',     10000.00, '2026-12-22 09:05:10'), "
                    + "('1001', 'Withdrawal',   5000.00, '2026-12-24 16:45:03'), "
                    + "('1001', 'Withdrawal',  10000.00, '2026-12-26 11:20:41'), "
                    + "('1001', 'Withdrawal',   5000.00, '2026-12-27 18:10:55'), "
                    + "('1002', 'Deposit',     50000.00, '2026-12-19 12:00:00'), "
                    + "('1002', 'Withdrawal',   8000.00, '2026-12-23 15:25:18'), "
                    + "('1002', 'Deposit',      3000.00, '2026-12-27 10:40:12'), "
                    + "('1003', 'Deposit',     15000.00, '2026-12-21 13:10:05'), "
                    + "('1003', 'Withdrawal',   3000.00, '2026-12-26 17:50:30');");

            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Keep original exception
            }
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
