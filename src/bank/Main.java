package bank;

import java.util.List;
import bank.exception.InsufficientFundsException;
import bank.model.Account;
import bank.model.CurrentAccount;
import bank.model.Customer;
import bank.model.SavingsAccount;
import bank.service.Bank;
import bank.notification.EmailNotifier;
import bank.notification.SmsNotifier;
import bank.model.Transaction;
import bank.model.TransactionType;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        // Create objects from the Customers //
        // ########################################################################################

        Customer nimal = new Customer("Nimal", "nimal@sf.com", "0763542345");
        Customer kasun = new Customer("Kasun", "kasun@sf.com", null);

        // print objects in text [ object (Cn)]
        System.out.println(nimal.toString());
        System.out.println(kasun.toString());

        // print total available customers
        System.out.println("Total Customers: " + Customer.getCustomerCount());

        Bank bank = new Bank(List.of(new EmailNotifier(), new SmsNotifier()));

        // Create an account //
        // ###############################################################################

        SavingsAccount nimalSaving = bank.openSavingsAccount(nimal, 20000);
        CurrentAccount kasunCurrent = bank.openCurrentAccount(kasun, 10000, 1000);

        // withdraw //
        // ####################################################################

        try {
            kasunCurrent.withdraw(2000);
            kasunCurrent.withdraw(900);
            kasunCurrent.withdraw(200);
        } catch (InsufficientFundsException e) {
            System.out.println("Withdrawal Failed!: " + e.getMessage());
        }

        bank.printAllAccounts();
        bank.runMonthEnd();
        bank.printAllAccounts();

        try {
            nimal.setEmail("sdfss@fd.com");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------------------------------------------------------------------------
        Account variableName = nimalSaving;
        System.out.println(variableName.getAccountType());

        bank.transfer("ACC1000", "ACC1001", 500);
        bank.transfer("ACC1000", "ACC1001", 5000000);
        bank.transfer("ACC1450", "ACC1001", 500);

        bank.printAllAccounts();
        bank.printInterestReport();

        // Transaction test //
        // ########################################################################################

        try {
            Transaction tx = new Transaction(TransactionType.DEPOSIT, 500, 1500, "Test", LocalDateTime.now());
            System.out.println(tx); // auto-generated toString
            System.out.println(tx.amount()); // getter, no "get"
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        // ---------------------------------------------------------------------------

        nimalSaving.getTransactions().forEach(System.out::println);

        try {
            nimalSaving.getTransactions().clear(); // This will throw an UnsupportedOperationException
        } catch (UnsupportedOperationException e) {
            System.out.println("Cannot modify history (ok)");
        }

    }

}
