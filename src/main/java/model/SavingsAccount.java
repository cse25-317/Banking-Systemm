package model;
import java.math.*; import java.time.*; import interfaces.*;
public class SavingsAccount extends Account implements InterestBearing {
 public SavingsAccount(String number,String branch,Customer owner){super(number,branch,owner);}
 public String getAccountType(){return "Savings";}  public static final BigDecimal MONTHLY_RATE=new BigDecimal("0.0005"); public BigDecimal getMonthlyInterestRate(){return MONTHLY_RATE;} public BigDecimal calculateInterest(){return interest(MONTHLY_RATE);} public void payInterest(YearMonth month){creditInterest(month,MONTHLY_RATE);}
}
