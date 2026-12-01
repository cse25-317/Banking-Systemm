package service;

import model.*;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.*;

public class BankStore {

 private final String databaseUrl;
 private final Path oldFile;
 private final byte[] key;

 // Constructor
 public BankStore(Path directory) throws Exception {

  Files.createDirectories(directory);

  Path database = directory.resolve("bank.db");

  databaseUrl = "jdbc:sqlite:" + database.toAbsolutePath();

  oldFile = directory.resolve("bank.enc");

  Path keyFile = directory.resolve("bank.key");

  if (!Files.exists(keyFile)) {

   if (Files.exists(oldFile) || Files.exists(database)) {
    throw new IOException("Missing encryption key.");
   }

   byte[] newKey = new byte[32];
   new SecureRandom().nextBytes(newKey);

   Files.write(keyFile, newKey,
           StandardOpenOption.CREATE_NEW);

   try {
    Files.setPosixFilePermissions(
            keyFile,
            java.nio.file.attribute.PosixFilePermissions
                    .fromString("rw-------")
    );
   } catch (UnsupportedOperationException ignored) {
   }
  }

  key = Files.readAllBytes(keyFile);

  createTables();
 }

 // Connect to SQLite
 private Connection connect() throws SQLException {

  Connection connection =
          DriverManager.getConnection(databaseUrl);

  try (Statement statement = connection.createStatement()) {
   statement.execute("PRAGMA foreign_keys = ON");
  }

  return connection;
 }

 // Create database tables
 private void createTables() throws SQLException {

  try (Connection connection = connect();
       Statement statement = connection.createStatement()) {

   statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS bank_data (
                    id INTEGER PRIMARY KEY,
                    data BLOB NOT NULL
                )
                """);

   statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id TEXT PRIMARY KEY,
                    name BLOB NOT NULL,
                    address BLOB NOT NULL,
                    phone BLOB NOT NULL,
                    customer_type BLOB NOT NULL
                )
                """);

   statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS employers (
                    customer_id TEXT PRIMARY KEY,
                    company_name BLOB NOT NULL,
                    company_address BLOB NOT NULL,
                    FOREIGN KEY (customer_id)
                        REFERENCES customers(customer_id)
                )
                """);

   statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number TEXT PRIMARY KEY,
                    customer_id TEXT NOT NULL,
                    account_type BLOB NOT NULL,
                    branch BLOB NOT NULL,
                    balance BLOB NOT NULL,
                    FOREIGN KEY (customer_id)
                        REFERENCES customers(customer_id)
                )
                """);

   statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id INTEGER PRIMARY KEY,
                    account_number TEXT NOT NULL,
                    type BLOB NOT NULL,
                    amount BLOB NOT NULL,
                    balance_after BLOB NOT NULL,
                    reference BLOB NOT NULL,
                    timestamp BLOB NOT NULL,
                    FOREIGN KEY (account_number)
                        REFERENCES accounts(account_number)
                )
                """);
  }
 }

 // Convert bank objects into bytes
 public byte[] snapshot(Bank bank) throws Exception {

  ByteArrayOutputStream bytes =
          new ByteArrayOutputStream();

  try (ObjectOutputStream output =
               new ObjectOutputStream(bytes)) {

   output.writeObject(bank);
  }

  return bytes.toByteArray();
 }

 // Restore saved bank objects
 public Bank restore(byte[] bytes) throws Exception {

  try (ObjectInputStream input =
               new ObjectInputStream(
                       new ByteArrayInputStream(bytes))) {

   return (Bank) input.readObject();
  }
 }

 // Encrypt banking information
 private byte[] encrypt(byte[] data) throws Exception {

  byte[] iv = new byte[12];

  new SecureRandom().nextBytes(iv);

  Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

  cipher.init(
          Cipher.ENCRYPT_MODE,
          new SecretKeySpec(key, "AES"),
          new GCMParameterSpec(128, iv)
  );

  ByteArrayOutputStream output =
          new ByteArrayOutputStream();

  output.write(iv);
  output.write(cipher.doFinal(data));

  return output.toByteArray();
 }

 private byte[] encryptText(String value) throws Exception {

  return encrypt(value.getBytes(
          java.nio.charset.StandardCharsets.UTF_8
  ));
 }

 // Decrypt saved banking information
 private Bank decrypt(byte[] data) throws Exception {

  Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

  cipher.init(
          Cipher.DECRYPT_MODE,
          new SecretKeySpec(key, "AES"),
          new GCMParameterSpec(128, data, 0, 12)
  );

  return restore(
          cipher.doFinal(data, 12, data.length - 12)
  );
 }

 // Load the existing bank
 public Bank load(String initialPin) throws Exception {

  Bank bank = null;

  String sql = "SELECT data FROM bank_data WHERE id = 1";

  try (Connection connection = connect();
       PreparedStatement statement =
               connection.prepareStatement(sql);
       ResultSet result = statement.executeQuery()) {

   if (result.next()) {
    bank = decrypt(result.getBytes("data"));
   }
  }

  if (bank == null) {

   if (Files.exists(oldFile)) {
    bank = decrypt(Files.readAllBytes(oldFile));
   } else {
    bank = new Bank(initialPin);
   }
  }

  save(bank);

  return bank;
 }

 // Save all banking information
 public void save(Bank bank) throws Exception {

  try (Connection connection = connect()) {

   connection.setAutoCommit(false);

   try {

    saveBankRecord(connection, bank);

    try (Statement statement =
                 connection.createStatement()) {

     statement.executeUpdate(
             "DELETE FROM transactions");

     statement.executeUpdate(
             "DELETE FROM accounts");

     statement.executeUpdate(
             "DELETE FROM employers");

     statement.executeUpdate(
             "DELETE FROM customers");
    }

    for (Customer customer : bank.getCustomers()) {

     saveCustomer(connection, customer);

     if (customer.getEmployer() != null) {
      saveEmployer(connection, customer);
     }

     for (Account account : customer.getAccounts()) {

      saveAccount(connection, customer, account);

      for (Transaction transaction :
              account.getHistory()) {

       saveTransaction(
               connection, account, transaction
       );
      }
     }
    }

    connection.commit();

   } catch (Exception e) {

    connection.rollback();
    throw e;
   }
  }
 }

 // Save the encrypted bank record
 private void saveBankRecord(Connection connection, Bank bank)
         throws Exception {

  String sql = """
            INSERT INTO bank_data (id, data)
            VALUES (1, ?)
            ON CONFLICT(id)
            DO UPDATE SET data = excluded.data
            """;

  try (PreparedStatement statement =
               connection.prepareStatement(sql)) {

   statement.setBytes(1, encrypt(snapshot(bank)));

   statement.executeUpdate();
  }
 }

 // Save a customer
 private void saveCustomer(Connection connection,
                           Customer customer) throws Exception {

  String sql = """
            INSERT INTO customers
            (customer_id, name, address, phone, customer_type)
            VALUES (?, ?, ?, ?, ?)
            """;

  try (PreparedStatement statement =
               connection.prepareStatement(sql)) {

   statement.setString(1, customer.getUserId());
   statement.setBytes(2, encryptText(customer.getName()));
   statement.setBytes(3, encryptText(customer.getAddress()));
   statement.setBytes(4, encryptText(customer.getPhone()));
   statement.setBytes(5, encryptText(customer.getType()));

   statement.executeUpdate();
  }
 }

 // Save employer details
 private void saveEmployer(Connection connection,
                           Customer customer) throws Exception {

  Employer employer = customer.getEmployer();

  String sql = """
            INSERT INTO employers
            (customer_id, company_name, company_address)
            VALUES (?, ?, ?)
            """;

  try (PreparedStatement statement =
               connection.prepareStatement(sql)) {

   statement.setString(1, customer.getUserId());
   statement.setBytes(2, encryptText(employer.companyName()));
   statement.setBytes(3, encryptText(employer.companyAddress()));

   statement.executeUpdate();
  }
 }

 // Save a bank account
 private void saveAccount(Connection connection,
                          Customer customer,
                          Account account) throws Exception {

  String sql = """
            INSERT INTO accounts
            (account_number, customer_id, account_type, branch, balance)
            VALUES (?, ?, ?, ?, ?)
            """;

  try (PreparedStatement statement =
               connection.prepareStatement(sql)) {

   statement.setString(1, account.getAccountNumber());
   statement.setString(2, customer.getUserId());
   statement.setBytes(3, encryptText(account.getAccountType()));
   statement.setBytes(4, encryptText(account.getBranch()));
   statement.setBytes(5, encryptText(account.getBalance().toPlainString()));

   statement.executeUpdate();
  }
 }

 // Save a transaction
 private void saveTransaction(Connection connection,
                              Account account,
                              Transaction transaction)
         throws Exception {

  String sql = """
            INSERT INTO transactions
            (account_number, type, amount, balance_after,
             reference, timestamp)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

  try (PreparedStatement statement =
               connection.prepareStatement(sql)) {

   statement.setString(1, account.getAccountNumber());
   statement.setBytes(2, encryptText(transaction.type()));
   statement.setBytes(3, encryptText(transaction.amount().toPlainString()));
   statement.setBytes(4, encryptText(transaction.balanceAfter().toPlainString()));
   statement.setBytes(5, encryptText(transaction.reference()));
   statement.setBytes(6, encryptText(transaction.timestamp().toString()));

   statement.executeUpdate();
  }
 }
}