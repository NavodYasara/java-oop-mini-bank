# 🏦 OOP Assignment: Build a Mini Bank System in Java

> **Goal:** learn the core concepts of Object-Oriented Programming by **building** a real-looking project from an empty folder.
> Nobody hands you code here. You get the idea, the requirements and a way to check your work. You write everything yourself.

---

## 📌 How to use this assignment

1. Work through the stages **in order**. Each stage builds on the one before.
2. In each stage:
   - read **💡 The idea**
   - do the **🛠 Tasks**
   - run your code and compare it with **▶ Check your work**
   - do **🧪 Break it on purpose**. You learn a lot from compiler errors.
   - answer the **❓ Think questions** out loud or in a notebook, **then** open the hidden answers
   - tick every box in **✅ Done when** before moving on
3. **Stuck?** Open the **🆘 Hints**. They start small and get bigger. Only open the next hint if the previous one didn't help.
4. **Type everything yourself.** No copy-paste. Your fingers learn too.
5. When a stage is finished, tick it in the progress tracker below.

> 🔒 A finished reference version is in the hidden `.solution/` folder. **Don't open it** until you've finished the whole assignment. Then compare: different isn't wrong, but you'll spot ideas you can improve.
>
> 🤖 If you're working with Claude again later, just say *"review my Stage N"* and it will review your code like a mentor.

### ▶ How to compile and run (always from the `Learn OOP` folder)

PowerShell:
```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out bank.Main
```
Git Bash:
```bash
javac -d out $(find src -name "*.java") && java -cp out bank.Main
```

> 💡 Optional but recommended: run `git init` now and **commit after every stage** (`git commit -m "Stage 3 done"`). It's real-world practice, and you can always go back.

---

## 📊 Progress tracker

