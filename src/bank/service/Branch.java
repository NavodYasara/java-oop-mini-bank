package bank.service;

import bank.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Branch {
    private String branchName;
    private List<Account> accounts = new ArrayList<>();

    public Branch(String branchName) {
        this.setBranchName(branchName);
    }

    private void setBranchName(String branchName) {
        if (branchName == null || branchName.isBlank()) {
            throw new IllegalArgumentException("branchName cannot be empty");
        }
        this.branchName = branchName.trim();
    }

    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public void addAccount(Account account) {
        if (accounts == null) {
            throw new IllegalArgumentException("No account created in this branch to get");
        }
        accounts.add(account);
    }

    public double getTotalBalance() {
        double total = 0; // local variable, fresh on every call
        for (Account account : accounts) {
            double balance = account.getBalance();
            total += balance;
        }
        return total;
    }

}
