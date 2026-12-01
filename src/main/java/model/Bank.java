package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import interfaces.InterestBearing;
import interfaces.Withdrawable;

public class Bank implements Serializable {

 private final String name = "Lana Banking System";

 private final List<Customer> customers = new ArrayList<>();
 private final List<Teller> tellers = new ArrayList<>();

 private int nextCustomer = 1;
 private int nextAccount = 1;

 // Bank constructor
 public Bank(String tellerPin) {
  tellers.add(new Teller(
          "T001", "Bank", "Teller", tellerPin, "Main"
  ));
 }

 public String getName() {
  return name;
 }

 public List<Customer> getCustomers() {
  return List.copyOf(customers);
 }

 // User login
 public User login(String id, String pin) {

  for (User user : users()) {

   if (user.getUserId().equalsIgnoreCase(id)
           && user.checkPin(pin)) {

    return user;
   }
  }

  throw new BankException("Invalid ID or PIN.");
 }

 // Combine customers and tellers
 private List<User> users() {

  List<User> list = new ArrayList<>(customers);
  list.addAll(tellers);

  return list;
 }

 // Register a new customer
 public Customer registerCustomer(
         String first,
         String last,
         String pin,
         String address,
         String phone,
         String type,
         Employer employer) {

  if (first.isBlank() || address.isBlank()
          || phone.isBlank()) {

   throw new BankException(
           "Name, address and phone are required."
   );
  }

  if (!List.of("Individual", "Company", "Institution")
          .contains(type)) {

   throw new BankException(
           "Choose Individual, Company or Institution."
   );
  }

  if (!pin.matches("[0-9]{4,8}")) {
   throw new BankException(
           "PIN must contain 4–8 digits."
   );
  }

  if (employer != null) {

   if (employer.companyName().isBlank()
           || employer.companyAddress().isBlank()) {

    throw new BankException(
            "Employer name and address required."
    );
   }
  }

  String customerId =
          String.format("C%03d", nextCustomer++);

  Customer customer = new Customer(
          customerId, first, last, pin,
          address, phone, type, employer
  );

  customers.add(customer);

  return customer;
 }

 // Find a customer
 public Customer customer(String id) {

  for (Customer customer : customers) {

   if (customer.getUserId().equals(id)) {
    return customer;
   }
  }

  throw new BankException("Customer not found.");
 }

 // Open a bank account
 public Account openAccount(
         Customer customer,
         String type,
         BigDecimal opening) {

  opening = Account.money(opening);

  if (opening.signum() < 0) {
   throw new BankException(
           "Opening amount cannot be negative."
   );
  }

  String number =
          String.format("A%05d", nextAccount);

  Account account;

  switch (type) {

   case "Savings":

    account = new SavingsAccount(
            number, "Main", customer
    );
    break;

   case "Investment":

    if (opening.compareTo(
            InvestmentAccount.MINIMUM_OPENING_DEPOSIT
    ) < 0) {

     throw new BankException(
             "Investment requires at least P500.00."
     );
    }

    account = new InvestmentAccount(
            number, "Main", customer
    );
    break;

   case "Cheque":

    if (!customer.isEmployed()) {

     throw new BankException(
             "Cheque account requires employer details."
     );
    }

    account = new ChequeAccount(
            number, "Main", customer
    );
    break;

   default:

    throw new BankException(
            "Choose an account type."
    );
  }

  if (opening.signum() > 0) {
   account.deposit(opening, "Opening deposit");
  }

  customer.addAccount(account);
  nextAccount++;

  return account;
 }

 // Deposit money
 public void deposit(
         Customer customer,
         String number,
         BigDecimal amount) {

  Account account = customer.findAccount(number);

  account.deposit(amount);
 }

 // Withdraw money
 public void withdraw(
         Customer customer,
         String number,
         BigDecimal amount) {

  Account account = customer.findAccount(number);

  if (account instanceof Withdrawable) {

   Withdrawable withdrawable = (Withdrawable) account;
   withdrawable.withdraw(amount);

  } else {

   throw new BankException(
           "Savings withdrawals are not allowed."
   );
  }
 }

 // Pay monthly interest
 public boolean payMonthlyInterest(YearMonth completedMonth) {

  boolean changed = false;

  for (Customer customer : customers) {

   for (Account account : customer.getAccounts()) {

    if (account instanceof InterestBearing) {

     if (completedMonth.isAfter(
             account.getLastInterestMonth())) {

      InterestBearing interest =
              (InterestBearing) account;

      interest.payInterest(completedMonth);

      changed = true;
     }
    }
   }
  }

  return changed;
 }
}