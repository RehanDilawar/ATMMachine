import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Handles Deposit, Withdraw, Check Balance, and Mini Statement screens.
 */
public class TransactionFrame extends BaseFrame implements ActionListener {

    public static final String MODE_DEPOSIT = "DEPOSIT";
    public static final String MODE_WITHDRAW = "WITHDRAW";
    public static final String MODE_BALANCE = "BALANCE";
    public static final String MODE_STATEMENT = "STATEMENT";

    private static final int MINI_STATEMENT_LIMIT = 10;

    private final DashboardFrame dashboardFrame;
    private final ATMOperations atmOperations = new ATMOperations();
    private final String mode;
    private Account currentAccount;

    private JTextField amountField;
    private JButton submitButton;
    private JButton clearButton;
    private JButton backButton;
    private JLabel balanceDisplayLabel;
    private JLabel statusLabel;

    public TransactionFrame(DashboardFrame dashboardFrame, Account account, String mode) {
        super(getWindowTitle(mode),
                MODE_STATEMENT.equals(mode) ? 650 : 520,
                MODE_STATEMENT.equals(mode) ? 470 : (MODE_BALANCE.equals(mode) ? 380 : 440));
        this.dashboardFrame = dashboardFrame;
        this.currentAccount = account;
        this.mode = mode;

        // Clicking window X returns to Dashboard instead of terminating the app
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                goBackToDashboard();
            }
        });

        buildUI();
    }

    private static String getWindowTitle(String mode) {
        if (MODE_DEPOSIT.equals(mode)) {
            return "ATM Machine - Deposit Money";
        } else if (MODE_WITHDRAW.equals(mode)) {
            return "ATM Machine - Withdraw Money";
        } else if (MODE_BALANCE.equals(mode)) {
            return "ATM Machine - Check Balance";
        }
        return "ATM Machine - Mini Statement";
    }

    private void buildUI() {
        if (MODE_DEPOSIT.equals(mode)) {
            add(createHeaderPanel("DEPOSIT MONEY", "Add funds to your account"), BorderLayout.NORTH);
            add(buildAmountPanel(true), BorderLayout.CENTER);
            getRootPane().setDefaultButton(submitButton);
        } else if (MODE_WITHDRAW.equals(mode)) {
            add(createHeaderPanel("WITHDRAW MONEY",
                    "Daily/transaction limit: " + formatCurrency(ATMOperations.MAX_WITHDRAWAL_LIMIT)),
                    BorderLayout.NORTH);
            add(buildAmountPanel(false), BorderLayout.CENTER);
            getRootPane().setDefaultButton(submitButton);
        } else if (MODE_BALANCE.equals(mode)) {
            add(createHeaderPanel("ACCOUNT BALANCE", "Live balance from your account"), BorderLayout.NORTH);
            add(buildBalancePanel(), BorderLayout.CENTER);
        } else {
            add(createHeaderPanel("MINI STATEMENT", "Your last " + MINI_STATEMENT_LIMIT + " transactions"),
                    BorderLayout.NORTH);
            add(buildMiniStatementPanel(), BorderLayout.CENTER);
        }

        // Bottom back button bar shared across all modes
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 14));
        footer.setBackground(NAVY_BG);
        backButton = createStyledButton("Back to Dashboard", MUTED_GRAY);
        backButton.setPreferredSize(new Dimension(200, 40));
        backButton.addActionListener(this);
        footer.add(backButton);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildAmountPanel(boolean isDeposit) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(NAVY_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 38, 6, 38));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(PANEL_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(22, 26, 20, 26)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;

        JLabel accountLabel = new JLabel(
                currentAccount.getAccountHolder() + "  (A/C: " + currentAccount.getAccountNumber() + ")",
                SwingConstants.CENTER);
        accountLabel.setFont(SUBTITLE_FONT);
        accountLabel.setForeground(MUTED_GRAY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(accountLabel, gbc);

        balanceDisplayLabel = new JLabel("Balance: " + formatCurrency(currentAccount.getBalance()),
                SwingConstants.CENTER);
        balanceDisplayLabel.setFont(HEADING_FONT);
        balanceDisplayLabel.setForeground(NAVY_BG);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(balanceDisplayLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(6, 0, 6, 8);
        card.add(createFieldLabel("Enter Amount (Rs.):"), gbc);

        amountField = new JTextField();
        amountField.setFont(BODY_FONT);
        amountField.setPreferredSize(new Dimension(170, 34));
        amountField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        gbc.gridx = 1;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(6, 0, 6, 0);
        card.add(amountField, gbc);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(SUBTITLE_FONT);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(6, 0, 6, 0);
        card.add(statusLabel, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setBackground(PANEL_WHITE);

        submitButton = createStyledButton(
                isDeposit ? "Confirm Deposit" : "Confirm Withdraw",
                isDeposit ? SUCCESS_GREEN : PRIMARY_BLUE
        );
        submitButton.setPreferredSize(new Dimension(170, 40));
        submitButton.addActionListener(this);

        clearButton = createStyledButton("Clear", MUTED_GRAY);
        clearButton.setPreferredSize(new Dimension(100, 40));
        clearButton.addActionListener(this);

        btnRow.add(submitButton);
        btnRow.add(clearButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(10, 0, 0, 0);
        card.add(btnRow, gbc);

        GridBagConstraints wrapGbc = new GridBagConstraints();
        wrapGbc.fill = GridBagConstraints.HORIZONTAL;
        wrapGbc.weightx = 1.0;
        wrapper.add(card, wrapGbc);
        return wrapper;
    }

    private JPanel buildBalancePanel() {
        refreshLocalAccount();

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(NAVY_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 42, 8, 42));

        JPanel card = new JPanel();
        card.setBackground(PANEL_WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(28, 30, 28, 30)
        ));

        JLabel holderLabel = new JLabel("Account Holder: " + currentAccount.getAccountHolder(),
                SwingConstants.CENTER);
        holderLabel.setFont(LABEL_FONT);
        holderLabel.setForeground(TEXT_DARK);
        holderLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel accNumLabel = new JLabel("Account Number: " + currentAccount.getAccountNumber(),
                SwingConstants.CENTER);
        accNumLabel.setFont(SUBTITLE_FONT);
        accNumLabel.setForeground(MUTED_GRAY);
        accNumLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel captionLabel = new JLabel("AVAILABLE BALANCE", SwingConstants.CENTER);
        captionLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        captionLabel.setForeground(MUTED_GRAY);
        captionLabel.setAlignmentX(CENTER_ALIGNMENT);

        balanceDisplayLabel = new JLabel(formatCurrency(currentAccount.getBalance()), SwingConstants.CENTER);
        balanceDisplayLabel.setFont(BALANCE_FONT);
        balanceDisplayLabel.setForeground(SUCCESS_GREEN);
        balanceDisplayLabel.setAlignmentX(CENTER_ALIGNMENT);

        card.add(holderLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(accNumLabel);
        card.add(Box.createRigidArea(new Dimension(0, 22)));
        card.add(captionLabel);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(balanceDisplayLabel);

        GridBagConstraints wrapGbc = new GridBagConstraints();
        wrapGbc.fill = GridBagConstraints.HORIZONTAL;
        wrapGbc.weightx = 1.0;
        wrapper.add(card, wrapGbc);
        return wrapper;
    }

    private JPanel buildMiniStatementPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(NAVY_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 28, 6, 28));

        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(PANEL_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel infoLabel = new JLabel(
                "Account: " + currentAccount.getAccountNumber()
                        + "  |  Holder: " + currentAccount.getAccountHolder()
                        + "  |  Balance: " + formatCurrency(currentAccount.getBalance()),
                SwingConstants.CENTER
        );
        infoLabel.setFont(LABEL_FONT);
        infoLabel.setForeground(NAVY_BG);
        card.add(infoLabel, BorderLayout.NORTH);

        String[] columns = {"Txn ID", "Type", "Amount (Rs.)", "Date & Time"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        try {
            List<Transaction> transactions = atmOperations.getMiniStatement(
                    currentAccount.getAccountNumber(), MINI_STATEMENT_LIMIT);

            for (Transaction tx : transactions) {
                model.addRow(new Object[]{
                    tx.getTransactionId(),
                    tx.getTransactionType(),
                    String.format("%,.2f", tx.getAmount()),
                    tx.getTransactionDate()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load mini statement:\n" + e.getMessage());
        }

        JTable table = new JTable(model);
        table.setFont(BODY_FONT);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(NAVY_BG);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        // Set comfortable column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);

        // Alignment renderers
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        // Color-code transaction type: Green for Deposit, Red for Withdrawal
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected && value != null) {
                    if ("Deposit".equals(value.toString())) {
                        comp.setForeground(SUCCESS_GREEN);
                    } else {
                        comp.setForeground(ERROR_RED);
                    }
                }
                return comp;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        card.add(scrollPane, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == backButton) {
            goBackToDashboard();
        } else if (source == clearButton) {
            amountField.setText("");
            statusLabel.setText(" ");
            amountField.requestFocus();
        } else if (source == submitButton) {
            handleAmountTransaction();
        }
    }

    private void handleAmountTransaction() {
        String rawInput = amountField.getText().trim();
        double amount = parsePositiveAmount(rawInput);
        if (amount <= 0) {
            return; // Error already displayed
        }

        try {
            boolean isDeposit = MODE_DEPOSIT.equals(mode);
            String result = isDeposit
                    ? atmOperations.deposit(currentAccount.getAccountNumber(), amount)
                    : atmOperations.withdraw(currentAccount.getAccountNumber(), amount);

            if ("SUCCESS".equals(result)) {
                refreshLocalAccount();
                balanceDisplayLabel.setText("Balance: " + formatCurrency(currentAccount.getBalance()));
                String actionWord = isDeposit ? "Deposit" : "Withdrawal";
                statusLabel.setForeground(SUCCESS_GREEN);
                statusLabel.setText(actionWord + " of " + formatCurrency(amount) + " successful!");
                amountField.setText("");
                showSuccess(actionWord + " successful!\n"
                        + "Amount: " + formatCurrency(amount) + "\n"
                        + "Updated Balance: " + formatCurrency(currentAccount.getBalance()));
            } else {
                statusLabel.setForeground(ERROR_RED);
                statusLabel.setText(result);
                showError(result);
            }
        } catch (SQLException ex) {
            statusLabel.setForeground(ERROR_RED);
            statusLabel.setText("Database error occurred.");
            showError("Database error:\n" + ex.getMessage());
        }
    }

    /**
     * Validates user amount input (positive number, up to 2 decimal places).
     * Returns -1 if invalid.
     */
    private double parsePositiveAmount(String input) {
        if (input.isEmpty()) {
            statusLabel.setForeground(ERROR_RED);
            statusLabel.setText("Please enter an amount.");
            showError("Please enter an amount.");
            return -1;
        }
        if (input.startsWith("-")) {
            statusLabel.setForeground(ERROR_RED);
            statusLabel.setText("Amount cannot be negative.");
            showError("Amount cannot be negative. Enter a positive number.");
            return -1;
        }
        if (!input.matches("\\d+(\\.\\d{1,2})?")) {
            statusLabel.setForeground(ERROR_RED);
            statusLabel.setText("Enter a valid numeric amount.");
            showError("Invalid amount. Use digits only (up to 2 decimal places).");
            return -1;
        }

        double value = Double.parseDouble(input);
        if (value <= 0 || Double.isInfinite(value)) {
            statusLabel.setForeground(ERROR_RED);
            statusLabel.setText("Amount must be greater than zero.");
            showError("Amount must be greater than zero.");
            return -1;
        }
        return value;
    }

    private void refreshLocalAccount() {
        try {
            Account refreshed = atmOperations.getAccountByNumber(currentAccount.getAccountNumber());
            if (refreshed != null) {
                currentAccount = refreshed;
            }
        } catch (SQLException e) {
            showError("Could not load updated account balance:\n" + e.getMessage());
        }
    }

    private void goBackToDashboard() {
        dashboardFrame.refreshAccountInfo();
        dashboardFrame.setVisible(true);
        dispose();
    }
}
