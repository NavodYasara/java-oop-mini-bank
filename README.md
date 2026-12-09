# 🏦 Mini Bank: Learning Object-Oriented Programming in Java

A small console banking system I'm building **from scratch, one OOP concept at a time**. Customers, savings and current accounts, withdrawals with business rules, month-end interest and fees, transfers, and custom exceptions, written in plain Java with no frameworks.

> **Status:** 🟢 Stages 1–10 of 11 complete · 🛠️ Next: final challenges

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
| 💳 **Current account** | Allows an **overdraft** (default 1000, configurable), charges a **25 fee** at month end if the balance is negative |
| 🏧 **Deposits and withdrawals** | Positive amounts only; each account type decides whether a withdrawal is allowed |
| 🏦 **Bank service** | Opens accounts, stores every type in **one list**, runs month-end for all, finds accounts, lists a customer's accounts, totals deposits |
| 🔁 **Transfers** | Handles all three outcomes: success, account not found, insufficient funds |
| ⚠️ **Custom exception** | `InsufficientFundsException` carries the account number, requested amount and available balance |
| 🔔 **Notifications** | Email and SMS on account opening and on transfers sent, received or declined. Customers without a phone get no SMS. Channels are chosen in `Main` and injected into `Bank` |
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
        -double balance
        -List~Transaction~ transactions
        +deposit(double)
        +deposit(double, String)
        +withdraw(double)
        +getTransactions() List~Transaction~
        #canWithdraw(double)* boolean
        #afterWithdraw()
        +getAccountType()* String
        +processMonthEnd()*
        #addFunds(double, TransactionType, String)
        #removeFunds(double, TransactionType, String)
    }

    class Transaction {
        <<record>>
        TransactionType type
        double amount
        double balanceAfter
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
        +getAnnualInterestRate() double
        +calculateMonthlyInterest(double) double
    }

    class SavingsAccount {
        -MINIMUM_BALANCE = 500
        -ANNUAL_INTEREST_RATE = 0.06
        -MAX_WITHDRAWALS_PER_MONTH = 3
        #canWithdraw(double) boolean
        #afterWithdraw()
        +getAnnualInterestRate() double
        +processMonthEnd()
    }

    class CurrentAccount {
        -double overdraftLimit
        #canWithdraw(double) boolean
        +processMonthEnd()
    }

    class Bank {
        -List~Account~ accounts
        +openSavingsAccount(Customer, double) SavingsAccount
        +openCurrentAccount(Customer, double, double) CurrentAccount
        +runMonthEnd()
        +findAccount(String) Optional~Account~
        +getAccountsOf(Customer) List~Account~
        +getTotalDeposits() double
        +transfer(String, String, double) boolean
        +printInterestReport()
    }

    class InsufficientFundsException {
        -String accountNumber
        -double requested
        -double available
    }

    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    InterestBearing <|.. SavingsAccount
    Account o-- Customer : owner
    Account *-- "*" Transaction : history
    Transaction --> TransactionType
    Bank o-- "*" Account : manages
    Account ..> InsufficientFundsException : throws
