package model;
import java.util.*;
public class Customer extends User {
 private final String address,phone,type; private final Employer employer;
 private final List<Account> accounts=new ArrayList<>();
 public Customer(String id,String first,String last,String pin,String address,String phone,String type,Employer employer){super(id,first,last,pin);this.address=address;this.phone=phone;this.type=type;this.employer=employer;}
 public String getAddress(){return address;} public String getPhone(){return phone;} public String getType(){return type;}
 public Employer getEmployer(){return employer;} public boolean isEmployed(){return employer!=null;}
 public String getRole(){return "Customer";}
 public List<Account> getAccounts(){return List.copyOf(accounts);} void addAccount(Account a){accounts.add(a);}
 public Account findAccount(String number){for(Account a:accounts)if(a.getAccountNumber().equals(number))return a;throw new BankException("Account not found or not yours.");}
}
