import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Parent JFrame class providing shared ATM colors, fonts, and UI helper methods.
 * Demonstrates Inheritance: LoginFrame, DashboardFrame, and TransactionFrame extend this class.
 */
public class BaseFrame extends JFrame {

    // Color palette
    protected static final Color NAVY_BG = new Color(15, 32, 65);
    protected static final Color NAVY_HEADER = new Color(10, 22, 46);
    protected static final Color PANEL_WHITE = Color.WHITE;
    protected static final Color PRIMARY_BLUE = new Color(29, 104, 196);
    protected static final Color SUCCESS_GREEN = new Color(25, 135, 84);
    protected static final Color ERROR_RED = new Color(200, 40, 40);
    protected static final Color MUTED_GRAY = new Color(108, 117, 125);
    protected static final Color TEXT_DARK = new Color(33, 37, 41);
    protected static final Color BORDER_LIGHT = new Color(210, 218, 230);

    // Consistent fonts
    protected static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);
    protected static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 13);
    protected static final Font HEADING_FONT = new Font("SansSerif", Font.BOLD, 18);
    protected static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    protected static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    protected static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);
    protected static final Font BALANCE_FONT = new Font("SansSerif", Font.BOLD, 28);

    public BaseFrame(String title, int width, int height) {
        super(title);
        setSize(width, height);
        setResizable(false);
        setLocationRelativeTo(null); // Center on screen
        getContentPane().setBackground(NAVY_BG);
        setLayout(new BorderLayout());
    }

    /**
     * Builds a dark navy header bar with title and subtitle.
     */
    protected JPanel createHeaderPanel(String title, String subtitle) {
        JPanel header = new JPanel();
        header.setBackground(NAVY_HEADER);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 16, 25));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel(subtitle, SwingConstants.CENTER);
        subLabel.setFont(SUBTITLE_FONT);
        subLabel.setForeground(new Color(185, 204, 230));
        subLabel.setAlignmentX(CENTER_ALIGNMENT);

        header.add(titleLabel);
        header.add(Box.createRigidArea(new Dimension(0, 4)));
        header.add(subLabel);
        return header;
    }

    /**
     * Creates a consistently styled ATM button.
     */
    protected JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        return button;
    }

    protected JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }

    protected String formatCurrency(double amount) {
        return String.format("Rs. %,.2f", amount);
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "ATM Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Transaction Successful", JOptionPane.INFORMATION_MESSAGE);
    }
}
