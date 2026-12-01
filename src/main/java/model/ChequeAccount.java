package model;
import java.math.*; import java.time.*; import interfaces.*;
public class ChequeAccount extends Account implements Withdrawable {
 public ChequeAccount(String number,String branch,Customer owner){super(number,branch,owner);}
 public String getAccountType(){return "Cheque";}  public void withdraw(BigDecimal amount){debit(amount);} public Employer getEmployer(){return getOwner().getEmployer();}
}
