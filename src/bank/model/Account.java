package bank.model;

import bank.exception.InsufficientFundsException;

abstract public class Account {
    private final String accountNumber;
    private final Customer owner;
    private double balance;
    private static int nextNumber = 1000;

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

    public final void deposit(double amount) {
        deposit(amount, "Cash deposit");
    }

    public final void deposit(double amount, String note) {
        addFunds(amount, note);
    }

    public final void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("mininum amount is 1 LKR");
        } else if (!canWithdraw(amount)) {
            throw new InsufficientFundsException(accountNumber, amount, balance);
        } else {
            removeFunds(amount, "Withdrawal");
        }
    }

    protected abstract boolean canWithdraw(double amount); /* abstract method */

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

    protected void addFunds(double amount, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance = balance + amount;
        System.out.println("Add Fund Note: " + note);
    }

    protected void removeFunds(double amount, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        balance = balance - amount;
        System.out.println("Remove Fund Note: " + note);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %s balance: %.2f", accountNumber, getAccountType(), owner.getName(), balance);
        // [ACC1000] SAVINGS Nimal balance: 2000.00
    }
}
