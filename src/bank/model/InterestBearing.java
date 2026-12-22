package bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface InterestBearing {
    BigDecimal getAnnualInterestRate();  /* public abstract since a Interface method  */

    default BigDecimal calculateMonthlyInterest(BigDecimal balance) {
        return balance.multiply(getAnnualInterestRate())
                .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
    }

    default BigDecimal calculateYearlyInterest(BigDecimal balance) {
        return balance.multiply(getAnnualInterestRate()).setScale(2, RoundingMode.HALF_UP);
    }
}
