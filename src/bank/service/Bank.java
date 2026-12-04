package bank.service;

import java.util.Optional;
import bank.exception.InsufficientFundsException;
import bank.model.Account;
import bank.model.Customer;
import bank.model.CurrentAccount;
import bank.model.SavingsAccount;
import bank.model.InterestBearing;
import java.util.ArrayList;
import java.util.List;

public class Bank {
    private final List<Account> accounts = new ArrayList<>();

    public SavingsAccount openSavingsAccount(Customer c, double initialDeposit) {
        SavingsAccount account = new SavingsAccount(c, initialDeposit);
        accounts.add(account);
        return account;
    }

    public CurrentAccount openCurrentAccount(Customer c, double initialDeposit, double overdraft) {
        CurrentAccount account = new CurrentAccount(c, initialDeposit, overdraft);
        accounts.add(account);
        return account;
    }

    public void runMonthEnd() {
        for (Account account : accounts) {
            account.processMonthEnd();
        }
    }

    public void printAllAccounts() {
        for (Account account : accounts) {
            System.out.println(account.toString());
        }
    }

    public double getTotalDeposits() {
        double totalBalance = 0;
        for (Account account : accounts) {
            totalBalance += account.getBalance();
        }
        return totalBalance;
    }

    public Optional<Account> findAccount(String accountNumber) {
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return Optional.of(account);
            }
        }
        return Optional.empty();
    }

    public List<Account> getAccountsOf(Customer customer) {
        List<Account> matches = new ArrayList<>();
        for (Account account : accounts) {
            if (account.getOwner().equals(customer)) {
                matches.add(account);
            }
        }
        return matches;
    }

    public boolean transfer(String fromAccNumber, String toAccNumber, double amount) {
        Optional<Account> fromAcc = findAccount(fromAccNumber);
        Optional<Account> toAcc = findAccount(toAccNumber);

        if (fromAcc.isEmpty() || toAcc.isEmpty()) {
            System.out.println("Transfer Failed: Account not found");
            return false;
        }

        try {
            fromAcc.get().withdraw(amount);
            toAcc.get().deposit(amount, "Transfer from " + fromAccNumber);
        } catch (InsufficientFundsException e) {
            System.out.println("Transfer failed: " + e.getMessage());
            return false;
        }
        System.out.println(
                "Transfer successful: " + amount + " transferred from " + fromAccNumber + " to " + toAccNumber);
        return true;
    }

    public void printInterestReport() {
        for (Account account : accounts) {
            // can this account calculate interest? (i.e. is it an instance of
            // InterestBearing)
            if (account instanceof InterestBearing ib) {
                // print account number and interest rate
                System.out.println(String.format("%s earns %.1f%% per year (≈ %.2f LKR this month)",
                        account.getAccountNumber(), // → %s
                        ib.getAnnualInterestRate() * 100, // → %.1f%% (0.06 → 6.0)
                        ib.calculateMonthlyInterest(account.getBalance()))); // → %.2f
            }
        }
    }
}
