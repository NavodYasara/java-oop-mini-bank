# 🏦 Mini Bank: Learning Object-Oriented Programming in Java

A small console banking system I'm building **from scratch, one OOP concept at a time**. Customers, savings, current and fixed-deposit accounts, branches, withdrawals with business rules, month-end interest and fees, transfers, custom exceptions, exact `BigDecimal` money and an interactive console menu, written in plain Java with no frameworks.

> **Status:** 🟢 All 11 stages complete, including every final challenge · 🛠️ Next: JUnit tests

---

## 📖 Table of contents

- [Why I built this](#-why-i-built-this)
- [What it does](#-what-it-does)
- [How I built it](#-how-i-built-it)
- [Architecture](#-architecture)
- [OOP concepts in this code](#-oop-concepts-in-this-code)
- [Running it](#-running-it)
- [Sample output](#-sample-output)
- [Project structure](#-project-structure)
- [What I learned (including my mistakes)](#-what-i-learned-including-my-mistakes)
- [Roadmap](#-roadmap)
- [Documentation](#-documentation)

---

## 🎯 Why I built this

I could explain *encapsulation*, *inheritance* and *polymorphism*, but I couldn't confidently **design** with them. Tutorials show each idea on its own (`Dog extends Animal`), and that never showed me **why** you'd choose one design over another.

So I set myself three rules:

1. **One domain, growing over time.** I keep coming back to the same bank. Each new concept has to solve a real problem in code I already wrote, so I feel why it exists.
2. **I write every line myself.** I used an AI mentor only to set the next requirement and review my code. It never wrote the solution for me.
3. **Break it on purpose.** At every stage I deliberately caused the compile and runtime errors that the concept prevents, so I know what each keyword protects me from.

A bank fits well because it is full of **rules** (minimum balances, overdraft limits, fees, interest), and rules are exactly what OOP helps you protect.

---

## ✨ What it does

| Feature | Details |
|---|---|
| 👤 **Customers** | Auto-generated unique IDs (`C1`, `C2`…), validated name, email and 10-digit phone |
| 💰 **Savings account** | Must keep a **minimum balance of 500**, earns **6% annual interest** (added monthly), allows at most **3 withdrawals a month** |
| 💳 **Current account** | Allows an **overdraft** (default 1000, configurable), charges a **25 fee** at month end if the balance is negative, and a **2 fee on every withdrawal** |
| 🔒 **Fixed deposit account** | **No withdrawals at all**, earns **9% annual interest** paid once every 12 month-ends |
| 🏢 **Branch** | Groups accounts by composition (a branch *has* accounts) and reports its **total balance** |
| 💵 **Exact money** | Every amount is a `BigDecimal`, never a `double`, so `0.1 + 0.2` is exactly `0.3` |
| 🖥 **Console menu** | A `Scanner` menu to open accounts, deposit, withdraw, transfer, run month-end, print accounts, show the interest report and history, total a branch, and run the notification self-check. Bad input re-prompts instead of crashing |
| 🏧 **Deposits and withdrawals** | Positive amounts only; each account type decides whether a withdrawal is allowed |
| 🏦 **Bank service** | Opens accounts, stores every type in **one list**, runs month-end for all, finds accounts, lists a customer's accounts, totals deposits |
| 🔁 **Transfers** | Handles all three outcomes: success, account not found, insufficient funds |
| ⚠️ **Custom exception** | `InsufficientFundsException` carries the account number, requested amount and available balance |
| 🔔 **Notifications** | Email, SMS and WhatsApp on account opening and on transfers sent, received or declined. Customers without a phone get no SMS or WhatsApp message. A `FakeNotifier` records messages in memory for self-checks. Channels are chosen in `Main` and injected into `Bank` |
| 📈 **Interest report** | Lists only accounts that *can* earn interest (`InterestBearing`), with their yearly rate and this month's interest |
| 🧾 **Transaction history** | Every deposit, withdrawal, interest payment and fee is recorded as an immutable `Transaction`. The history is **read-only** from outside |

---

## 🛠 How I built it

I worked through a staged plan ([ASSIGNMENT.md](ASSIGNMENT.md)). Each stage introduced **one** concept, a set of tasks, "break it on purpose" experiments, and a "done when" checklist that had to pass before I moved on.

| Stage | Concept | What I added and why |
|---|---|---|
| 1 | **Class and object** | `Customer` class: the blueprint, then many objects made from it |
| 2 | **Encapsulation** | Private fields and validating setters, with the constructor *reusing* the setters so the rules live in one place. Auto IDs from a `static` counter |
| 3 | **Composition and overloading** | `Account` **has a** `Customer`. `deposit(amount)` delegates to `deposit(amount, note)`, so the logic exists once. No `setBalance()`: money only moves through business actions |
| 4 | **Inheritance** | `SavingsAccount` and `CurrentAccount` **are** Accounts. The same `withdraw()` call behaves differently per type. `this(...)` constructor chaining for a default overdraft |
| 5 | **Abstraction** | `Account` became `abstract`. `withdraw` is `final` (fixed steps) and calls the abstract `canWithdraw` (each child's rule): the **Template Method** pattern. Month-end interest and fees |
| 6 | **Polymorphism** | `Bank` keeps a single `List<Account>`. `runMonthEnd()` is one loop with **no `if`/`instanceof`**. `equals`/`hashCode` on `Customer`, and `Optional` for lookups |
| 7 | **Custom exceptions** | `withdraw` now **throws** a checked `InsufficientFundsException` instead of returning `false`, so the compiler won't let a caller ignore a failed withdrawal |
| 8 | **Interfaces as capabilities** | `InterestBearing` is a **CAN-DO** contract, separate from the IS-A hierarchy. `SavingsAccount extends Account implements InterestBearing`. A `default` method keeps the interest formula in one place. The interest report uses `instanceof InterestBearing ib` to ask about a *capability*, not a concrete class |
| 9 | **Dependency injection** | `Bank` receives a `List<Notifier>` through its constructor and never creates `EmailNotifier`/`SmsNotifier` itself. Switching channels (both, email only, none) changes only `Main`: the **Open/Closed Principle**. `Customer.getPhone()` returns `Optional<String>` |
| 10 | **Immutability** | A `TransactionType` **enum** and an immutable `Transaction` **record**. `getTransactions()` returns `Collections.unmodifiableList`, so callers can read the history but not change it. An `afterWithdraw()` **hook** lets savings accounts count withdrawals without touching the `final` `withdraw()` |
| 11 | **Final challenges** | Added without changing the existing loops: `FixedDepositAccount` (Open/Closed in action: `runMonthEnd()`, `transfer()` and the interest report just work), `WhatsAppNotifier` (only `Main` changes), `FakeNotifier` (a test double, the idea behind unit testing with DI), a per-withdrawal fee through the `afterWithdraw()` hook, `Branch` (composition), `BigDecimal` for all money, and a `Scanner` console menu that turns `Main` into an interactive program |

---

## 🧱 Architecture

```mermaid
classDiagram
    direction LR

    class Customer {
        -String id
        -String name
        -String email
        -String phone
        -static int counter
        +getCustomerCount()$ int
        +setName(String)
        +setEmail(String)
        +setPhone(String)
        +equals(Object) boolean
        +hashCode() int
    }

    class Account {
        <<abstract>>
        -String accountNumber
        -Customer owner
        -BigDecimal balance
        -List~Transaction~ transactions
        +deposit(BigDecimal)
        +deposit(BigDecimal, String)
        +withdraw(BigDecimal)
        +getTransactions() List~Transaction~
        #canWithdraw(BigDecimal)* boolean
        #afterWithdraw()
        +getAccountType()* String
        +processMonthEnd()*
        #addFunds(BigDecimal, TransactionType, String)
        #removeFunds(BigDecimal, TransactionType, String)
    }

    class Transaction {
        <<record>>
        TransactionType type
        BigDecimal amount
        BigDecimal balanceAfter
        String note
        LocalDateTime time
    }

    class TransactionType {
        <<enumeration>>
        DEPOSIT
        WITHDRAWAL
        INTEREST
        FEE
    }

    class InterestBearing {
        <<interface>>
        +getAnnualInterestRate() BigDecimal
        +calculateMonthlyInterest(BigDecimal) BigDecimal
        +calculateYearlyInterest(BigDecimal) BigDecimal
    }

    class SavingsAccount {
        -MINIMUM_BALANCE = 500
        -ANNUAL_INTEREST_RATE = 0.06
        -MAX_WITHDRAWALS_PER_MONTH = 3
        #canWithdraw(BigDecimal) boolean
        #afterWithdraw()
        +getAnnualInterestRate() BigDecimal
        +processMonthEnd()
    }

    class CurrentAccount {
        -BigDecimal overdraftLimit
        -withdrawCharge = 2
        #canWithdraw(BigDecimal) boolean
        #afterWithdraw()
        +processMonthEnd()
    }

    class FixedDepositAccount {
        -ANNUAL_FIX_INTEREST_RATE = 0.09
        #canWithdraw(BigDecimal) boolean
        +getAnnualInterestRate() BigDecimal
        +processMonthEnd()
    }

    class Bank {
        -List~Account~ accounts
        +openSavingsAccount(Customer, BigDecimal) SavingsAccount
        +openCurrentAccount(Customer, BigDecimal, BigDecimal) CurrentAccount
        +openFixedDepositAccount(Customer, BigDecimal) FixedDepositAccount
        +runMonthEnd()
        +findAccount(String) Optional~Account~
        +getAccountsOf(Customer) List~Account~
        +getTotalDeposits() BigDecimal
        +transfer(String, String, BigDecimal) boolean
        +printInterestReport()
    }

    class Branch {
        -String branchName
        -List~Account~ accounts
        +addAccount(Account)
        +getAccounts() List~Account~
        +getTotalBalance() BigDecimal
    }

    class Notifier {
        <<interface>>
        +send(Customer, String)
        +channelName() String
    }

    class InsufficientFundsException {
        -String accountNumber
        -BigDecimal requested
        -BigDecimal available
    }

    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    Account <|-- FixedDepositAccount
    InterestBearing <|.. SavingsAccount
    InterestBearing <|.. FixedDepositAccount
    Notifier <|.. EmailNotifier
    Notifier <|.. SmsNotifier
    Notifier <|.. WhatsAppNotifier
    Notifier <|.. FakeNotifier
    Bank o-- "*" Notifier : injected
    Branch o-- "*" Account : holds
    Account o-- Customer : owner
    Account *-- "*" Transaction : history
    Transaction --> TransactionType
    Bank o-- "*" Account : manages
    Account ..> InsufficientFundsException : throws
```

**Packages**

| Package | Responsibility |
|---|---|
| `bank.model` | The domain: `Customer`, `Account` and its subclasses (savings, current, fixed deposit), the `InterestBearing` capability, and the `Transaction` record with its `TransactionType` enum. Each class protects its own rules |
| `bank.notification` | The `Notifier` interface and its email, SMS, WhatsApp and fake (for self-checks) implementations |
| `bank.service` | `Bank`, which coordinates accounts (opening, month-end, transfers), and `Branch`, a named group of accounts. Neither holds account rules |
| `bank.exception` | `InsufficientFundsException`, an expected business failure |
| `bank` | `Main`, an interactive console menu. It only reads input and calls the other packages; the rules stay in the model |

For the reasoning behind each design decision, see **[docs/DESIGN.md](docs/DESIGN.md)**.

---

## 🧠 OOP concepts in this code

| Concept | Where to look |
|---|---|
| **Encapsulation** | [Customer.java](src/bank/model/Customer.java): private fields, validation in the setters, constructor calls the setters |
| **Composition (HAS-A)** | [Account.java](src/bank/model/Account.java): `private final Customer owner` |
| **Overloading** | `Account.deposit(BigDecimal)` → `deposit(BigDecimal, String)` |
| **Inheritance (IS-A)** | [SavingsAccount.java](src/bank/model/SavingsAccount.java), [CurrentAccount.java](src/bank/model/CurrentAccount.java) |
| **Constructor chaining** | `CurrentAccount(owner, balance)` → `this(owner, balance, 1000)` |
| **Abstraction** | `abstract class Account` with `canWithdraw`, `getAccountType`, `processMonthEnd` |
| **Template Method pattern** | `final withdraw()` defines the steps; subclasses supply `canWithdraw()` |
| **Polymorphism** | [Bank.java](src/bank/service/Bank.java): `runMonthEnd()` loops over `List<Account>` |
| **equals / hashCode contract** | `Customer`: both based on `id` |
| **Optional instead of null** | `Bank.findAccount()` |
| **Checked custom exception** | [InsufficientFundsException.java](src/bank/exception/InsufficientFundsException.java) |
| **Interface (CAN-DO) + `default` method** | [InterestBearing.java](src/bank/model/InterestBearing.java), implemented by `SavingsAccount` |
| **`instanceof` pattern matching** | `Bank.printInterestReport()`: checks a capability, not a concrete class |
| **`enum`** | [TransactionType.java](src/bank/model/TransactionType.java): a fixed set of values the compiler checks |
| **`record` (immutable data)** | [Transaction.java](src/bank/model/Transaction.java): compact constructor validation and a custom `toString()` |
| **Read-only view** | `Account.getTransactions()` returns `Collections.unmodifiableList` |
| **Hook method** | `Account.afterWithdraw()` (empty), overridden in `SavingsAccount` to count withdrawals and in `CurrentAccount` to charge a fee |
| **Open/Closed Principle** | [FixedDepositAccount.java](src/bank/model/FixedDepositAccount.java) and [WhatsAppNotifier.java](src/bank/notification/WhatsAppNotifier.java) were added without editing the loops that use them |
| **Test double (fake)** | [FakeNotifier.java](src/bank/notification/FakeNotifier.java): records messages so `Main` can check them |
| **`BigDecimal` for money** | Amounts, balances and rates in every class. Created from `String`, compared with `compareTo`, never `==` or `equals` |
| **Console input loop** | [Main.java](src/bank/Main.java): `Scanner`, a `switch` menu, and helpers that re-prompt until the input is valid |
| **Composition (collection)** | [Branch.java](src/bank/service/Branch.java): a branch *has* a list of accounts |
| **`static` vs instance** | `Customer.counter` and `Account.nextNumber` (shared), `overdraftLimit` (per object) |

---

## ▶️ Running it

**Requirements:** JDK 17 or newer (developed on JDK 21). No build tool needed.

```bash
# from the project root
javac -d out $(find src -name "*.java")
java -cp out bank.Main
```

On Windows PowerShell:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out bank.Main
```

The program starts a menu and waits for your input, so run it in a terminal (or the VS Code terminal). In VS Code (with the Java extension), open `src/bank/Main.java` and click **Run**. The `.vscode/settings.json` already points the IDE at `src/`.

---

## 🖥 Sample output

```text
================================================================
                    MINI BANK
================================================================

1. Open account        6. Print all accounts
2. Deposit             7. Interest report
3. Withdraw            8. Transaction history
4. Transfer            9. Branch total
5. Month-End          10. Self-check (notifications)
                       0. Exit

  select option: 1
  Acc Type: 1                      (1 = Saving, 2 = FD, 3 = Current)
  Name: Nimal
  Email: nimal@gmail.com
  Opening amount: 20000
[EMAIL to nimal@gmail.com] Your savings account has been opened with initial deposit of 20000

  select option: 3
  Account number: ACC1001
  Withdraw amount: 2000
  [FAIL]  Account ACC1001: cannot withdraw 2000.00 (balance -502.00)

  select option: 4
  From account: ACC1000
  To account: ACC1001
  Transfer amount: 500
[EMAIL to nimal@gmail.com] Transfer of 500 to account ACC1001 successful.
[EMAIL to kasun@gmail.com] Transfer of 500 from account ACC1000 successful.

  select option: 5
  select option: 6
[ACC1000] SAVINGS Nimal balance: 19597.50
[ACC1001] CURRENT Kasun balance: -27.00

  select option: 10
  [PASS]  Exactly one 'opened' message was sent
```
<sub>Trimmed: menus are shown once, and some steps are left out.</sub>

What this demonstrates:
- **Notifications** go out through every injected channel. Customers created from the menu have no phone, so they get an email but **no SMS or WhatsApp message**.
- The **failed withdrawal** is a checked `InsufficientFundsException`, caught in `Main` and shown as `[FAIL]`. The menu keeps running.
- A **transfer** notifies both customers. At **month end**, one loop gives the savings account its interest (19500 → 19597.50) and charges the overdrawn current account its 25 fee. That's polymorphism.
- Money is **exact**: every figure is a `BigDecimal`.
- The **FakeNotifier self-check** prints PASS or FAIL, the idea behind unit tests with dependency injection.

---

## 📁 Project structure

```text
.
├── src/bank/
│   ├── Main.java                         # interactive console menu
│   ├── model/
│   │   ├── Customer.java
│   │   ├── Account.java                  # abstract base, Template Method
│   │   ├── SavingsAccount.java
│   │   ├── CurrentAccount.java
│   │   ├── FixedDepositAccount.java      # no withdrawals, 9% yearly interest
│   │   ├── InterestBearing.java          # interface: "can earn interest"
│   │   ├── Transaction.java              # immutable record
│   │   └── TransactionType.java          # enum
│   ├── notification/
│   │   ├── Notifier.java                 # interface: "can send a message"
│   │   ├── EmailNotifier.java
│   │   ├── SmsNotifier.java              # skips customers with no phone
│   │   ├── WhatsAppNotifier.java         # skips customers with no phone
│   │   └── FakeNotifier.java             # records messages for self-checks
│   ├── service/
│   │   ├── Bank.java                     # polymorphic coordinator
│   │   └── Branch.java                   # a named group of accounts
│   └── exception/
│       └── InsufficientFundsException.java
├── docs/
│   ├── DESIGN.md                         # why the code looks the way it does
│   └── LEARNING_JOURNEY.md               # stage-by-stage log, mistakes and fixes
├── ASSIGNMENT.md                         # the staged workbook I followed
└── PROGRAMMING_NOTEBOOK.md               # reusable rules, Java features + mistakes I made
```

---

## 💡 What I learned (including my mistakes)

Some of the most useful lessons came from bugs I wrote myself:

- **`final` with a value at the declaration ignores the constructor.** I wrote `private final double overdraftLimit = 1000;`, and every account silently got 1000 no matter what I passed in.
- **`new IllegalArgumentException(...)` without `throw` does nothing.** Negative overdraft limits were quietly accepted until I spotted it.
- **Boundaries matter.** I refused a withdrawal that left *exactly* 500 in savings, and charged a fee at a balance of exactly 0. Now I always test a rule with the limit value itself.
- **Getters shouldn't have side effects.** My first `getBalance()` printed to the console, so every caller produced noise.
- **Don't validate inside an exception.** My first `InsufficientFundsException` rejected `requested > available`, which is the only case it exists to report, so it could never be created.
- **Calling `super.method()` in an override** made my "override" behave exactly like the parent.
- **A calculated value does nothing until you use it.** Twice I computed the monthly interest and never deposited it.
- **Label values honestly.** My first interest report printed a monthly *amount* (98.00 LKR) under the heading "Interest Rate".
- **Throwing away a `BigDecimal` result.** `BigDecimal` is immutable, so `balance.add(amount);` changes nothing. You must write `balance = balance.add(amount);`.
- **Let the caller say why.** My `addFunds`/`removeFunds` hard-coded the transaction type, so interest was recorded as a deposit. Passing the type in from the caller fixed it.

The full log, including the stage-by-stage reasoning, is in **[docs/LEARNING_JOURNEY.md](docs/LEARNING_JOURNEY.md)**. The rules I'll reuse in future projects are in **[PROGRAMMING_NOTEBOOK.md](PROGRAMMING_NOTEBOOK.md)**.

---

## 🗺 Roadmap

- [x] Stage 1: Class and object
- [x] Stage 2: Encapsulation
- [x] Stage 3: Composition and overloading
- [x] Stage 4: Inheritance
- [x] Stage 5: Abstraction
- [x] Stage 6: Polymorphism
- [x] Stage 7: Custom exceptions
- [x] Stage 8: Interfaces as capabilities (`InterestBearing`, default methods)
- [x] Stage 9: Interfaces and dependency injection (`Notifier` → email / SMS)
- [x] Stage 10: Immutability (`enum`, `record`, read-only transaction history)
- [x] Stage 11: Final challenges
  - [x] `FixedDepositAccount`
  - [x] `WhatsAppNotifier`
  - [x] `FakeNotifier` self-check
  - [x] Fee on every current-account withdrawal (hook method)
  - [x] `Branch` (composition)
  - [x] `BigDecimal` for money
  - [x] Interactive console menu

Later ideas: add JUnit tests, and store customers and accounts in a database.

---

## 📚 Documentation

| Document | What's inside |
|---|---|
| [docs/DESIGN.md](docs/DESIGN.md) | Every major design decision, the alternatives, and why I chose this one |
| [docs/LEARNING_JOURNEY.md](docs/LEARNING_JOURNEY.md) | What I did at each stage, what went wrong, and what I took away |
| [ASSIGNMENT.md](ASSIGNMENT.md) | The full 11-stage workbook with tasks, experiments and checklists |
| [PROGRAMMING_NOTEBOOK.md](PROGRAMMING_NOTEBOOK.md) | My rule book: technique + tiny example + "mistake I made", plus Java features I researched (`Optional`, generics, casting…) |

---

<sub>Built as a hands-on learning project. Feedback and suggestions are welcome: open an issue.</sub>
