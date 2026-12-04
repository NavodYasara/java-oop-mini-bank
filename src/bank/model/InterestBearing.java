package bank.model;

public interface InterestBearing {
    double getAnnualInterestRate();

    default double calculateMonthlyInterest(double balance) {
        return (balance * getAnnualInterestRate()) / 12;
    }
    
}
