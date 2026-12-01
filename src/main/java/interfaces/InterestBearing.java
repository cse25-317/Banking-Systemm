package interfaces;
import java.math.BigDecimal; import java.time.YearMonth;
public interface InterestBearing { BigDecimal getMonthlyInterestRate(); BigDecimal calculateInterest(); void payInterest(YearMonth month); }
