package model;
import java.math.*; import java.time.*; import interfaces.*;
public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
 public InvestmentAccount(String number,String branch,Customer owner){super(number,branch,owner);}
 public String getAccountType(){return "Investment";}  public static final BigDecimal MONTHLY_RATE=new BigDecimal("0.05"); public BigDecimal getMonthlyInterestRate(){return MONTHLY_RATE;} public BigDecimal calculateInterest(){return interest(MONTHLY_RATE);} public void payInterest(YearMonth month){creditInterest(month,MONTHLY_RATE);} public void withdraw(BigDecimal amount){debit(amount);} public static final BigDecimal MINIMUM_OPENING_DEPOSIT=new BigDecimal("500.00");
}
