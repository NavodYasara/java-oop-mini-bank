package bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(
                TransactionType type,
                BigDecimal amount,
                BigDecimal balanceAfter,
                String note,
                LocalDateTime time
        ) {

        public Transaction {
                if (amount.compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalArgumentException("Amount cannot be negative");
                }
        }

        @Override
        public String toString() {
                return String.format("%-10s %10.2f -> balance: %10.2f %s", type, amount, balanceAfter, note);
        }
}
