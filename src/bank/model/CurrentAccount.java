package bank.model;

public class CurrentAccount extends Account {
    private final double overdraftLimit;
    private static final double withdrawCharge = 2;

    public CurrentAccount(Customer owner, double openingBalance, double overdraftLimit) {
        super(owner, openingBalance);
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit can't be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public CurrentAccount(Customer owner, double openingBalance) {
        this(owner, openingBalance, 1000);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    protected boolean canWithdraw(double amount) {
        return getBalance() - amount >= -overdraftLimit;
    }

    @Override
    public void processMonthEnd() {
        double balance = getBalance();
        if (balance < 0) {
            // todo: charge Rs.25 if balance<0
            removeFunds(25, TransactionType.FEE, "Overdraft fee");
        }
    }

    @Override
    protected void afterWithdraw() {
        removeFunds(withdrawCharge, TransactionType.FEE, "withdraw charge applied");
    }

}
