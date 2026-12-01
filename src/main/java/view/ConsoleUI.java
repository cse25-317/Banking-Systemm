package view;
import model.*; import service.*; import java.util.*; import java.math.*; import java.nio.file.*;
public class ConsoleUI {
 public static void main(String[] args)throws Exception{
  BankService bank=new BankService(Path.of("data"),System.getenv().getOrDefault("BANK_TELLER_PIN","2468")); Scanner s=new Scanner(System.in);
  while(true){try{System.out.println("\nLANA BANKING SYSTEM | Enter EXIT to quit");String id=ask(s,"User ID");if(id.equalsIgnoreCase("exit"))break;User user=bank.login(id,ask(s,"PIN"));
   while(true){try{bank.runInterest();System.out.println("\nWelcome "+user.getName()+" ("+user.getRole()+")");boolean teller=user instanceof Teller;
    System.out.println(teller?"1 Register customer | 2 Open account | 3 List customers | 0 Logout":"1 Open account | 2 Deposit | 3 Withdraw | 4 Balance and history | 0 Logout");String choice=ask(s,"Choice");if(choice.equals("0")){bank.logout();break;}
    if(teller){switch(choice){case "1":String first=ask(s,"First name / organisation"),last=ask(s,"Surname (optional)"),pin=ask(s,"PIN"),address=ask(s,"Address"),phone=ask(s,"Phone"),type=ask(s,"Type: Individual / Company / Institution");Employer e=null;if(ask(s,"Employed? y/n").equalsIgnoreCase("y"))e=new Employer(ask(s,"Employer name"),ask(s,"Employer address"));System.out.println("Customer ID: "+bank.register(first,last,pin,address,phone,type,e).getUserId());break;case "2":open(bank,s,ask(s,"Customer ID"));break;case "3":for(Customer c:bank.customers())System.out.println(c.getUserId()+" "+c.getName());break;default:throw new BankException("Invalid choice");}}
    else{String cid=user.getUserId();if(choice.equals("1"))open(bank,s,cid);else {for(Account a:bank.accounts(cid))System.out.println(a);if(choice.equals("4")){for(Account a:bank.accounts(cid)){System.out.println(a);for(Transaction t:a.getHistory())System.out.println(t);}}else if(choice.equals("2")||choice.equals("3")){String no=ask(s,"Account number");BigDecimal amount=new BigDecimal(ask(s,"Amount in Pula"));if(choice.equals("2"))bank.deposit(cid,no,amount);else bank.withdraw(cid,no,amount);System.out.println("Transaction successful.");}else throw new BankException("Invalid choice");}}
   }catch(BankException|NumberFormatException e){System.out.println("Error: "+e.getMessage());}}
  }catch(BankException e){System.out.println(e.getMessage());}catch(NoSuchElementException e){break;}}
 }
 static String ask(Scanner s,String prompt){System.out.print(prompt+": ");return s.nextLine().trim();}
 static void open(BankService bank,Scanner s,String id){System.out.println(bank.open(id,ask(s,"Savings / Investment / Cheque"),new BigDecimal(ask(s,"Opening deposit"))));}
}
