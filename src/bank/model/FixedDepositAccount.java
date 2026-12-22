package bank.model;

import java.math.BigDecimal;

public class FixedDepositAccount extends Account implements InterestBearing {
    private int monthSinceLastPayout = 0;
    private static final int MONTHS_PER_YEAR = 12;
    private static final BigDecimal ANNUAL_FIX_INTEREST_RATE = new BigDecimal("0.09");

    public FixedDepositAccount(Customer owner, BigDecimal openingBalance) {
        super(owner, openingBalance);
    }

    @Override
    protected boolean canWithdraw(BigDecimal amount) {
        return false; // NO withdraw at all
    }

    @Override
    public String getAccountType() {
        return "FIXED_DEPOSIT";
    }

    @Override
    public BigDecimal getAnnualInterestRate() {
        return ANNUAL_FIX_INTEREST_RATE;
    }

    @Override
    public void processMonthEnd() {
        monthSinceLastPayout += 1;

        if (monthSinceLastPayout == MONTHS_PER_YEAR) {
            BigDecimal fixInterest = calculateYearlyInterest(getBalance());
            addFunds(fixInterest, TransactionType.INTEREST, "Annual interest is added");
            monthSinceLastPayout = 0;
        }
    }

}
