# Lana Banking System
Java 21 educational banking project based on THE BANKING SYSTEM LANA.pdf, using ABZA's separation of model, service and GUI as a structural reference. This is a new implementation, not a copy of the ABZA database or source files.

## Start in Codespaces
Extract the ZIP on your computer. Upload the contents of the Lana-Banking-System folder (including the hidden .devcontainer directory) to the root of your GitHub repository. Commit the files, then choose Code > Codespaces > Create codespace. If using an existing codespace, rebuild its container via the command palette (Codespaces: Rebuild Container).

### Console (also works without Maven)
```bash
bash run-console.sh
```
### JavaFX GUI
```bash
mvn clean javafx:run
```
In Codespaces, open the Ports tab and open the forwarded port 6080 in the browser to see the virtual desktop. Keep the port private. If the virtual desktop configuration fails, use the console version. On a local computer with JDK 21 and Maven, the JavaFX window opens on the desktop.

### First login
Demo teller ID: T001, PIN: 2468. Register a customer using the teller menu and note the generated customer ID. Log out and sign in with that ID and the PIN chosen during registration. For a fresh installation set BANK_TELLER_PIN before first launch to replace the demo PIN. Never use real customer data. The console echoes PIN input; the JavaFX form masks it.

## Demonstration sequence
1. Register an employed individual with employer name/address.
2. Log in as the customer and open Savings with P1000, Investment with P500, and Cheque with P0.
3. Try opening Investment with P499.99 and withdrawing from Savings: both must fail.
4. Deposit P100 into Cheque, withdraw P20, inspect balance P80.00 and transaction history.
5. Try withdrawing P81 from Cheque; the balance must remain P80.00.
6. Log out and restart; verify saved history.
7. Run the automated core tests for monthly interest and customer authorization.

```bash
bash test.sh
```

## Documentation alignment
| PDF page | Implementation |
|---|---|
| 3 | Bank, Account subclasses and BankService: registration, login, multiple accounts, transaction rules and balances |
| 4 | BigDecimal currency, PIN hashing, AES-GCM encrypted local data, in-memory login delay, atomic snapshot persistence, simple screens |
| 5 | Customer type field; monthly interest; no overdraft, transfer or account closing |
| 6 | Teller and customer menus; interest processing on launch and JavaFX timer |
| 7 | User, Customer, Teller, Bank, Employer, Account, Transaction, SavingsAccount, InvestmentAccount, ChequeAccount, InterestBearing and Withdrawable |
| 8 | ConsoleUI / BankApplication call BankService.login then Bank.login and User.checkPin |
| 9 | BankService.deposit calls Bank.deposit, Customer.findAccount, Account.deposit and records Transaction |
| 10 | Bank.payMonthlyInterest uses InterestBearing, records interest once per processed month, and BankService rolls back failed saves |

## OOP concepts
- Encapsulation: private balance and history in Account, changed through deposit/debit methods.
- Abstraction: abstract User and Account classes.
- Inheritance: Customer/Teller extend User; the three account classes extend Account.
- Interfaces: InterestBearing is implemented by Savings and Investment; Withdrawable by Investment and Cheque.
- Polymorphism: Bank iterates through Account objects, identifies InterestBearing accounts and calls their rate-specific implementation.

## Design decisions and limitations
- Customer ID and PIN take priority over the generic username/password wording on page 4. Customer types are represented by a field; employer details are optional except when opening Cheque.
- The interview mentions loan records, but no loan rules or use case are provided. Loan issuance is not implemented. No transfers, overdrafts or account closures.
- Local encrypted file persistence replaces ABZA's SQLite database. The key is stored locally alongside the encrypted file; this is educational protection, not production banking security. Keep both files private and back them up together. Run only one application instance at a time. Lockouts reset on restart.
- Interest is checked at launch, during JavaFX operation and between console menu actions. It is paid on month-end or the next launch, once per period. If multiple months are missed while offline, only the latest due month is processed, using the balance at processing time; no historical accrual reconstruction or always-running external scheduler is included.
- The GUI is JavaFX programmatic layout, not FXML/Scene Builder. JavaFX runtime and Codespaces desktop were not tested in the authoring environment because Maven and JavaFX were unavailable. The console and automated tests were compiled using JDK 21; core tests passed.
- This is a learning project, not a real bank application. Review and understand the code before academic submission.
