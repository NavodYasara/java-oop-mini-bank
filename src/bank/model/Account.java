package bank.model;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Collections;
import bank.exception.InsufficientFundsException;
import java.math.BigDecimal;

abstract public class Account {
    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance = BigDecimal.ZERO;
    private static int nextNumber = 1000;
    private final List<Transaction> transactions = new ArrayList<>();
    

    /* TRANSACTION ############################################# */

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    private void recordTransaction(TransactionType type, BigDecimal amount, String note) {
        LocalDateTime time = LocalDateTime.now();
        Transaction tx = new Transaction(type, amount, balance, note, time);
        transactions.add(tx);
    }

    /* ACCOUNT DETAILS ############################################# */

    protected Account(Customer owner, BigDecimal openingBalance) {
        if (owner == null) {
            throw new IllegalArgumentException("owner is null");
        }
        this.owner = owner;
        this.accountNumber = "ACC" + (nextNumber++);
        if (openingBalance.compareTo(BigDecimal.ZERO) > 0) {
            deposit(openingBalance, "Opening balance");
        }
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Customer getOwner() {
        return owner;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public abstract String getAccountType(); /* abstract method */

    public abstract void processMonthEnd(); /* abstract method */

    /* ACTIONS (TRANSACTION) ############################################# */

    public final void deposit(BigDecimal amount) {
        deposit(amount, "Cash deposit");
    }

    public final void deposit(BigDecimal amount, String note) {
        addFunds(amount, TransactionType.DEPOSIT, note);
    }

    public final void withdraw(BigDecimal amount) throws InsufficientFundsException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("mininum amount is 1 LKR");
        } else if (!canWithdraw(amount)) {
            throw new InsufficientFundsException(accountNumber, amount, balance);
        } else {
            removeFunds(amount, TransactionType.WITHDRAWAL, "Withdrawal");
            afterWithdraw();
        }
    }

    protected abstract boolean canWithdraw(BigDecimal amount); /* abstract method */

    protected void addFunds(BigDecimal amount, TransactionType type, String note) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        // balance += amount;
        balance = balance.add(amount);
        recordTransaction(type, amount, note);
    }

    protected void removeFunds(BigDecimal amount, TransactionType type, String note) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance = balance.subtract(amount);
        recordTransaction(type, amount, note);
    }

    protected void afterWithdraw() {
    };

    @Override
    public String toString() {
        return String.format("[%s] %s %s balance: %.2f", accountNumber, getAccountType(), owner.getName(), balance);
        // [ACC1000] SAVINGS Nimal balance: 2000.00
    }

}
