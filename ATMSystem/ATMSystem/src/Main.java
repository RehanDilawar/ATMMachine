import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the ATM Machine Management System.
 * Initializes the database and launches the Login screen.
 */
public class Main {

    public static void main(String[] args) {
        // Use cross-platform Look & Feel so custom button colors display properly on all OSes
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }

        // Create tables and sample data if running for the first time
        try {
            DatabaseConnection.initializeDatabase();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize the database:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Always start Swing GUIs on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
}