```

**Packages**

| Package | Responsibility |
|---|---|
| `bank.model` | The domain: `Customer`, `Account` and its subclasses, the `InterestBearing` capability, and the `Transaction` record with its `TransactionType` enum. Each class protects its own rules |
| `bank.notification` | The `Notifier` interface and its email and SMS implementations |
| `bank.service` | `Bank`, which coordinates accounts (opening, month-end, transfers). It holds no account rules itself |
| `bank.exception` | `InsufficientFundsException`, an expected business failure |
| `bank` | `Main`, a demo that exercises everything |

For the reasoning behind each design decision, see **[docs/DESIGN.md](docs/DESIGN.md)**.

---

## 🧠 OOP concepts in this code

| Concept | Where to look |
|---|---|
| **Encapsulation** | [Customer.java](src/bank/model/Customer.java): private fields, validation in the setters, constructor calls the setters |
| **Composition (HAS-A)** | [Account.java](src/bank/model/Account.java): `private final Customer owner` |
| **Overloading** | `Account.deposit(double)` → `deposit(double, String)` |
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
| **Hook method** | `Account.afterWithdraw()` (empty), overridden in `SavingsAccount` to count withdrawals |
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

In VS Code (with the Java extension), open `src/bank/Main.java` and click **Run**. The `.vscode/settings.json` already points the IDE at `src/`.

---

## 🖥 Sample output

```text
[EMAIL to nimal@sf.com] Your savings account has been opened with initial deposit of 20000.0
[SMS to 0763542345] Your savings account has been opened with initial deposit of 20000.0
[EMAIL to kasun@sf.com] Your current account has been opened with initial deposit of 10000.0 and overdraft limit of 1000.0
[ACC1000] SAVINGS Nimal balance: 20000.00
[ACC1001] CURRENT Kasun balance: 6900.00
[ACC1000] SAVINGS Nimal balance: 20100.00
[ACC1001] CURRENT Kasun balance: 6900.00
[EMAIL to sdfss@fd.com] Transfer of 500.0 to account ACC1001 successful.
[SMS to 0763542345] Transfer of 500.0 to account ACC1001 successful.
[EMAIL to kasun@sf.com] Transfer of 500.0 from account ACC1000 successful.
Transfer successful: 500.0 transferred from ACC1000 to ACC1001
Transfer failed: Account ACC1000: cannot withdraw 5000000.00 (balance 19600.00)
[EMAIL to sdfss@fd.com] Transfer of 5000000.0 to account ACC1001 failed: Account ACC1000: cannot withdraw 5000000.00 (balance 19600.00)
[SMS to 0763542345] Transfer of 5000000.0 to account ACC1001 failed: Account ACC1000: cannot withdraw 5000000.00 (balance 19600.00)
Transfer Failed: Account not found
[ACC1000] SAVINGS Nimal balance: 19600.00
[ACC1001] CURRENT Kasun balance: 7400.00
ACC1000 earns 6.0% per year (≈ 98.00 LKR this month)
DEPOSIT      20000.00 -> balance:   20000.00 Opening balance
INTEREST       100.00 -> balance:   20100.00 Added monthly interest
WITHDRAWAL     500.00 -> balance:   19600.00 Withdrawal
Cannot modify history (ok)
```
<sub>Trimmed: a few lines from small experiments in `Main` are left out.</sub>

What this demonstrates:
- **Notifications** go out through every injected channel. Kasun has no phone, so he gets emails but **no SMS**.
- At month end, **one loop** (`runMonthEnd()`) gives the savings account its interest (20000 → 20100). That's polymorphism.
- All three **transfer outcomes**: success, insufficient funds, unknown account.
- The **interest report** lists only the savings account. The current account can't earn interest, so it's skipped.
- Nimal's **transaction history** prints as aligned rows, and trying to `clear()` it from outside is refused.

---

## 📁 Project structure

```text
.
├── src/bank/
│   ├── Main.java                         # demo
│   ├── model/
│   │   ├── Customer.java
│   │   ├── Account.java                  # abstract base, Template Method
│   │   ├── SavingsAccount.java
│   │   ├── CurrentAccount.java
│   │   ├── InterestBearing.java          # interface: "can earn interest"
│   │   ├── Transaction.java              # immutable record
│   │   └── TransactionType.java          # enum
│   ├── notification/
│   │   ├── Notifier.java                 # interface: "can send a message"
│   │   ├── EmailNotifier.java
│   │   └── SmsNotifier.java              # skips customers with no phone
│   ├── service/
│   │   └── Bank.java                     # polymorphic coordinator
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
- [ ] Stage 11: Final challenges

Later ideas: replace `double` with `BigDecimal` for money, add JUnit tests, and add an interactive console menu.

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
