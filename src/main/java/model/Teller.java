package model;
public class Teller extends User {
 private final String branch;
 public Teller(String id,String first,String last,String pin,String branch){super(id,first,last,pin);this.branch=branch;}
 public String getBranch(){return branch;} public String getRole(){return "Teller";}
}
