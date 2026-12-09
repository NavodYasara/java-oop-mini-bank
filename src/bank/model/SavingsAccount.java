package bank.model;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double MINIMUM_BALANCE = 500;
    private static final double ANNUAL_INTEREST_RATE = 0.06;
    private int withdrawalsThisMonth = 0;
    private static final int MAX_WITHDRAWALS_PER_MONTH = 3;

    public SavingsAccount(Customer owner, double openingBalance) {
        super(owner, openingBalance);
    }

    @Override
    protected boolean canWithdraw(double amount) {
        double withdrawBalance = getBalance();
        if (withdrawalsThisMonth >= MAX_WITHDRAWALS_PER_MONTH) {
            return false;

        } else if (MINIMUM_BALANCE > withdrawBalance - amount) {
            return false;
        }
        return true;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public double getAnnualInterestRate() {
        return ANNUAL_INTEREST_RATE;
    }

    @Override
    public void processMonthEnd() {
        double interest = calculateMonthlyInterest(getBalance());
        addFunds(interest, TransactionType.INTEREST, "Added monthly interest");
        withdrawalsThisMonth = 0; // Reset withdrawal count
    }

    @Override
    protected void afterWithdraw() {
        withdrawalsThisMonth++;  
    }

}
