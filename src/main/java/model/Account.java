package model;
import java.io.Serializable; import java.math.*; import java.time.*; import java.util.*;
public abstract class Account implements Serializable {
 private final String accountNumber,branch; private final Customer owner;
 private BigDecimal balance=new BigDecimal("0.00"); private final List<Transaction> history=new ArrayList<>();
 private YearMonth lastInterestMonth;
 protected Account(String number,String branch,Customer owner){this.accountNumber=number;this.branch=branch;this.owner=owner;lastInterestMonth=YearMonth.now(ZoneId.of("Africa/Gaborone")).minusMonths(1);}
 public String getAccountNumber(){return accountNumber;} public String getBranch(){return branch;} public Customer getOwner(){return owner;}
 public BigDecimal getBalance(){return balance;} public List<Transaction> getHistory(){return List.copyOf(history);}
 public abstract String getAccountType();
 public static BigDecimal money(BigDecimal amount){if(amount==null)throw new BankException("Enter an amount.");try{return amount.setScale(2,RoundingMode.UNNECESSARY);}catch(ArithmeticException e){throw new BankException("Use at most two decimal places.");}}
 public void deposit(BigDecimal amount){deposit(amount,"Deposit");}
 public void deposit(BigDecimal amount,String reference){amount=positive(amount);record("DEPOSIT",amount,balance.add(amount),reference);}
 protected void debit(BigDecimal amount){amount=positive(amount);if(amount.compareTo(balance)>0)throw new BankException("Insufficient funds.");record("WITHDRAWAL",amount,balance.subtract(amount),"Withdrawal");}
 private BigDecimal positive(BigDecimal amount){amount=money(amount);if(amount.signum()<=0)throw new BankException("Amount must be greater than zero.");return amount;}
 private void record(String type,BigDecimal amount,BigDecimal after,String reference){balance=after;history.add(new Transaction(type,amount,after,reference+"-"+UUID.randomUUID().toString().substring(0,8),LocalDateTime.now(ZoneId.of("Africa/Gaborone"))));}
 protected BigDecimal interest(BigDecimal rate){return balance.multiply(rate).setScale(2,RoundingMode.HALF_UP);}
 protected void creditInterest(YearMonth month,BigDecimal rate){if(!month.isAfter(lastInterestMonth))return;BigDecimal amount=interest(rate);if(amount.signum()>0)record("INTEREST",amount,balance.add(amount),month.toString());lastInterestMonth=month;}
 public YearMonth getLastInterestMonth(){return lastInterestMonth;}
 public String toString(){return accountNumber+" | "+getAccountType()+" | P"+balance;}
}
