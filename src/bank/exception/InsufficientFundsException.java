package bank.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends Exception {
    private final String accountNumber;
    private final BigDecimal requested;
    private final BigDecimal available;

    // Ex: Account ACC1000: cannot withdraw 5000.00 (balance 2000.00)
    public InsufficientFundsException(String accountNumber, BigDecimal requested, BigDecimal available) {
        super(String.format("Account %s: cannot withdraw %.2f (balance %.2f)", accountNumber, requested, available));
        this.accountNumber = accountNumber;
        this.requested = requested;
        this.available = available;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getRequested() {
        return requested;
    }

    public BigDecimal getAvailable() {
        return available;
    }
}