- [✅] Stage 1: Class and object
- [✅] Stage 2: Encapsulation
- [✅] Stage 3: Composition and overloading (`Account`)
- [✅] Stage 4: Inheritance (`SavingsAccount`, `CurrentAccount`)
- [✅] Stage 5: Abstraction (abstract class)
- [✅] Stage 6: Polymorphism (`Bank` service)
- [✅] Stage 7: Custom exceptions
- [✅] Stage 8: Interfaces as capabilities (`InterestBearing`)
- [✅] Stage 9: Interfaces and dependency injection (`Notifier`)
- [✅] Stage 10: Immutability (`enum`, `record`, transaction history)
- [ ] Stage 11: Final challenges (prove you've mastered it)

### 📂 The structure you'll have at the end

```
src/bank/
├── Main.java
├── model/          Customer, Account, SavingsAccount, CurrentAccount,
│                   InterestBearing, Transaction, TransactionType
├── exception/      InsufficientFundsException
├── notification/   Notifier, EmailNotifier, SmsNotifier
└── service/        Bank
```
This is the same layering a **Spring Boot** project uses (`model` = entities, `service` = business logic).

---
---

## Stage 1: Your first class and object

### 💡 The idea
A **class** is a blueprint, like the design of a house. An **object** is a real house built from that design.
You write the blueprint **once** and build as many objects from it as you need with `new`.

**In real projects:** every "thing" your app deals with (User, Product, Order, Invoice) is a class.

### 🛠 Tasks
1. Create the folders `src/bank/model/`.
2. Create `src/bank/model/Customer.java` in package `bank.model` with:
   - 4 fields: `id`, `name`, `email`, `phone` (all `String`)
   - a **constructor** that takes `name`, `email` and `phone` and stores them
   - for now, set `id` to any fixed value like `"C1"` (Stage 2 fixes this)
   - one **getter** per field: `getId()`, `getName()`, `getEmail()`, `getPhone()`
   - a `toString()` method that returns, for example, `Nimal Perera (C1)`
3. Create `src/bank/Main.java` in package `bank` with a `main` method that:
   - creates **two** different `Customer` objects
   - prints both with `System.out.println(...)`

### ▶ Check your work
```
Nimal Perera (C1)
Kasun Silva (C1)
```
(Both say `C1` for now. That's a problem we fix in the next stage.)

### 🧪 Break it on purpose
- Delete your `toString()` method and run again. What gets printed? Put it back.
- Remove the word `this.` from one line in your constructor, like `name = name;`. Print that field. What happens?

### ❓ Think questions
1. What's the difference between a class and an object?
2. What got printed without `toString()`, and why?
3. What does `this.name = name;` mean?

<details><summary>Answers (only after you've thought about it)</summary>

1. A class is the blueprint (written once, in a `.java` file). An object is one real instance built from it at runtime with `new`. One class, many objects, each with its own field values.
2. Something like `bank.model.Customer@1b6d3586`, which is the class name plus a hash code. Every class secretly extends `Object`, and that's `Object`'s default `toString()`. Writing your own **overrides** it.
3. `this.name` is the object's field. `name` alone is the constructor parameter. Without `this.`, the line `name = name` just assigns the parameter to itself, and the field stays `null`.
</details>

### 🆘 Hints
<details><summary>Hint 1: shape of a class</summary>

```
package ...;
public class Customer {
    // fields
    // constructor  -> same name as the class, no return type
    // methods
}
```
</details>
<details><summary>Hint 2: toString</summary>

It must be exactly `public String toString()` and return a `String`. Add `@Override` above it.
</details>
<details><summary>Hint 3: using a class from another package</summary>

In `Main.java` you need `import bank.model.Customer;`
</details>

### ✅ Done when
- [✅] It compiles and runs
- [✅] Two different customer objects print their own names
- [✅] I can explain class vs object without looking

---

## Stage 2: Encapsulation (protect your data)

### 💡 The idea
Right now anyone could create a customer with an empty name or the email `"banana"`.
**Encapsulation** means the object **hides its data** (`private` fields) and only allows changes through **methods it controls**. Those methods **enforce the rules**, so an object can never be in an invalid state.

**In real projects:** you never want an `Order` with a negative quantity or a `User` without an email. The class itself refuses.

### 🛠 Tasks
1. Make **all** fields `private`.
2. Make `id` `final`. An id must never change once it's set.
3. Auto-generate ids: add a **`static`** counter to the class so customers get `C1`, `C2`, `C3`... automatically.
4. Add a `public static int getCustomerCount()` method.
5. Add **setters with validation**:
   - `setName(String)`: throws `IllegalArgumentException` if the name is `null` or blank, and trims spaces
   - `setEmail(String)`: throws `IllegalArgumentException` if the email is `null` or has no `@`
   - `setPhone(String)`: allows `null` (phone is optional), otherwise it must be exactly 10 digits
6. **Use those setters inside the constructor** so the rules also apply when an object is created.
7. Do **not** create a `setId()`.
8. In `Main`:
   - create 2 customers and print `Customer.getCustomerCount()`
   - try to set an invalid email inside a `try/catch`, and print the error message

### ▶ Check your work
```
Nimal Perera (C1)
Kasun Silva (C2)
Total customers: 2
Rejected: Invalid email: banana
```

### 🧪 Break it on purpose
- In `Main`, write `nimal.name = "X";`. Read the compiler error, then delete the line.
- Try `new Customer("", "a@b.com", null)` with no try/catch. What happens to the program?
- Remove `static` from the counter. Do both customers still get different ids? Why not?

### ❓ Think questions
1. Why use setters with validation instead of public fields?
2. Why is there no `setId()`?
3. What does `static` mean? Why does the counter need it?
4. Why call the setters from the constructor instead of assigning fields directly?

<details><summary>Answers</summary>

1. Public fields can be set to anything, from anywhere, and you have no control. A setter is one gate that every change must pass through, so the rule lives in **one place**.
2. An id identifies the object (in a database it's the primary key). Changing it would break everything that refers to it. Not providing a setter, plus `final`, makes that impossible.
3. `static` means the variable belongs to the **class**, not to each object. All objects share one counter. Without `static`, each object gets its own counter starting at 0, so every customer would be `C1`.
4. So the validation rules aren't written twice (DRY: Don't Repeat Yourself), and an object can't be **born** invalid.
</details>

### 🆘 Hints
<details><summary>Hint 1: throwing an exception</summary>

`throw new IllegalArgumentException("Name cannot be empty");`
</details>
<details><summary>Hint 2: checking 10 digits</summary>

`phone.matches("\\d{10}")`
</details>
<details><summary>Hint 3: the counter</summary>

`private static int customerCount = 0;` In the constructor, increment it, then build the id: `this.id = "C" + customerCount;`
</details>

### ✅ Done when
- [✅] All fields are private and `id` is final
- [✅] Ids are automatic and unique
- [✅] Invalid name, email or phone is rejected **both** in the constructor and in the setters
- [✅] I saw the compile error for accessing a private field

---

## Stage 3: Composition and overloading (`Account`)

### 💡 The idea
**Composition (HAS-A):** an object can contain other objects. An `Account` **has a** `Customer` (its owner).
That's how big systems are built: small objects combined into bigger ones.

**Overloading:** the **same method name with different parameters**. Java picks the right one based on what you pass. (This is called *compile-time polymorphism*.)

**In real projects:** an `Order` has a `Customer` and a list of `OrderItem`s. `println()` is overloaded for `int`, `String`, `double`, and other types.

### 🛠 Tasks
Create `src/bank/model/Account.java`:
1. Private fields:
   - `accountNumber` (`String`, final), auto-generated as `ACC1000`, `ACC1001`... (use a static counter starting at 1000)
   - `owner` (`Customer`, final) ← **composition**
   - `balance` (`double`)
2. Constructor `Account(Customer owner, double openingBalance)`:
   - throws `IllegalArgumentException` if `owner` is `null`
   - if `openingBalance > 0`, deposits it
3. `deposit(double amount)`: throws `IllegalArgumentException` if `amount <= 0`, otherwise adds to the balance.
4. **Overload:** `deposit(double amount, String note)`. For now, print the note. The one-parameter version should **call** this one with the note `"Cash deposit"`. Don't duplicate the logic.
5. `boolean withdraw(double amount)`: rejects `amount <= 0`. If `amount > balance`, print a message and return `false`. Otherwise subtract and return `true`.
6. Getters for all three fields. **No `setBalance()`!**
7. `toString()` → `[ACC1000] Nimal Perera  balance: 5000.00` (use `String.format` with `%.2f`).
8. In `Main`: open an account for a customer, deposit with **both** versions, withdraw once successfully and once too much, then print the account.

### ▶ Check your work (roughly)
```
Deposit note: Opening balance
Deposit note: Cash deposit
Deposit note: Salary
Withdrawal refused: not enough money
[ACC1000] Nimal Perera  balance: 6500.00
```

### 🧪 Break it on purpose
- Try `account.balance = 1000000;` in Main.
- Try `account.deposit(-50);`

### ❓ Think questions
1. Why is there no `setBalance()`? How *does* the balance change, then?
2. Why does `deposit(amount)` call `deposit(amount, note)` instead of copying its code?
3. What's the difference between "an Account **is a** Customer" and "an Account **has a** Customer"? Which one is true?

<details><summary>Answers</summary>

1. A balance must only change through **meaningful business actions** (deposit, withdraw), each with rules. `setBalance(1000000)` would skip every rule. This is encapsulation at the business level.
2. So there's one source of truth. If the deposit rules change, you change one method.
3. An Account is clearly **not** a kind of Customer, so inheritance would be wrong. It *has* an owner, so that's composition. Rule: ask "is-a or has-a?" before you choose inheritance.
</details>

### 🆘 Hints
<details><summary>Hint 1: format</summary>

`String.format("[%s] %s  balance: %.2f", accountNumber, owner.getName(), balance)`
</details>
<details><summary>Hint 2: counter for account numbers</summary>

`private static int nextNumber = 1000;` then `this.accountNumber = "ACC" + (nextNumber++);`
</details>

### ✅ Done when
- [✅] The account holds a `Customer` object (not just a name string)
- [✅] Two `deposit` methods exist, and one reuses the other
- [✅] The balance cannot be changed from outside except via deposit or withdraw

---

## Stage 4: Inheritance (`SavingsAccount` and `CurrentAccount`)

### 💡 The idea
The bank has two kinds of account. **Most behaviour is the same** (deposit, balance, owner), but **some rules differ**.
**Inheritance (IS-A):** a child class `extends` a parent and gets all of its code for free. The child then writes **only what's different**.

**Overriding:** a child **replaces** a parent's method with its own version (same name, same parameters). Mark it with `@Override`.

| | Savings | Current |
|---|---|---|
| Withdrawal rule | must keep at least **500** in the account | may go negative down to **-overdraftLimit** |
| Extra | earns **6%** interest per year | has an overdraft limit (default **1000**) |

**In real projects:** `AdminUser extends User`, `PdfReport extends Report`. Also, every Spring entity often extends a `BaseEntity` that has `id` and `createdAt`.

### 🛠 Tasks
1. In `Account`, move the withdrawal rule into its own method:
   `protected boolean canWithdraw(double amount)`, which by default returns `balance >= amount`.
   `withdraw()` should now call `canWithdraw(amount)` instead of checking `amount > balance` itself.
2. Change the `Account` constructor to `protected`.
3. Create **`SavingsAccount extends Account`**:
   - constants: `private static final double MINIMUM_BALANCE = 500;` and `ANNUAL_INTEREST_RATE = 0.06`
   - constructor `(Customer owner, double openingBalance)` that calls `super(...)`
   - **override** `canWithdraw` with the savings rule
   - a method `addMonthlyInterest()` that deposits `balance * rate / 12` with the note `"Interest"`
4. Create **`CurrentAccount extends Account`**:
   - field `overdraftLimit` (final)
   - constructor `(Customer owner, double openingBalance, double overdraftLimit)`, which rejects a negative limit
   - a second constructor `(Customer owner, double openingBalance)` that calls the first one with `this(owner, openingBalance, 1000)` (**constructor chaining**)
   - **override** `canWithdraw` with the overdraft rule
5. Add `public String getAccountType()` to `Account` (returns `"ACCOUNT"`) and override it in both children (`"SAVINGS"`, `"CURRENT"`). Use it in `toString()`.
6. In `Main`: create one of each type, give both a balance of 2000, and **withdraw 2000 from both**. Savings should refuse and current should allow it.

### ▶ Check your work
```
[ACC1000] SAVINGS  Nimal Perera  balance: 2000.00   <- refused
[ACC1001] CURRENT  Kasun Silva   balance:    0.00   <- allowed
```
Then try withdrawing 900 more from the current account (allowed, balance −900) and 200 more after that (refused, because the limit is 1000).

### 🧪 Break it on purpose
- In `SavingsAccount`, rename your override to `canwithdraw` (lowercase w) but keep `@Override`. Read the error. That's why `@Override` exists.
- Remove the `super(...)` call from a child constructor. What does the compiler say?
- In a child, try to access `balance` directly. Why doesn't it work? (Hint: `private`.) How can the child read it instead?

### ❓ Think questions
1. What exactly does `SavingsAccount` get from `Account` without writing it?
2. What does `super(owner, openingBalance)` do, and why must it come first?
3. `withdraw()` is written in `Account`, yet it uses the **savings** rule for a savings object. How?
4. Overloading vs overriding: explain the difference in one line each.

<details><summary>Answers</summary>

1. All public and protected methods (deposit, withdraw, getters, toString) and all fields. Private fields **exist** in the child object but can only be reached through methods like `getBalance()`.
2. It runs the parent's constructor so the "Account part" of the object (number, owner, balance) is set up before the child adds its own parts. A parent must be built before its child.
3. **Dynamic dispatch**: at runtime Java looks at the **real object's class** and calls *that* class's `canWithdraw`. This is the core of polymorphism (Stage 6).
4. **Overloading** = same name, different parameters, decided at compile time. **Overriding** = a child redefines the parent's method with the same signature, decided at runtime.
</details>

### 🆘 Hints
<details><summary>Hint 1: savings rule</summary>

`return getBalance() - amount >= MINIMUM_BALANCE;`
</details>
<details><summary>Hint 2: current rule</summary>

`return getBalance() - amount >= -overdraftLimit;`
</details>
<details><summary>Hint 3: protected</summary>

`protected` means accessible to the class itself, its children, and classes in the same package. It's perfect for "internal hooks" that children can customise.
</details>

### ✅ Done when
- [✅] Both children use `extends` and `super(...)`
- [✅] Each child overrides `canWithdraw` and `getAccountType` with `@Override`
- [✅] The same `withdraw()` call behaves differently for each type
- [✅] `CurrentAccount` has two constructors and one calls the other

---

## Stage 5: Abstraction (abstract class)

### 💡 The idea
Look at your code: does `new Account(...)` make sense? In this bank, an "Account" is **always** a savings or current account. A plain Account is an incomplete idea.

**Abstraction** means showing **what** something does and hiding **how**.
An **`abstract` class**:
- **cannot** be instantiated with `new`
- can contain normal (finished) methods **and**
- **`abstract` methods**: no body, just a promise that every child **must** implement them

Also, the *steps* of a withdrawal should never change, even in a child. Only the *rule* should. We protect the steps with `final`. (This is called the **Template Method** pattern.)

**In real projects:** `AbstractPaymentProcessor` with a fixed flow (validate → charge → receipt) where each payment type implements `charge()`.

### 🛠 Tasks
1. Make `Account` **`abstract`**.
2. Make `getAccountType()` and `canWithdraw(double)` **abstract** (delete their bodies).
3. Add a new abstract method: `public abstract void processMonthEnd();`
   - **Savings:** adds monthly interest (rename or reuse your `addMonthlyInterest`)
   - **Current:** if the balance is negative, charges a fee of **25**
4. The current account needs to *remove* money without the withdraw rules. Add to `Account`:
   `protected void removeFunds(double amount, String note)` (and `addFunds` for symmetry). These are protected: children can use them, outsiders can't.
5. Make `deposit(...)` and `withdraw(...)` **`final`** so no child can change the steps.
6. In `Main`: run `processMonthEnd()` on both accounts and print them.

### ▶ Check your work
- The savings account with 12000 → `12060.00` (12000 × 0.06 / 12 = 60)
- The current account at −900 → `-925.00`
- The current account at a positive balance → unchanged

### 🧪 Break it on purpose
- Try `new Account(nimal, 100)` in Main.
- Comment out `processMonthEnd()` in `CurrentAccount`. Read the error, then put it back.
- Try to override `withdraw` in `SavingsAccount`.

### ❓ Think questions
1. Why make `Account` abstract instead of leaving it normal?
2. What does an abstract method force on child classes, and why is that useful?
3. Why is `withdraw()` `final` while `canWithdraw()` is abstract?
4. Why are `addFunds` and `removeFunds` `protected` and not `public`?

<details><summary>Answers</summary>

1. It doesn't represent anything real on its own. Making it abstract stops misuse, and it documents the design: "you must pick a real account type".
2. The compiler **guarantees** every account type implements it. You can't forget the month-end logic when you add a new account type.
3. The steps (validate → check rule → subtract → record) must be identical for every account, for safety and consistency. Only the **rule** varies. Fixed skeleton, variable step: that's the Template Method pattern.
4. They skip the rules. Children need that power (for interest and fees), but outside code must always go through `deposit` and `withdraw`.
</details>

### ✅ Done when
- [✅] `new Account(...)` no longer compiles
- [✅] Each child implements all abstract methods
- [✅] `deposit` and `withdraw` are final
- [✅] Interest and fees work at month end

---

## Stage 6: Polymorphism (the `Bank` service)

### 💡 The idea
**Polymorphism** means "many forms": **one piece of code works with many types**, and each object behaves in its own way.

```
List<Account> accounts   // holds SavingsAccount AND CurrentAccount objects together
for (Account a : accounts) a.processMonthEnd();   // each does ITS OWN thing
```
No `if (type == savings) ... else if (type == current) ...`. Add a new account type tomorrow and this loop **doesn't change**.

**In real projects:** this is the most-used OOP concept. Payment methods, notification channels, file exporters, discount rules: one loop, many behaviours.

### 🛠 Tasks
1. Create `src/bank/service/Bank.java` (package `bank.service`):
   - fields: `name` and `private final List<Account> accounts = new ArrayList<>();`
   - `SavingsAccount openSavingsAccount(Customer c, double initialDeposit)`: creates the account, adds it to the list, returns it
   - `CurrentAccount openCurrentAccount(Customer c, double initialDeposit, double overdraft)`
   - `void runMonthEnd()`: loops over all accounts and calls `processMonthEnd()`
   - `void printAllAccounts()`
   - `double getTotalDeposits()`: the sum of all balances
   - `Optional<Account> findAccount(String accountNumber)`
   - `List<Account> getAccountsOf(Customer customer)`
2. `getAccountsOf` compares customers. Override **`equals()` and `hashCode()`** in `Customer` so two customers are equal if they have the **same id**.
3. In `Main`: create a `Bank`, open 2–3 accounts of mixed types, print everything, run month end, and print again.
4. Also add this to `Main`:
   ```
   Account a = someSavingsAccount;      // parent-type variable, child object
   System.out.println(a.getAccountType());
   ```

### ▶ Check your work
- `printAllAccounts()` shows both types in one list
- after `runMonthEnd()`, savings balances went up and negative current balances went down by 25
- `findAccount("ACC9999")` returns an empty `Optional`, and your code handles that without crashing

### 🧪 Break it on purpose
- With `Account a = someSavingsAccount;`, try `a.addMonthlyInterest()` (or any method that only exists in Savings). Why does it fail even though the object *is* a savings account?
- Remove `hashCode()` but keep `equals()`. Try putting two equal customers in a `HashSet`. How many items end up in the set?

### ❓ Think questions
1. Why can a `List<Account>` hold both types?
2. In `Account a = new SavingsAccount(...)`, what decides **which methods you can call**, and what decides **which version runs**?
3. What would `runMonthEnd()` look like *without* polymorphism? Why is that worse?
4. Why must `equals` and `hashCode` always be overridden together?
5. Why return `Optional<Account>` instead of `null`?

<details><summary>Answers</summary>

1. A `SavingsAccount` **is an** `Account`, so a child object can always be used where the parent type is expected.
2. The **variable type** (`Account`) decides which methods you're *allowed to call* (checked at compile time). The **object type** (`SavingsAccount`) decides *which version runs* (at runtime).
3. A chain of `if (a instanceof SavingsAccount) ... else if ...`. Every new account type means editing that chain in every place it appears, which is error-prone. Polymorphism keeps the type-specific logic inside each class.
4. Hash-based collections (`HashSet`, `HashMap`) first use `hashCode` to find a bucket, then `equals`. If equal objects have different hash codes, the collection treats them as different, and you get duplicates or failed lookups.
5. `null` is easy to forget, and then you get a `NullPointerException`. `Optional` makes "might not exist" part of the method's type, so the caller is forced to handle it.
</details>

### 🆘 Hints
<details><summary>Hint 1: findAccount with streams</summary>

`return accounts.stream().filter(a -> a.getAccountNumber().equals(number)).findFirst();`
</details>
<details><summary>Hint 2: equals</summary>

```
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Customer other)) return false;
    return id.equals(other.id);
}
```
and `hashCode()` → `return Objects.hash(id);`
</details>

### ✅ Done when
- [✅] One `List<Account>` holds every account type
- [✅] `runMonthEnd()` contains **no** `if`/`instanceof` on the account type
- [✅] `equals` and `hashCode` are overridden in `Customer`
- [✅] I can explain "variable type vs object type"

---

## Stage 7: Custom exceptions

### 💡 The idea
`withdraw()` currently returns `false` when it fails. The problem is that callers can **ignore** a boolean, and it doesn't say **why** it failed.
A **custom exception** is a class that `extends Exception`. It carries details, and if it's a **checked** exception (extends `Exception`, not `RuntimeException`), the compiler **forces** callers to handle it.

**In real projects:** `UserNotFoundException`, `PaymentFailedException`. In Spring, a `@ControllerAdvice` turns them into proper HTTP error responses (404, 400...).

### 🛠 Tasks
1. Create `src/bank/exception/InsufficientFundsException.java` that `extends Exception`:
   - fields: `accountNumber`, `requested`, `available` (all final), with getters
   - constructor that builds a clear message and passes it to `super(message)`
     → `"Account ACC1000: cannot withdraw 5000.00 (balance 2000.00)"`
2. Change `withdraw` to return `void` and declare `throws InsufficientFundsException`. Throw it when `canWithdraw` is false.
3. Fix every place that now fails to compile (the compiler shows you each one).
4. In `Bank`, add `boolean transfer(String fromNumber, String toNumber, double amount)`:
   - find both accounts (if one is missing, print a message and return `false`)
   - withdraw from one, deposit into the other (note: `"Transfer from ACC1000"`)
   - catch `InsufficientFundsException`, print its message, and return `false`
5. In `Main`: one successful transfer, one with too little money, and one to an account that doesn't exist.

### ▶ Check your work
```
Transfer OK
Transfer failed: Account ACC1001: cannot withdraw 99999.00 (balance 300.00)
Transfer failed: account not found
```

### 🧪 Break it on purpose
- Call `account.withdraw(10)` in Main with no try/catch. Read the error.
- Change your exception to `extends RuntimeException`. Does that error disappear? Put it back.

### ❓ Think questions
1. Exception vs returning `false`: what are the two big advantages?
2. Checked (`Exception`) vs unchecked (`RuntimeException`): when would you use each?
3. Why is this exception an example of inheritance?

<details><summary>Answers</summary>

1. (a) It can't be silently ignored. (b) It carries details (what, why, which values) for logs and error messages.
2. **Checked** is for expected business failures the caller should deal with (not enough money). **Unchecked** is for programming errors and invalid input (null owner, negative amount), like `IllegalArgumentException`. Spring projects often prefer unchecked exceptions for less boilerplate. Both are valid as long as you're consistent.
3. It **is an** `Exception`, so it inherits the message, stack trace and the ability to be thrown and caught. You only add your own fields.
</details>

### ✅ Done when
- [✅] `withdraw` throws instead of returning `false`
- [✅] `transfer` handles all three cases
- [✅] The exception message contains the account number, the amount and the balance

---

## Stage 8: Interfaces as capabilities (`InterestBearing`)

### 💡 The idea
An **interface** is a **contract**: "anything that implements me can do X."

| abstract class | interface |
|---|---|
| **IS-A** (Savings *is an* Account) | **CAN-DO** (Savings *can earn* interest) |
| can have fields (state) | no instance fields |
| a class extends only **one** | a class implements **many** |

Tomorrow a fixed deposit, or even a loan (not an account at all!), could also earn interest. An interface lets **unrelated classes** share a capability.

### 🛠 Tasks
1. Create `src/bank/model/InterestBearing.java` (an interface):
   - `double getAnnualInterestRate();`
   - a **`default`** method `double calculateMonthlyInterest(double balance)` that returns `balance * getAnnualInterestRate() / 12`
2. Make `SavingsAccount extends Account implements InterestBearing`. Implement the method and use `calculateMonthlyInterest` in `processMonthEnd`.
3. In `Bank`, add `printInterestReport()`: loop over all accounts, and **only** for those that are `InterestBearing`, print the account number and rate.
   Use pattern matching: `if (account instanceof InterestBearing ib) { ... }`

### ▶ Check your work
```
ACC1000 earns 6.0% per year
```
(Current accounts aren't listed.)

### ❓ Think questions
1. Why not just put `getAnnualInterestRate()` in `Account`?
2. Earlier we said "avoid `instanceof`". Why is it OK here?
3. What is a `default` method for?

<details><summary>Answers</summary>

1. Current accounts don't earn interest. Forcing every account to have it would be a lie (returning 0 everywhere). Interfaces let you add a capability only where it's true. This is the **Interface Segregation Principle**.
2. We're not branching on the concrete type to choose different logic. We're asking "does this object have this *capability*?". That stays open to new types: any future class that implements `InterestBearing` appears automatically.
3. It gives a ready-made implementation that implementing classes get for free (and can still override). It's useful for adding behaviour to an interface without breaking existing implementations.
</details>

### ✅ Done when
- [✅] `SavingsAccount` both `extends` and `implements`
- [✅] The default method is used
- [✅] The report lists only interest-bearing accounts

---

## Stage 9: Interfaces and dependency injection (`Notifier`)

### 💡 The idea
The bank should notify customers (account opened, money sent or received). The channel might be email, SMS, WhatsApp or push notifications, and it might change.

**Program to an interface, not an implementation:** the `Bank` only knows *"something that can send a notification"*.

**Dependency injection (DI):** the `Bank` does **not** create its notifiers (`new EmailNotifier()`). It **receives** them through its constructor. Whoever creates the Bank decides which ones to use.

**In real projects:** this is **exactly what Spring does.** You write `private final PaymentGateway gateway;` in a constructor, and Spring injects the real implementation. It's also why you can test a service with a fake implementation.

### 🛠 Tasks
1. Create `src/bank/notification/Notifier.java` (an interface): `void send(Customer customer, String message);` and `String channelName();`
2. Create `EmailNotifier` → prints `[EMAIL to nimal@mail.com] message`
3. Create `SmsNotifier` → prints `[SMS to 0771234567] message`. It skips silently if the customer has no phone.
4. Change the `Bank` constructor to `Bank(String name, List<Notifier> notifiers)`. Store a copy (`List.copyOf(...)`).
5. Add a private `notify(Customer, String)` helper that sends through **all** notifiers.
6. Notify when: an account is opened, a transfer is sent, a transfer is received, and a transfer is declined.
7. In `Main`, create the notifiers and pass them to the Bank.

### ▶ Check your work
```
[EMAIL to nimal@mail.com] Welcome! Your savings account ACC1000 is open.
[SMS to 0771234567] Welcome! Your savings account ACC1000 is open.
[EMAIL to kasun@mail.com] Welcome! Your current account ACC1001 is open.
```
(Kasun has no phone, so there's no SMS.)

### 🧪 Try the power of DI
- Create the bank with **only** `new EmailNotifier()`. Now there are no SMS messages, and **zero lines changed in `Bank`**.
- Create the bank with an empty list `List.of()`. It still works.

### ❓ Think questions
1. What would go wrong if `Bank` did `new EmailNotifier()` itself?
2. How does this make testing easier?
3. Which principle lets you add `WhatsAppNotifier` without touching `Bank`?

<details><summary>Answers</summary>

1. The `Bank` would be **tightly coupled** to email. Adding or removing a channel would mean editing `Bank`, and tests would send real emails.
2. In a test you pass a `FakeNotifier` that just records messages in a list, and then you check the list. There's no real email or SMS, and it runs fast.
3. The **Open/Closed Principle**: open for extension (new classes), closed for modification (existing code stays as it is).
</details>

### ✅ Done when
- [✅] `Bank` never says `new EmailNotifier()` or `new SmsNotifier()`
- [✅] Notifications are sent through the interface type only
- [✅] Changing which channels are used only requires editing `Main`

---

## Stage 10: Immutability (`enum`, `record`, transaction history)

### 💡 The idea
A bank must keep a **history** of every transaction, and that history must **never** be edited.

- **`enum`**: a fixed set of named constants (`DEPOSIT`, `WITHDRAWAL`...). It's safer than strings, because a typo is a compile error.
- **`record`**: a one-line **immutable** data class. Java generates the constructor, getters, `equals`, `hashCode` and `toString`.
- **Defensive copy / read-only view**: never hand out your internal list, because someone could `.clear()` it.

### 🛠 Tasks
1. Create `enum TransactionType { DEPOSIT, WITHDRAWAL, INTEREST, FEE }`
2. Create `record Transaction(TransactionType type, double amount, double balanceAfter, String note, LocalDateTime time)`:
   - add a compact constructor that rejects a negative amount
   - override `toString()` to give a nicely aligned line
3. In `Account`:
   - keep a `private final List<Transaction> transactions`
   - record a transaction on **every** balance change (deposit, withdraw, addFunds, removeFunds). Write one private helper method for this.
   - `getTransactions()` returns `Collections.unmodifiableList(...)`
   - your `addFunds` and `removeFunds` now take a `TransactionType` too
4. **Savings rule:** a maximum of **3 withdrawals per month**.
   - In `Account`, add an empty **hook** method `protected void afterWithdraw() {}` and call it at the end of `withdraw()`
   - `SavingsAccount` overrides it to count withdrawals, `canWithdraw` checks the limit, and `processMonthEnd` resets the counter
5. In `Main`: print the full history of one account, then try `getTransactions().clear()` inside a try/catch.

### ▶ Check your work
```
DEPOSIT       10000.00 -> balance 10000.00  Opening balance
DEPOSIT        2000.00 -> balance 12000.00  Salary
WITHDRAWAL     1000.00 -> balance 11000.00  Withdrawal
INTEREST         55.00 -> balance 11055.00  Monthly interest
Cannot modify history (OK)
```
And a 4th savings withdrawal in the same month is refused.

### ❓ Think questions
1. Why should a transaction be immutable?
2. What would happen if `getTransactions()` returned the real list?
3. What's a "hook" method, and how is it different from an abstract method?

<details><summary>Answers</summary>

1. It's a record of something that **already happened**. Changing it would be like editing a receipt. Immutable objects are also safe to share between threads and parts of the code.
2. Any caller could add fake transactions or delete history, which completely breaks encapsulation even though the field is `private`.
3. A hook has an **empty default body**, so children *may* override it. An abstract method has no body, so children *must* implement it.
</details>

### ✅ Done when
- [✅] Every balance change creates a `Transaction`
- [✅] The history can't be modified from outside
- [✅] The savings withdrawal limit works and resets at month end

---

## Stage 11: Final challenges (prove you've mastered it)

Do these **without hints**. If you can, you really understand OOP.

1. ✅ ⭐ **`FixedDepositAccount`**: 9% interest and **no withdrawals at all**. Add `openFixedDeposit` to `Bank`.
   👉 Check: do `runMonthEnd()`, `transfer()` and `printInterestReport()` work with it **without changing them**? That's polymorphism and the Open/Closed Principle in action.
2. ✅ ⭐ **`WhatsAppNotifier`**: add it by editing **only** `Main` (and the new class).
3. ✅ ⭐ **`FakeNotifier`**: stores messages in a `List<String>` instead of printing them. Create a bank with it, open an account, and check (with `if` and a printed PASS or FAIL) that a "Welcome" message was recorded. This is how unit tests with DI work.
4. ✅ **Overdraft fee on every withdrawal**: make `CurrentAccount` charge 2.00 per withdrawal using the hook method.
5. ✅ **`Branch`**: a class that **has** a name and a list of accounts, and can report its total balance. Use composition, not inheritance.
6. ✅ **Money done right**: replace `double` with `BigDecimal` everywhere. First, print `0.1 + 0.2` in Java to see why real banks never use `double`.
7. ✅ **Bonus, interactive menu**: use `Scanner` to build a console menu (1. open account, 2. deposit, 3. withdraw, 4. transfer, 5. month end, 6. print, 0. exit).

---

## 🎓 Final self-test (answer without looking)

1. Name the 4 pillars of OOP and give a one-line example of each **from your own code**.
2. Class vs object?
3. Abstract class vs interface: when do you use which?
4. Overloading vs overriding?
5. Composition vs inheritance: how do you decide?
6. Why is `balance` private with no setter?
7. In `Account a = new SavingsAccount(...)`, what decides which methods you can call, and what decides which version runs?
8. What does `static` mean? What does `final` mean on a field, a method and a class?
9. Why override `equals` and `hashCode` together?
10. What is dependency injection and why does Spring use it?
11. Checked vs unchecked exceptions?
12. Why make some objects immutable?

**If you can answer all 12 and you finished the ⭐ challenges, you're ready to use OOP in real projects.** 🎉
Now open `.solution/` and compare it with your version. Note 3 things you'd do differently.

---

### 🧠 Cheat sheet: one sentence per concept

| Concept | Remember it as |
|---|---|
| Class / Object | Blueprint / the real thing built from it |
| Encapsulation | "My data is private; talk to me through methods; I enforce the rules." |
| Inheritance | "Write common code once in the parent; children only write the differences." (IS-A) |
| Polymorphism | "One call, many behaviours: the real object decides." |
| Abstraction | "Show WHAT, hide HOW." Abstract class = incomplete blueprint. |
| Interface | A contract or capability (CAN-DO). A class can have many. |
| Composition | HAS-A. Build big objects from small ones. Prefer it when unsure. |
| Overloading | Same name, different parameters (compile time) |
| Overriding | The child replaces the parent's method (runtime) |
| `static` | Belongs to the class, shared by all objects |
| `final` | Can't change / can't override / can't extend |
| `this` / `super` | The current object / the parent's version |
| Dependency injection | Don't `new` your dependencies. Receive them. |
| Immutability | Once created, it never changes (`record`, `final`, read-only lists) |
