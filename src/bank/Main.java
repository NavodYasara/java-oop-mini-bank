package bank;

import java.util.List;
import bank.exception.InsufficientFundsException;
import bank.model.Account;
import bank.model.CurrentAccount;
import bank.model.Customer;
import bank.model.SavingsAccount;
import bank.model.FixedDepositAccount;
import bank.service.Bank;
import bank.notification.EmailNotifier;
import bank.notification.SmsNotifier;
import bank.notification.WhatsAppNotifier;
import bank.model.Transaction;
import bank.model.TransactionType;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        // Create objects from the Customers //
        // ########################################################

        Customer navod = new Customer("Navod", "navod@gmail.com", null);
        // print objects in text [ object (Cn)]
        System.out.println(navod.toString());
        // print total available customers
        System.out.println("Total Customers: " + Customer.getCustomerCount());
        Bank bank = new Bank(List.of(new EmailNotifier(), new SmsNotifier(), new WhatsAppNotifier()));

        // Create an accounts //
        // #######################################################################

        FixedDepositAccount navodFixed = bank.openFixedDepositAccount(navod, 100000);

        // withdraw //
        // #################################################################################

        // try {
        // kasunCurrent.withdraw(2000);
        // } catch (InsufficientFundsException e) {
        // System.out.println("Withdrawal Failed!: " + e.getMessage());
        // }
        System.out.println("All the accounts available in the bank");
        bank.printAllAccounts();
        System.out.println("bank.run MonthEnd()");

        for (int month = 1; month <= 37; month++) {
            bank.runMonthEnd();
            System.out.println("Month " + month + ": " + navodFixed.getBalance());
        }
        //bank.runMonthEnd();
        bank.printAllAccounts();
        try {
            navod.setEmail("navod@gmail.com");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // #############################################################################################

        // Account variableName = nimalSaving;
        Account navodVariable = navodFixed;
        System.out.println("navod's account type: " + navodVariable.getAccountType());
        System.out.println("Try to transfer credit from account: " + bank.findAccount("ACC1002") + "To acc: "
                + bank.findAccount("ACC1001"));
        bank.transfer("ACC1002", "ACC1001", 5000);
        System.out.println("print all accounts:");
        bank.printAllAccounts();
        bank.printInterestReport();
        System.out.println(navodFixed.getBalance());

        // Transaction simulate test
        // //################################################################

        // try {
        // Transaction tx = new Transaction(TransactionType.DEPOSIT, 500, 1500, "Test",
        // LocalDateTime.now());
        // System.out.println(tx); // auto-generated toString
        // System.out.println(tx.amount()); // getter, no "get"
        // } catch (IllegalArgumentException e) {
        // System.out.println(e.getMessage());
        // }

        // ############################################################################################

        // nimalSaving.getTransactions().forEach(System.out::println);
        // try {
        // nimalSaving.getTransactions().clear(); // This will throw an
        // UnsupportedOperationException
        // } catch (UnsupportedOperationException e) {
        // System.out.println("Cannot modify history (ok)");
        // }

        // ############################################################################################

        // bank.runMonthEnd();

    }

}
