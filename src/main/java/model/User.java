package model;
import java.io.Serializable;
import java.security.*;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public abstract class User implements Serializable {
 private final String userId, firstName, surname;
 private final byte[] salt = new byte[16];
 private final byte[] pinHash;
 protected User(String id,String first,String last,String pin){
 userId=id; firstName=first; surname=last; new SecureRandom().nextBytes(salt); pinHash=hash(pin);
 }
 private byte[] hash(String pin){try {return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(new PBEKeySpec(pin.toCharArray(),salt,120000,256)).getEncoded();}catch(Exception e){throw new IllegalStateException(e);}}
 public boolean checkPin(String pin){return MessageDigest.isEqual(pinHash,hash(pin));}
 public String getUserId(){return userId;} public String getName(){return (firstName+" "+surname).trim();}
 public abstract String getRole();
}
