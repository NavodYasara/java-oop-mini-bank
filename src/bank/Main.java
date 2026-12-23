package bank;

import java.util.List;

import bank.exception.InsufficientFundsException;
import bank.model.*;
import bank.service.*;
import bank.notification.*;
import java.math.BigDecimal;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Bank bank = new Bank(List.of(new EmailNotifier(), new SmsNotifier(), new WhatsAppNotifier()));

        System.out.println("=".repeat(WIDTH));
        System.out.println("                    MINI BANK");
        System.out.println("=".repeat(WIDTH));

        runMenu(bank);
    }

    /** Menu option 1: ask what is needed, then open the right kind of account. */
    private static void openAccountAction(Bank bank) {
        printAcc();
        String type = readText("Acc Type");

        // check the type first, so we don't ask questions for nothing
        if (!type.equals("1") && !type.equals("2") && !type.equals("3")) {
            System.out.println("  [FAIL]  Unknown account type");
            return;
        }

        Customer customer = readCustomer();
        BigDecimal amount = readPositiveAmount("Opening amount");

        switch (type) {
            case "1" -> bank.openSavingsAccount(customer, amount);
            case "2" -> bank.openFixedDepositAccount(customer, amount);
            case "3" -> {
                BigDecimal overdraft = readAmount("Overdraft limit");
                bank.openCurrentAccount(customer, amount, overdraft);
            }
        }
    }

    /** Asks for an account number and returns the account, or null if not found. */
    private static Account askForAccount(Bank bank, String prompt) {
        String number = readText(prompt).trim();
        Account account = bank.findAccount(number).orElse(null);
        if (account == null) {
            System.out.println("  [FAIL]  Account " + number + " not found");
        }
        return account;
    }

    /** Menu option 2. */
    private static void depositAction(Bank bank) {
        Account account = askForAccount(bank, "Account number");
        if (account == null) {
            return;
        }
        BigDecimal amount = readPositiveAmount("Deposit amount");
        try {
            account.deposit(amount);
            System.out.println("  [ OK ]  New balance: " + money(account.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("  [FAIL]  " + e.getMessage());
        }
    }

    /** Menu option 3. */
    private static void withdrawAction(Bank bank) {
        Account account = askForAccount(bank, "Account number");
        if (account == null) {
            return;
        }
        BigDecimal amount = readPositiveAmount("Withdraw amount");
        try {
            account.withdraw(amount);
            System.out.println("  [ OK ]  New balance: " + money(account.getBalance()));
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("  [FAIL]  " + e.getMessage());
        }
    }

    /** Menu option 8: show one account's transaction history. */
    private static void historyAction(Bank bank) {
        Account account = askForAccount(bank, "Account number");
        if (account == null) {
            return;
        }
        section("History of " + account.getAccountNumber());
        account.getTransactions().forEach(t -> System.out.println("  " + t));
    }

    /** Menu option 9: build a branch from account numbers and show its total. */
    private static void branchAction(Bank bank) {
        Branch branch = new Branch(readText("Branch name").trim());
        System.out.println("  Add accounts by number (empty line = finish)");
        while (true) {
            String number = readText("Account number").trim();
            if (number.isEmpty()) {
                break;
            }
            bank.findAccount(number).ifPresentOrElse(
                    branch::addAccount,
                    () -> System.out.println("  [FAIL]  Account " + number + " not found"));
        }
        System.out.println("  Accounts in branch : " + branch.getAccounts().size());
        System.out.println("  Total balance      : " + money(branch.getTotalBalance()));
    }

    /** Menu option 10: prove the bank sends exactly one "opened" notification. */
    private static void selfCheckAction() {
        FakeNotifier fake = new FakeNotifier();
        Bank testBank = new Bank(List.of(fake));
        Customer tester = new Customer("Tester", "tester@example.com", null);
        testBank.openSavingsAccount(tester, new BigDecimal("1000"));
        if (fake.getMessages().size() == 1 && fake.getMessages().get(0).contains("opened")) {
            System.out.println("  [PASS]  Exactly one 'opened' message was sent");
        } else {
            System.out.println("  [FAIL]  Unexpected notification messages");
        }
    }

    /** Menu option 4. */
    private static void transferAction(Bank bank) {
        String from = readText("From account").trim();
        String to = readText("To account").trim();
        BigDecimal amount = readPositiveAmount("Transfer amount");
        try {
            bank.transfer(from, to, amount);
        } catch (IllegalArgumentException e) {
            System.out.println("  [FAIL]  " + e.getMessage());
        }
    }

    private static void runMenu(Bank bank) {
        boolean running = true;

        while (running) {
            printMenu();
            System.out.println();
            String choice = readText("select option");
            switch (choice) {
                case "1" -> openAccountAction(bank);
                case "2" -> depositAction(bank);
                case "3" -> withdrawAction(bank);
                case "4" -> transferAction(bank);
                case "5" -> bank.runMonthEnd();
                case "6" -> bank.printAllAccounts();
                case "7" -> bank.printInterestReport();
                case "8" -> historyAction(bank);
                case "9" -> branchAction(bank);
                case "10" -> selfCheckAction();
                case "0" -> {
                    running = false;
                    System.out.println("Bye");
                }
                default -> System.out.println("unknown Option");
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. Open account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. Month-End");
        System.out.println("6. Print all accounts");
        System.out.println("7. Interest report");
        System.out.println("8. Transaction history");
        System.out.println("9. Branch total");
        System.out.println("10. Self-check (notifications)");
        System.out.println("0. Exit");
    }

    private static void printAcc() {
        System.out.println();
        System.out.println("> 1: Saving");
        System.out.println("> 2: FD");
        System.out.println("> 3: Current");
    }

    private static Scanner in = new Scanner(System.in); // System.in = the keyboard
    private static final int WIDTH = 64;

    /** Prints a heading like: --- Title ------------------ */
    private static void section(String title) {
        String head = "--- " + title + " ";
        System.out.println();
        System.out.println(head + "-".repeat(Math.max(3, WIDTH - head.length())));
    }

    /** 100000 -> "LKR 100,000.00" */
    private static String money(BigDecimal amount) {
        return String.format(java.util.Locale.US, "LKR %,.2f", amount);
    }

    /** Shows "prompt: " and returns whatever the user typed. */
    private static String readText(String prompt) {
        System.out.print("  " + prompt + ": ");
        return in.nextLine();
    }

    /** Keeps asking until the user types a valid number. */
    private static BigDecimal readAmount(String prompt) {
        while (true) {
            try {
                BigDecimal value = new BigDecimal(readText(prompt).trim());
                if (value.signum() < 0) {
                    System.out.println("  [FAIL]  Amount cannot be negative");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("  [FAIL]  Please enter a number, e.g. 5000");
            }
        }
    }

    /** Like readAmount, but 0 is not allowed either. */
    private static BigDecimal readPositiveAmount(String prompt) {
        while (true) {
            BigDecimal value = readAmount(prompt);
            if (value.signum() > 0) {
                return value;
            }
            System.out.println("  [FAIL]  Amount must be more than 0");
        }
    }

    /** Keeps asking until name and email pass Customer's own validation. */
    private static Customer readCustomer() {
        while (true) {
            String name = readText("Name");
            String email = readText("Email");
            try {
                return new Customer(name, email, null);
            } catch (IllegalArgumentException e) {
                System.out.println("  [FAIL]  " + e.getMessage() + " - try again");
            }
        }
    }
}
