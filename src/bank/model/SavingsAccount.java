package bank.model;

public class SavingsAccount extends Account implements InterestBearing {
    private static final double MINIMUM_BALANCE = 500;
    private static final double ANNUAL_INTEREST_RATE = 0.06;

    public SavingsAccount(Customer owner, double openingBalance) {
        super(owner, openingBalance);
    }

    @Override
    protected boolean canWithdraw(double amount) {
        double withdrawBalance = getBalance();

        if (MINIMUM_BALANCE > withdrawBalance - amount) {
            return false;
        }
        return true;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    public void addMonthlyInterest() {
        double interest = getBalance() * ANNUAL_INTEREST_RATE / 12;
        System.out.println("Monthly Interest " + interest);
        deposit(interest, "Added monthly interest");
    }

    @Override
    public double getAnnualInterestRate() {
        return ANNUAL_INTEREST_RATE;
    }

    @Override
    public void processMonthEnd() {
        double interest = calculateMonthlyInterest(getBalance());
        deposit(interest, "Added monthly interest");
    }

}
