package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public abstract class Account implements Serializable {

 // Account attributes
 private final String accountNumber;
 private final String branch;
 private final Customer owner;

 private BigDecimal balance = new BigDecimal("0.00");

 private final List<Transaction> history = new ArrayList<>();

 private YearMonth lastInterestMonth;

 // Constructor
 protected Account(String number, String branch, Customer owner) {

  this.accountNumber = number;
  this.branch = branch;
  this.owner = owner;

  lastInterestMonth = YearMonth.now(
          ZoneId.of("Africa/Gaborone")
  ).minusMonths(1);
 }

 // Getter methods
 public String getAccountNumber() {
  return accountNumber;
 }

 public String getBranch() {
  return branch;
 }

 public Customer getOwner() {
  return owner;
 }

 public BigDecimal getBalance() {
  return balance;
 }

 public List<Transaction> getHistory() {
  return List.copyOf(history);
 }

 // Abstract method
 public abstract String getAccountType();

 // Validate decimal places
 public static BigDecimal money(BigDecimal amount) {

  if (amount == null) {
   throw new BankException("Enter an amount.");
  }

  try {
   return amount.setScale(2, RoundingMode.UNNECESSARY);

  } catch (ArithmeticException e) {

   throw new BankException(
           "Use at most two decimal places."
   );
  }
 }

 // Deposit money
 public void deposit(BigDecimal amount) {
  deposit(amount, "Deposit");
 }

 public void deposit(BigDecimal amount, String reference) {

  amount = positive(amount);

  BigDecimal newBalance = balance.add(amount);

  record("DEPOSIT", amount, newBalance, reference);
 }

 // Withdraw money
 protected void debit(BigDecimal amount) {

  amount = positive(amount);

  if (amount.compareTo(balance) > 0) {
   throw new BankException("Insufficient funds.");
  }

  BigDecimal newBalance = balance.subtract(amount);

  record("WITHDRAWAL", amount, newBalance, "Withdrawal");
 }

 // Check if amount is greater than zero
 private BigDecimal positive(BigDecimal amount) {

  amount = money(amount);

  if (amount.signum() <= 0) {

   throw new BankException(
           "Amount must be greater than zero."
   );
  }

  return amount;
 }

 // Record a transaction
 private void record(String type, BigDecimal amount,
                     BigDecimal after, String reference) {

  balance = after;

  String transactionReference = reference + "-"
          + UUID.randomUUID().toString().substring(0, 8);

  LocalDateTime date = LocalDateTime.now(
          ZoneId.of("Africa/Gaborone")
  );

  Transaction transaction = new Transaction(
          type,
          amount,
          after,
          transactionReference,
          date
  );

  history.add(transaction);
 }

 // Calculate interest
 protected BigDecimal interest(BigDecimal rate) {

  return balance.multiply(rate)
          .setScale(2, RoundingMode.HALF_UP);
 }

 // Credit monthly interest
 protected void creditInterest(YearMonth month, BigDecimal rate) {

  if (!month.isAfter(lastInterestMonth)) {
   return;
  }

  BigDecimal amount = interest(rate);

  if (amount.signum() > 0) {

   BigDecimal newBalance = balance.add(amount);

   record("INTEREST", amount, newBalance, month.toString());
  }

  lastInterestMonth = month;
 }

 public YearMonth getLastInterestMonth() {
  return lastInterestMonth;
 }

 // Display account information
 @Override
 public String toString() {

  return accountNumber + " | "
          + getAccountType() + " | P" + balance;
 }
}