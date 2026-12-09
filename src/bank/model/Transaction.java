package bank.model;

import java.time.LocalDateTime;

public record Transaction(
                TransactionType type,
                double amount,
                double balanceAfter,
                String note,
                LocalDateTime time) {

        public Transaction {
                if (amount < 0) {
                        throw new IllegalArgumentException("Amount cannot be negative");
                }
        }

        @Override
        public String toString() {
                return String.format("%-10s %10.2f -> balance: %10.2f %s", type, amount, balanceAfter, note);
        }
}
