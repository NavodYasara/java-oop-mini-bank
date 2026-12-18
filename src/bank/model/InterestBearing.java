package bank.model;

public interface InterestBearing {
    double getAnnualInterestRate();  /* public abstract since a Interface method  */ 

    default double calculateMonthlyInterest(double balance) {
        return (balance * getAnnualInterestRate()) / 12;
    }

    default double calculateYearlyInterest(double balance){
        return (balance * getAnnualInterestRate());
    }
}
