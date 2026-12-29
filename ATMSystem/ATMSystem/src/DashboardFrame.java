import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Main ATM Dashboard shown after successful login.
 */
public class DashboardFrame extends BaseFrame implements ActionListener {

    private final ATMOperations atmOperations = new ATMOperations();
    private Account currentAccount;

    private JLabel welcomeLabel;
    private JLabel accountNumberLabel;
    private JLabel balanceLabel;

    private JButton depositButton;
    private JButton withdrawButton;
    private JButton checkBalanceButton;
    private JButton miniStatementButton;
    private JButton logoutButton;

    public DashboardFrame(Account account) {
        super("ATM Machine - Dashboard", 620, 520);
        this.currentAccount = account;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
    }

    private void buildUI() {
        add(createHeaderPanel("ATM MAIN DASHBOARD", "Select a banking service below"), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(NAVY_BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(22, 34, 24, 34));

        // White summary card
        JPanel summaryCard = new JPanel();
        summaryCard.setBackground(PANEL_WHITE);
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(20, 26, 20, 26)
        ));
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        welcomeLabel = new JLabel("Welcome, " + currentAccount.getAccountHolder(), SwingConstants.CENTER);
        welcomeLabel.setFont(HEADING_FONT);
        welcomeLabel.setForeground(NAVY_BG);
        welcomeLabel.setAlignmentX(CENTER_ALIGNMENT);

        accountNumberLabel = new JLabel("Account Number: " + currentAccount.getAccountNumber(), SwingConstants.CENTER);
        accountNumberLabel.setFont(SUBTITLE_FONT);
        accountNumberLabel.setForeground(MUTED_GRAY);
        accountNumberLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel balanceCaption = new JLabel("CURRENT AVAILABLE BALANCE", SwingConstants.CENTER);
        balanceCaption.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        balanceCaption.setForeground(MUTED_GRAY);
        balanceCaption.setAlignmentX(CENTER_ALIGNMENT);

        balanceLabel = new JLabel(formatCurrency(currentAccount.getBalance()), SwingConstants.CENTER);
        balanceLabel.setFont(BALANCE_FONT);
        balanceLabel.setForeground(SUCCESS_GREEN);
        balanceLabel.setAlignmentX(CENTER_ALIGNMENT);

        summaryCard.add(welcomeLabel);
        summaryCard.add(Box.createRigidArea(new Dimension(0, 4)));
        summaryCard.add(accountNumberLabel);
        summaryCard.add(Box.createRigidArea(new Dimension(0, 14)));
        summaryCard.add(balanceCaption);
        summaryCard.add(Box.createRigidArea(new Dimension(0, 2)));
        summaryCard.add(balanceLabel);

        // Action buttons card (2x2 grid)
        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 16, 16));
        buttonGrid.setBackground(NAVY_BG);
        buttonGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        depositButton = createStyledButton("Deposit Money", SUCCESS_GREEN);
        withdrawButton = createStyledButton("Withdraw Money", PRIMARY_BLUE);
        checkBalanceButton = createStyledButton("Check Balance", PRIMARY_BLUE);
        miniStatementButton = createStyledButton("Mini Statement", PRIMARY_BLUE);

        depositButton.setPreferredSize(new Dimension(200, 52));
        withdrawButton.setPreferredSize(new Dimension(200, 52));
        checkBalanceButton.setPreferredSize(new Dimension(200, 52));
        miniStatementButton.setPreferredSize(new Dimension(200, 52));

        depositButton.addActionListener(this);
        withdrawButton.addActionListener(this);
        checkBalanceButton.addActionListener(this);
        miniStatementButton.addActionListener(this);

        buttonGrid.add(depositButton);
        buttonGrid.add(withdrawButton);
        buttonGrid.add(checkBalanceButton);
        buttonGrid.add(miniStatementButton);

        // Logout row
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footerPanel.setBackground(NAVY_BG);
        logoutButton = createStyledButton("Logout", ERROR_RED);
        logoutButton.setPreferredSize(new Dimension(180, 42));
        logoutButton.addActionListener(this);
        footerPanel.add(logoutButton);

        content.add(summaryCard);
        content.add(Box.createRigidArea(new Dimension(0, 24)));
        content.add(buttonGrid);
        content.add(Box.createRigidArea(new Dimension(0, 24)));
        content.add(footerPanel);

        add(content, BorderLayout.CENTER);
    }

    /**
     * Reloads fresh balance and account data from SQLite after returning from a transaction.
     */
    public void refreshAccountInfo() {
        try {
            Account refreshed = atmOperations.getAccountByNumber(currentAccount.getAccountNumber());
            if (refreshed != null) {
                currentAccount = refreshed;
                welcomeLabel.setText("Welcome, " + currentAccount.getAccountHolder());
                accountNumberLabel.setText("Account Number: " + currentAccount.getAccountNumber());
                balanceLabel.setText(formatCurrency(currentAccount.getBalance()));
            }
        } catch (SQLException e) {
            showError("Could not refresh balance:\n" + e.getMessage());
        }
    }

    private void openTransactionScreen(String mode) {
        setVisible(false);
        TransactionFrame transactionFrame = new TransactionFrame(this, currentAccount, mode);
        transactionFrame.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == depositButton) {
            openTransactionScreen(TransactionFrame.MODE_DEPOSIT);
        } else if (source == withdrawButton) {
            openTransactionScreen(TransactionFrame.MODE_WITHDRAW);
        } else if (source == checkBalanceButton) {
            openTransactionScreen(TransactionFrame.MODE_BALANCE);
        } else if (source == miniStatementButton) {
            openTransactionScreen(TransactionFrame.MODE_STATEMENT);
        } else if (source == logoutButton) {
            // Clear session reference and return to a blank login screen
            currentAccount = null;
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
