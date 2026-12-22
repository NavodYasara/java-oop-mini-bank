package bank.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account {
    private final BigDecimal overdraftLimit;
    private static final BigDecimal withdrawCharge = new BigDecimal("2");

    public CurrentAccount(Customer owner, BigDecimal openingBalance, BigDecimal overdraftLimit) {
        super(owner, openingBalance);
        if (overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit can't be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public CurrentAccount(Customer owner, BigDecimal openingBalance) {
        this(owner, openingBalance, new BigDecimal("1000"));
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    protected boolean canWithdraw(BigDecimal amount) {
        return getBalance().subtract(amount).compareTo(overdraftLimit.negate()) >= 0;
    }

    @Override
    public void processMonthEnd() {
        BigDecimal balance = getBalance();
        if (balance.compareTo(BigDecimal.ZERO) < 0) {
            // todo: charge Rs.25 if balance<0
            removeFunds(new BigDecimal("25"), TransactionType.FEE, "Overdraft fee");
        }
    }

    @Override
    protected void afterWithdraw() {
        removeFunds(withdrawCharge, TransactionType.FEE, "withdraw charge applied");
    }

}
