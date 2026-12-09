package bank.model;

public enum TransactionType {
    DEPOSIT, // customer puts money in (cash, incoming transfer)
    WITHDRAWAL, // customer takes money out (cash, outgoing transfer)
    INTEREST, // bank pays money in at month end (savings)
    FEE // bank takes money out at month end (overdraft fee)
}

