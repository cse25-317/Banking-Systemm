package model;
import java.io.Serializable; import java.math.*; import java.time.*; import java.util.*; import interfaces.*;
public class Bank implements Serializable {
 private final String name="Lana Banking System";
 private final List<Customer> customers=new ArrayList<>(); private final List<Teller> tellers=new ArrayList<>();
 private int nextCustomer=1,nextAccount=1;
 public Bank(String tellerPin){tellers.add(new Teller("T001","Bank","Teller",tellerPin,"Main"));}
 public String getName(){return name;} public List<Customer> getCustomers(){return List.copyOf(customers);}
 public User login(String id,String pin){for(User u:users())if(u.getUserId().equalsIgnoreCase(id)&&u.checkPin(pin))return u;throw new BankException("Invalid ID or PIN.");}
 private List<User> users(){List<User> list=new ArrayList<>(customers);list.addAll(tellers);return list;}
 public Customer registerCustomer(String first,String last,String pin,String address,String phone,String type,Employer employer){
 if(first.isBlank()||address.isBlank()||phone.isBlank())throw new BankException("Name, address and phone are required.");
 if(!List.of("Individual","Company","Institution").contains(type))throw new BankException("Choose Individual, Company or Institution.");
 if(!pin.matches("[0-9]{4,8}"))throw new BankException("PIN must contain 4–8 digits.");
 if(employer!=null&&(employer.companyName().isBlank()||employer.companyAddress().isBlank()))throw new BankException("Employer name and address required.");
 Customer c=new Customer(String.format("C%03d",nextCustomer++),first,last,pin,address,phone,type,employer);customers.add(c);return c;}
 public Customer customer(String id){for(Customer c:customers)if(c.getUserId().equals(id))return c;throw new BankException("Customer not found.");}
 public Account openAccount(Customer c,String type,BigDecimal opening){opening=Account.money(opening);if(opening.signum()<0)throw new BankException("Opening amount cannot be negative.");
 String number=String.format("A%05d",nextAccount);Account a;
 switch(type){case "Savings":a=new SavingsAccount(number,"Main",c);break;
 case "Investment":if(opening.compareTo(InvestmentAccount.MINIMUM_OPENING_DEPOSIT)<0)throw new BankException("Investment requires at least P500.00.");a=new InvestmentAccount(number,"Main",c);break;
 case "Cheque":if(!c.isEmployed())throw new BankException("Cheque account requires employer details.");a=new ChequeAccount(number,"Main",c);break;
 default:throw new BankException("Choose an account type.");}
 if(opening.signum()>0)a.deposit(opening,"Opening deposit");c.addAccount(a);nextAccount++;return a;}
 public void deposit(Customer c,String number,BigDecimal amount){c.findAccount(number).deposit(amount);}
 public void withdraw(Customer c,String number,BigDecimal amount){Account a=c.findAccount(number);if(a instanceof Withdrawable w)w.withdraw(amount);else throw new BankException("Savings withdrawals are not allowed.");}
 public boolean payMonthlyInterest(YearMonth completedMonth){boolean changed=false;for(Customer c:customers)for(Account a:c.getAccounts())if(a instanceof InterestBearing i && completedMonth.isAfter(a.getLastInterestMonth())){i.payInterest(completedMonth);changed=true;}return changed;}
}
