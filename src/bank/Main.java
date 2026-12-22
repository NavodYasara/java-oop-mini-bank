package bank;

import java.util.List;
import bank.exception.InsufficientFundsException;
import bank.model.*;
import bank.service.*;
import bank.notification.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        // Create objects from the Customers //
        /* ------------------------------------------------------------------------ */

        Customer navod = new Customer("Navod", "navod@gmail.com", null);
        Customer nimal = new Customer("Nimal", "nimal@gmail.com", null);
        Customer kasun = new Customer("Kasun", "kasun@gmail.com", null);

        System.out.println("=".repeat(WIDTH));
        System.out.println("                    MINI BANK - DEMO");
        System.out.println("=".repeat(WIDTH));

        // print objects in text [ object (Cn)]
        section("Customers");
        System.out.println("  - " + navod);
        System.out.println("  - " + nimal);
        System.out.println("  - " + kasun);

        // print total available customers
        System.out.println("  Total customers : " + Customer.getCustomerCount());

        Bank bank = new Bank(List.of(new EmailNotifier(), new SmsNotifier(), new WhatsAppNotifier()));

        // Create an accounts //
        /* ------------------------------------------------------------------------ */

        section("Opening accounts (notifications sent)");
        FixedDepositAccount navodFixed = bank.openFixedDepositAccount(navod, new BigDecimal("100000"));
        CurrentAccount kasunCurrent = bank.openCurrentAccount(kasun, new BigDecimal("10000"), new BigDecimal("10000"));
        SavingsAccount nimalSaving = bank.openSavingsAccount(nimal, new BigDecimal("5000"));

        // Branches //
        section("Branch creation");
        /** Create Branches: ------------------------------ */
        Branch galleBranch = new Branch("Galle-Fort");
        galleBranch.addAccount(nimalSaving);
        galleBranch.addAccount(kasunCurrent);

        System.out.println("total balance of the branch: " + galleBranch.getTotalBalance());

        // withdraw //
        /* ------------------------------------------------------------------------ */
        section("Withdrawal");

        try {
            kasunCurrent.withdraw(new BigDecimal("2000"));
            System.out.println("  [ OK ]  Withdrew " + money(new BigDecimal("2000")));
        } catch (InsufficientFundsException e) {
            System.out.println("  [FAIL]  Withdrawal failed: " + e.getMessage());
        }

        /* ------------------------------------------------------------------------ */

        section("Accounts in the bank");
        bank.printAllAccounts();

        /* ------------------------------------------------------------------------ */

        section("Month-end processes");

        // for (int month = 1; month <= 37; month++) {
        // bank.runMonthEnd();
        // System.out.println("Month " + month + ": " + navodFixed.getBalance());
        // }
        // bank.runMonthEnd();

        try {
            navod.setEmail("navod@gmail.com");
        } catch (IllegalArgumentException e) {
            System.out.println("  [FAIL]  " + e.getMessage());
        }

        /* ------------------------------------------------------------------------ */

        // Account variableName = nimalSaving;
        Account navodVariable = navodFixed;
        section("Polymorphism");
        System.out.println("  Navod's account type : " + navodVariable.getAccountType());

        section("Transfer ACC1002 -> ACC1001 (" + money(new BigDecimal("5000")) + ")");
        System.out.println("  From found : " + bank.findAccount("ACC1002").isPresent());
        System.out.println("  To found   : " + bank.findAccount("ACC1001").isPresent());
        bank.transfer("ACC1002", "ACC1001", new BigDecimal("5000"));

        section("Accounts after transfer");
        bank.printAllAccounts();

        section("Interest report");
        bank.printInterestReport();
        System.out.println("  Navod FD balance : " + money(navodFixed.getBalance()));

        // Transaction simulate test
        section("Transaction record");
        /* ------------------------------------------------------------------------ */

        try {
            Transaction tx = new Transaction(TransactionType.DEPOSIT, new BigDecimal("500"), new BigDecimal("1500"), "Test",
                    LocalDateTime.now());
            System.out.println("  " + tx); // auto-generated toString
            System.out.println("  Amount : " + money(tx.amount())); // getter, no "get"
        } catch (IllegalArgumentException e) {
            System.out.println("  [FAIL]  " + e.getMessage());
        }

        /* ------------------------------------------------------------------------ */

        section("Nimal's savings history");
        nimalSaving.getTransactions().forEach(t -> System.out.println("  " + t));
        try {
            nimalSaving.getTransactions().clear(); // This will throw an UnsupportedOperationException
        } catch (UnsupportedOperationException e) {
            System.out.println("  [ OK ]  History cannot be modified from outside");
        }

        /* ------------------------------------------------------------------------ */

        // bank.runMonthEnd();
        section("Self-check: notification on account opening");
        FakeNotifier fakeObj = new FakeNotifier();
        Bank testBank = new Bank(List.of(fakeObj));
        testBank.openSavingsAccount(navod, new BigDecimal("1000"));

        // System.out.println("output" + fakeObj.getMessages());
        if (fakeObj.getMessages().size() == 1 && fakeObj.getMessages().get(0).contains("opened")) {
            System.out.println("  [PASS]  Exactly one 'opened' message was sent");
        } else {
            System.out.println("  [FAIL]  Unexpected notification messages");
        }

        System.out.println();
        System.out.println("=".repeat(WIDTH));

        // BigDecimal challage //
        section("BigDecimal challage");
        /* ------------------------------------------------------------------------ */

        System.out.println(0.1 + 0.2);
        System.out.println(new BigDecimal("0.1").add(new BigDecimal("0.2")));
    }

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

}
