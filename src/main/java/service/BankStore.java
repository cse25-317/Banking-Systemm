package service;
import model.Bank; import java.io.*; import java.nio.file.*; import java.security.SecureRandom; import javax.crypto.Cipher; import javax.crypto.spec.*;
// Stores the entire banking record in one encrypted, atomically replaced file.
public class BankStore {
 private final Path file; private final byte[] key;
 public BankStore(Path directory)throws Exception{Files.createDirectories(directory);file=directory.resolve("bank.enc");Path keyFile=directory.resolve("bank.key");if(!Files.exists(keyFile)){if(Files.exists(file))throw new IOException("Missing encryption key.");byte[] k=new byte[32];new SecureRandom().nextBytes(k);Files.write(keyFile,k,StandardOpenOption.CREATE_NEW);try{Files.setPosixFilePermissions(keyFile,java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));}catch(UnsupportedOperationException ignored){}}key=Files.readAllBytes(keyFile);}
 public byte[] snapshot(Bank bank)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();try(ObjectOutputStream o=new ObjectOutputStream(b)){o.writeObject(bank);}return b.toByteArray();}
 public Bank restore(byte[] bytes)throws Exception{try(ObjectInputStream i=new ObjectInputStream(new ByteArrayInputStream(bytes))){return (Bank)i.readObject();}}
 public Bank load(String initialPin)throws Exception{if(!Files.exists(file)){Bank b=new Bank(initialPin);save(b);return b;}byte[] all=Files.readAllBytes(file);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,all,0,12));return restore(cipher.doFinal(all,12,all.length-12));}
 public void save(Bank bank)throws Exception{byte[] iv=new byte[12];new SecureRandom().nextBytes(iv);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,iv));byte[] encrypted=cipher.doFinal(snapshot(bank));Path temp=Files.createTempFile(file.getParent(),"bank-",".tmp");try{try(OutputStream out=Files.newOutputStream(temp)){out.write(iv);out.write(encrypted);}Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}}
}
