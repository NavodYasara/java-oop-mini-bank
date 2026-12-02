package bank.exception;

public class InsufficientFundsException extends Exception {
    private final String accountNumber;
    private final double requested;
    private final double available;

    // Ex: Account ACC1000: cannot withdraw 5000.00 (balance 2000.00)
    public InsufficientFundsException(String accountNumber, double requested, double available) {
        super(String.format("Account %s: cannot withdraw %.2f (balance %.2f)", accountNumber, requested, available));
        this.accountNumber = accountNumber;
        this.requested = requested;
        this.available = available;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getRequested() {
        return requested;
    }

    public double getAvailable() {
        return available;
    }
}
