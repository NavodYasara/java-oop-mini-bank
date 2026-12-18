package bank.model;

public class FixedDepositAccount extends Account implements InterestBearing {
    private int monthSinceLastPayout = 0;
    private static final int MONTHS_PER_YEAR = 12;
    private static final double ANNUAL_FIX_INTEREST_RATE = 0.09;

    public FixedDepositAccount(Customer owner, double openingBalance) {
        super(owner, openingBalance);
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return false; // NO withdraw at all
    }

    @Override
    public String getAccountType() {
        return "FIXED_DEPOSIT";
    }

    @Override
    public double getAnnualInterestRate() {
        return ANNUAL_FIX_INTEREST_RATE;
    }

    @Override
    public void processMonthEnd() {
        monthSinceLastPayout += 1;

        if (monthSinceLastPayout == MONTHS_PER_YEAR) {
            double fixInterest = calculateYearlyInterest(getBalance());
            addFunds(fixInterest, TransactionType.INTEREST, "Annual interest is added");
            monthSinceLastPayout = 0;
        }
    }

}
