package bank.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account implements InterestBearing {
    private static final BigDecimal MINIMUM_BALANCE = new BigDecimal("500");
    private static final BigDecimal ANNUAL_INTEREST_RATE = new BigDecimal("0.06");
    private int withdrawalsThisMonth = 0;
    private static final int MAX_WITHDRAWALS_PER_MONTH = 3;

    public SavingsAccount(Customer owner, BigDecimal openingBalance) {
        super(owner, openingBalance);
    }

    @Override
    protected boolean canWithdraw(BigDecimal amount) {
        BigDecimal withdrawBalance = getBalance();
        if (withdrawalsThisMonth >= MAX_WITHDRAWALS_PER_MONTH) {
            return false;

        } else if (MINIMUM_BALANCE.compareTo(withdrawBalance.subtract(amount)) > 0) {
            return false;
        }
        return true;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public BigDecimal getAnnualInterestRate() {
        return ANNUAL_INTEREST_RATE;
    }

    @Override
    public void processMonthEnd() {
        BigDecimal interest = calculateMonthlyInterest(getBalance());
        addFunds(interest, TransactionType.INTEREST, "Added monthly interest");
        withdrawalsThisMonth = 0; // Reset withdrawal count
    }

    @Override
    protected void afterWithdraw() {
        withdrawalsThisMonth++;  
    }

}
