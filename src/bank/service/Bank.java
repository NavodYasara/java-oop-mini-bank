package bank.service;

import java.util.Optional;
import bank.exception.InsufficientFundsException;
import bank.model.Account;
import bank.model.Customer;
import bank.model.FixedDepositAccount;
import bank.model.CurrentAccount;
import bank.model.SavingsAccount;
import bank.model.InterestBearing;
import bank.notification.Notifier;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;

public class Bank {
    private final List<Notifier> notifiers;
    private final List<Account> accounts = new ArrayList<>();

    public Bank(List<Notifier> notifiers) {
        this.notifiers = List.copyOf(notifiers);
    }

    private void notify(Customer customer, String message) {
        for (Notifier notifier : notifiers) {
            notifier.send(customer, message);
        }
    }

    public SavingsAccount openSavingsAccount(Customer c, BigDecimal initialDeposit) {
        SavingsAccount savingAcc = new SavingsAccount(c, initialDeposit);
        accounts.add(savingAcc);
        notify(c, "Your savings account has been opened with initial deposit of " + initialDeposit);
        return savingAcc;
    }

    public CurrentAccount openCurrentAccount(Customer c, BigDecimal initialDeposit, BigDecimal overdraft) {
        CurrentAccount currentAcc = new CurrentAccount(c, initialDeposit, overdraft);
        accounts.add(currentAcc);
        notify(c, "Your new current account has been opened with initial deposit of " + initialDeposit
                + " and overdraft limit of " + overdraft);
        return currentAcc;
    }

    public FixedDepositAccount openFixedDepositAccount(Customer c, BigDecimal initialDeposit) {
        FixedDepositAccount fixedAcc = new FixedDepositAccount(c, initialDeposit);
        accounts.add(fixedAcc);
        notify(c, "Your FD account has been opened with initial deposit of " + initialDeposit);
        return fixedAcc;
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

    public BigDecimal getTotalDeposits() {
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (Account account : accounts) {
            totalBalance = totalBalance.add(account.getBalance());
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

    public boolean transfer(String fromAccNumber, String toAccNumber, BigDecimal amount) {
        Optional<Account> fromAcc = findAccount(fromAccNumber);
        Optional<Account> toAcc = findAccount(toAccNumber);

        if (fromAcc.isEmpty() || toAcc.isEmpty()) {
            System.out.println("Transfer Failed: Account not found");
            return false;
        }

        try {
            fromAcc.get().withdraw(amount);
            notify(fromAcc.get().getOwner(), "Transfer of " + amount + " to account " + toAccNumber + " successful.");

            toAcc.get().deposit(amount, "Transfer from " + fromAccNumber);
            notify(toAcc.get().getOwner(), "Transfer of " + amount + " from account " + fromAccNumber + " successful.");
        } catch (InsufficientFundsException e) {
            System.out.println("Transfer failed: " + e.getMessage());
            notify(fromAcc.get().getOwner(),
                    "Transfer of " + amount + " to account " + toAccNumber + " failed: " + e.getMessage());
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
                        ib.getAnnualInterestRate().multiply(BigDecimal.valueOf(100)), // → %.1f%% (0.06 → 6.0)
                        ib.calculateMonthlyInterest(account.getBalance()))); // → %.2f
            }
        }
    }

}
