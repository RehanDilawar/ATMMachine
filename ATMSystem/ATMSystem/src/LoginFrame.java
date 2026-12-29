import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Login screen where users authenticate with Account Number and PIN.
 */
public class LoginFrame extends BaseFrame implements ActionListener {

    private final ATMOperations atmOperations = new ATMOperations();

    private JTextField accountField;
    private JPasswordField pinField;
    private JButton loginButton;
    private JButton clearButton;
    private JLabel errorLabel;

    public LoginFrame() {
        super("ATM Machine - Login", 500, 470);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        add(createHeaderPanel("WELCOME TO ATM BANKING", "Secure Account Access"), BorderLayout.NORTH);

        // Outer navy wrapper adding margin around white card
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(NAVY_BG);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(24, 38, 24, 38));

        // White login card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(PANEL_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(26, 30, 22, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel cardTitle = new JLabel("Sign In to Your Account", SwingConstants.CENTER);
        cardTitle.setFont(HEADING_FONT);
        cardTitle.setForeground(NAVY_BG);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(cardTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 4, 4, 4);
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        card.add(createFieldLabel("Account Number:"), gbc);

        accountField = new JTextField();
        accountField.setFont(BODY_FONT);
        accountField.setPreferredSize(new Dimension(190, 34));
        accountField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        card.add(accountField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        card.add(createFieldLabel("PIN:"), gbc);

        pinField = new JPasswordField();
        pinField.setFont(BODY_FONT);
        pinField.setPreferredSize(new Dimension(190, 34));
        pinField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        card.add(pinField, gbc);

        // Inline error label (keeps space reserved so layout does not jump)
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(SUBTITLE_FONT);
        errorLabel.setForeground(ERROR_RED);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(6, 4, 4, 4);
        card.add(errorLabel, gbc);

        // Buttons row
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setBackground(PANEL_WHITE);

        loginButton = createStyledButton("Login", PRIMARY_BLUE);
        loginButton.setPreferredSize(new Dimension(120, 40));
        loginButton.addActionListener(this);

        clearButton = createStyledButton("Clear", MUTED_GRAY);
        clearButton.setPreferredSize(new Dimension(110, 40));
        clearButton.addActionListener(this);

        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(8, 0, 10, 0);
        card.add(buttonPanel, gbc);

        // Small demo credentials hint
        JLabel hintLabel = new JLabel("Demo Account: 1001  |  PIN: 1234", SwingConstants.CENTER);
        hintLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.ITALIC, 12));
        hintLabel.setForeground(MUTED_GRAY);
        gbc.gridy = 5;
        gbc.insets = new Insets(8, 0, 0, 0);
        card.add(hintLabel, gbc);

        GridBagConstraints wrapGbc = new GridBagConstraints();
        wrapGbc.fill = GridBagConstraints.HORIZONTAL;
        wrapGbc.weightx = 1.0;
        centerWrapper.add(card, wrapGbc);

        add(centerWrapper, BorderLayout.CENTER);

        // Pressing Enter submits login
        getRootPane().setDefaultButton(loginButton);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginButton) {
            handleLogin();
        } else if (e.getSource() == clearButton) {
            accountField.setText("");
            pinField.setText("");
            errorLabel.setText(" ");
            accountField.requestFocus();
        }
    }

    private void handleLogin() {
        String accountNumber = accountField.getText().trim();
        char[] pinChars = pinField.getPassword();
        String pin = new String(pinChars).trim();
        Arrays.fill(pinChars, ' '); // Clear sensitive array from memory

        if (accountNumber.isEmpty() || pin.isEmpty()) {
            errorLabel.setText("Please enter both Account Number and PIN.");
            showError("Please enter both Account Number and PIN.");
            return;
        }

        try {
            Account account = atmOperations.authenticate(accountNumber, pin);
            if (account != null) {
                errorLabel.setText(" ");
                DashboardFrame dashboard = new DashboardFrame(account);
                dashboard.setVisible(true);
                dispose();
            } else {
                errorLabel.setText("Invalid Account Number or PIN.");
                pinField.setText("");
                showError("Invalid Account Number or PIN. Please try again.");
                pinField.requestFocus();
            }
        } catch (SQLException ex) {
            showError("Database error during login:\n" + ex.getMessage());
        }
    }
}
