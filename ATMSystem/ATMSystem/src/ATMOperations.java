import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Contains all ATM business rules and database operations using PreparedStatement.
 */
public class ATMOperations {

    public static final double MAX_WITHDRAWAL_LIMIT = 50000.00;
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Validates login credentials against the Accounts table.
     * Returns an Account object if valid, or null if credentials do not match.
     */
    public Account authenticate(String accountNumber, String pin) throws SQLException {
        String sql = "SELECT account_number, account_holder, pin, balance "
                   + "FROM Accounts WHERE account_number = ? AND pin = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setString(2, pin);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("account_number"),
                            rs.getString("account_holder"),
                            rs.getString("pin"),
                            rs.getDouble("balance")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Fetches the latest account details from the database.
     */
    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT account_number, account_holder, pin, balance "
                   + "FROM Accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("account_number"),
                            rs.getString("account_holder"),
                            rs.getString("pin"),
                            rs.getDouble("balance")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Returns the current account balance directly from the database.
     */
    public double getBalance(String accountNumber) throws SQLException {
        String sql = "SELECT balance FROM Accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        }
        throw new SQLException("Account not found: " + accountNumber);
    }

    /**
     * Deposits a positive amount atomically (updates balance + records transaction).
     * Returns "SUCCESS" on completion or an error message describing the failure.
     */
    public String deposit(String accountNumber, double amount) throws SQLException {
        if (amount <= 0) {
            return "Deposit amount must be greater than zero.";
        }

        String updateSql = "UPDATE Accounts SET balance = balance + ? WHERE account_number = ?";
        String insertSql = "INSERT INTO Transactions "
                + "(account_number, transaction_type, amount, transaction_date) "
                + "VALUES (?, 'Deposit', ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start atomic transaction
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

                updateStmt.setDouble(1, amount);
                updateStmt.setString(2, accountNumber);
                int rowsUpdated = updateStmt.executeUpdate();

                if (rowsUpdated != 1) {
                    conn.rollback();
                    return "Account not found.";
                }

                insertStmt.setString(1, accountNumber);
                insertStmt.setDouble(2, amount);
                insertStmt.setString(3, getCurrentDateTime());
                insertStmt.executeUpdate();

                conn.commit(); // Save both changes together
                return "SUCCESS";
            } catch (SQLException e) {
                safeRollback(conn);
                throw e;
            }
        }
    }

    /**
     * Withdraws money atomically after checking positivity, Rs. 50,000 limit, and balance.
     * Returns "SUCCESS" on completion or an error message describing the failure.
     */
    public String withdraw(String accountNumber, double amount) throws SQLException {
        if (amount <= 0) {
            return "Withdrawal amount must be greater than zero.";
        }
        if (amount > MAX_WITHDRAWAL_LIMIT) {
            return String.format(
                    "Maximum withdrawal limit is Rs. %,.2f per transaction.",
                    MAX_WITHDRAWAL_LIMIT
            );
        }

        String selectSql = "SELECT balance FROM Accounts WHERE account_number = ?";
        String updateSql = "UPDATE Accounts SET balance = balance - ? "
                + "WHERE account_number = ? AND balance >= ?";
        String insertSql = "INSERT INTO Transactions "
                + "(account_number, transaction_type, amount, transaction_date) "
                + "VALUES (?, 'Withdrawal', ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start atomic transaction
            try {
                // 1. Check fresh balance inside the transaction
                double currentBalance;
                try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                    selectStmt.setString(1, accountNumber);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Account not found.";
                        }
                        currentBalance = rs.getDouble("balance");
                    }
                }

                if (currentBalance < amount) {
                    conn.rollback();
                    return String.format(
                            "Insufficient balance. Available: Rs. %,.2f",
                            currentBalance
                    );
                }

                // 2. Deduct balance safely (extra guard ensures balance >= amount)
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setDouble(1, amount);
                    updateStmt.setString(2, accountNumber);
                    updateStmt.setDouble(3, amount);
                    if (updateStmt.executeUpdate() != 1) {
                        conn.rollback();
                        return "Insufficient balance.";
                    }
                }

                // 3. Log the withdrawal transaction
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, accountNumber);
                    insertStmt.setDouble(2, amount);
                    insertStmt.setString(3, getCurrentDateTime());
                    insertStmt.executeUpdate();
                }

                conn.commit(); // Save both changes together
                return "SUCCESS";
            } catch (SQLException e) {
                safeRollback(conn);
                throw e;
            }
        }
    }

    /**
     * Retrieves the most recent transactions (newest first) as an ArrayList.
     */
    public List<Transaction> getMiniStatement(String accountNumber, int limit) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT transaction_id, account_number, transaction_type, amount, transaction_date "
                   + "FROM Transactions "
                   + "WHERE account_number = ? "
                   + "ORDER BY transaction_id DESC "
                   + "LIMIT ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setInt(2, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction tx = new Transaction(
                            rs.getInt("transaction_id"),
                            rs.getString("account_number"),
                            rs.getString("transaction_type"),
                            rs.getDouble("amount"),
                            rs.getString("transaction_date")
                    );
                    transactions.add(tx);
                }
            }
        }
        return transactions;
    }

    private String getCurrentDateTime() {
        return LocalDateTime.now().format(DATE_FORMAT);
    }

    private void safeRollback(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Do not mask the original SQL error
        }
    }
}
