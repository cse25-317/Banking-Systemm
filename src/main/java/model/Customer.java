package model;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {

 // Customer attributes
 private final String address;
 private final String phone;
 private final String type;
 private final Employer employer;

 // List of customer bank accounts
 private final List<Account> accounts = new ArrayList<>();

 // Constructor
 public Customer(String id, String first, String last,
                 String pin, String address, String phone,
                 String type, Employer employer) {

  super(id, first, last, pin);

  this.address = address;
  this.phone = phone;
  this.type = type;
  this.employer = employer;
 }

 // Get customer address
 public String getAddress() {
  return address;
 }

 // Get phone number
 public String getPhone() {
  return phone;
 }

 // Get customer type
 public String getType() {
  return type;
 }

 // Get employer details
 public Employer getEmployer() {
  return employer;
 }

 // Check if customer is employed
 public boolean isEmployed() {
  return employer != null;
 }

 // Return user role
 @Override
 public String getRole() {
  return "Customer";
 }

 // Get all customer accounts
 public List<Account> getAccounts() {
  return List.copyOf(accounts);
 }

 // Add a new bank account
 void addAccount(Account account) {
  accounts.add(account);
 }

 // Find a customer's bank account
 public Account findAccount(String number) {

  for (Account account : accounts) {

   if (account.getAccountNumber().equals(number)) {
    return account;
   }
  }

  throw new BankException("Account not found or not yours.");
 }
}