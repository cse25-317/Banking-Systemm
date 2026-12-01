package service;
import model.*; import java.math.*; import java.time.*; import java.util.*; import java.nio.file.*;
public class BankService {
 private Bank bank; private final BankStore store; private String sessionId;
 private final Map<String,Integer> failures=new HashMap<>(); private final Map<String,Instant> blocked=new HashMap<>();
 public BankService(Path folder,String pin)throws Exception{store=new BankStore(folder);bank=store.load(pin);runInterest();}
 public User login(String id,String pin){sessionId=null;id=id.trim().toUpperCase(Locale.ROOT);if(blocked.getOrDefault(id,Instant.EPOCH).isAfter(Instant.now()))throw new BankException("Too many attempts. Try after 30 seconds.");try{User u=bank.login(id,pin);sessionId=u.getUserId();failures.remove(id);blocked.remove(id);return u;}catch(BankException e){int count=failures.merge(id,1,Integer::sum);if(count>=3){blocked.put(id,Instant.now().plusSeconds(30));failures.remove(id);}throw e;}}
 public void logout(){sessionId=null;} private boolean teller(){return "T001".equals(sessionId);} private void requireTeller(){if(!teller())throw new BankException("Teller access required.");}
 private Customer own(String id){if(sessionId==null||(!teller()&&!sessionId.equals(id)))throw new BankException("Access denied.");return bank.customer(id);}
 public List<Customer> customers(){requireTeller();return bank.getCustomers();} public List<Account> accounts(String id){return own(id).getAccounts();}
 private interface Change<T>{T run();}
 private <T>T change(Change<T> action){try{byte[] before=store.snapshot(bank);try{T result=action.run();store.save(bank);return result;}catch(Exception e){bank=store.restore(before);if(e instanceof BankException b)throw b;throw new BankException("Could not save changes.");}}catch(BankException e){throw e;}catch(Exception e){throw new BankException("Storage error.");}}
 public Customer register(String first,String last,String pin,String address,String phone,String type,Employer employer){requireTeller();return change(()->bank.registerCustomer(first,last,pin,address,phone,type,employer));}
 public Account open(String id,String type,BigDecimal amount){return change(()->bank.openAccount(own(id),type,amount));}
 public void deposit(String id,String number,BigDecimal amount){if(teller())throw new BankException("Log in as the customer to transact.");change(()->{bank.deposit(own(id),number,amount);return null;});}
 public void withdraw(String id,String number,BigDecimal amount){if(teller())throw new BankException("Log in as the customer to transact.");change(()->{bank.withdraw(own(id),number,amount);return null;});}
 public void runInterest(){YearMonth now=YearMonth.now(ZoneId.of("Africa/Gaborone"));LocalDate today=LocalDate.now(ZoneId.of("Africa/Gaborone"));YearMonth due=today.getDayOfMonth()==today.lengthOfMonth()?now:now.minusMonths(1);change(()->{bank.payMonthlyInterest(due);return null;});}
}
