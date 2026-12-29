/**
 * Model class representing a single deposit or withdrawal record.
 */
public class Transaction {

    private int transactionId;
    private String accountNumber;
    private String transactionType;
    private double amount;
    private String transactionDate;

    public Transaction(int transactionId, String accountNumber, String transactionType,
                       double amount, String transactionDate) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionDate = transactionDate;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    @Override
    public String toString() {
        return "#" + transactionId + " | " + transactionType
                + " | Rs. " + String.format("%,.2f", amount)
                + " | " + transactionDate;
    }
}
