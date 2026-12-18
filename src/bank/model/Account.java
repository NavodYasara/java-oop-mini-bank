package bank.model;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.util.Collections;
import bank.exception.InsufficientFundsException;

abstract public class Account {
    private final String accountNumber;
    private final Customer owner;
    private double balance;
    private static int nextNumber = 1000;
    private final List<Transaction> transactions = new ArrayList<>();

    /* TRANSACTION ############################################# */

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    private void recordTransaction(TransactionType type, double amount, String note) {
        LocalDateTime time = LocalDateTime.now();
        Transaction tx = new Transaction(type, amount, balance, note, time);
        transactions.add(tx);
    }

    /* ACCOUNT DETAILS ############################################# */

    protected Account(Customer owner, double openingBalance) {        
        if (owner == null) {
            throw new IllegalArgumentException("owner is null");
        }
        this.owner = owner;
        this.accountNumber = "ACC" + (nextNumber++);
        if (openingBalance > 0) {
            deposit(openingBalance, "Opening balance");
        }
    }

    public double getBalance() {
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

    public final void deposit(double amount) {
        deposit(amount, "Cash deposit");
    }

    public final void deposit(double amount, String note) {
        addFunds(amount, TransactionType.DEPOSIT, note);
    }

    public final void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("mininum amount is 1 LKR");
        } else if (!canWithdraw(amount)) {
            throw new InsufficientFundsException(accountNumber, amount, balance);
        } else {
            removeFunds(amount, TransactionType.WITHDRAWAL, "Withdrawal");
            afterWithdraw();
        }
    }

    protected abstract boolean canWithdraw(double amount); /* abstract method */

    protected void addFunds(double amount, TransactionType type, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance += amount;
        recordTransaction(type, amount, note);
    }

    protected void removeFunds(double amount, TransactionType type, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance -= amount;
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
