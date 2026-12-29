/**
 * Model class representing a bank account (demonstrates Encapsulation).
 */
public class Account {

    private String accountNumber;
    private String accountHolder;
    private String pin;
    private double balance;

    public Account(String accountNumber, String accountHolder, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return "Account{number='" + accountNumber + "', holder='" + accountHolder
                + "', balance=" + String.format("%.2f", balance) + "}";
    }
}
