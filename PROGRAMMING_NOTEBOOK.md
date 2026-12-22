# 📓 Programming Technique Notebook

Concepts worth remembering and reusing in real programs.
Each entry: **the rule**, a tiny example, and (where it happened) **the mistake I made** so I don't repeat it.

_Last updated: Stage 11 (calling a method with no body, "every N times" counters, testing with a fake, `List.contains` vs `String.contains`, guarding inputs, `BigDecimal` for money). Stage 10 complete (records, hooks, read-only views, `Collections`, aligned `String.format` columns). Merged in the old technique notebook (`Optional`, generics, loops, scope, casting)._

---

## 1. Designing classes

### 1.1 Encapsulation: private fields, validated access
- Make every field `private`. Outside code goes through methods that **enforce the rules**.
- Validate in the setters, and have the constructor **call the setters**, so the rules exist once.
```java
public Customer(String name, ...) { setName(name); ... }
public void setName(String name) {
    if (name == null || name.isBlank()) throw new IllegalArgumentException("name cannot be empty");
    this.name = name.trim();
}
```

### 1.2 Change state through business actions, not setters
- No `setBalance()`. The balance changes only through `deposit()` / `withdraw()`, and each one has rules.
- **Ask:** "What real-world action changes this value?" Make *that* the method.

### 1.3 `final` fields: set once, per object
- `private final X field;` with **no value** at the declaration, then assign it in the constructor.
- If you give it a value at the declaration, it's stuck forever for **every** object.
- ❌ **Mistake I made (twice):** `private final double overdraftLimit = 1000;` and placeholder values in the exception class. The constructor parameter was silently ignored.
- `static final` = one shared constant (`MINIMUM_BALANCE`). `final` without `static` = each object has its own value (`overdraftLimit`).

### 1.4 Auto-generated IDs with a static counter
```java
private static int nextNumber = 1000;          // shared by all objects
this.accountNumber = "ACC" + (nextNumber++);   // each object gets the next one
```

### 1.5 Getters have no side effects
- A getter **returns** a value. It never prints or changes anything. The caller decides what to do with the value.
- ❌ **Mistake I made:** `getBalance()` printed the balance, so every caller produced noise.

### 1.6 Composition (HAS-A) vs inheritance (IS-A)
- An Account **has a** Customer → a field (composition).
- A SavingsAccount **is an** Account → `extends` (inheritance).
- **Ask "is-a or has-a?" before choosing inheritance.**
- **Follow the reference** instead of copying data. The account doesn't store the owner's ID; it asks its owner:
```java
Customer owner = account.getOwner();
String ownerId = owner.getId();
// or chained: account.getOwner().getId()
```

### 1.6b `enum` instead of String constants
```java
public enum TransactionType { DEPOSIT, WITHDRAWAL, INTEREST, FEE }
TransactionType t = TransactionType.DEPOSIT;
t == TransactionType.DEPOSIT;     // compare enums with ==
```
- A typo is a **compile error**: `TransactionType.DEPOSITT` → *cannot find symbol*. `"DEPOSITT"` as a String compiles silently.
- Each value should answer **one question** ("why did the balance change?") with **no overlap and nothing missing**.
- ❌ **Mistake I made:** I first chose `TRANSFER` and `DEBIT`. A transfer is already a withdrawal plus a deposit, and "debit" overlapped with withdrawal. Interest and fees had no type at all.

### 1.6c Never hand out your internal list
- `private` protects the **variable**, not the **object** you return. If a getter returns the real list, anyone can wipe it:
```java
account.getTransactions().clear();   // 💥 history erased, even though the field is private
```
- Return a **read-only view** instead:
```java
public List<Transaction> getTransactions() {
    return Collections.unmodifiableList(transactions);   // add/remove/clear → UnsupportedOperationException
}
```
| Tool | What you get | Use when |
|---|---|---|
| `Collections.unmodifiableList(list)` | a **live** read-only *window* onto the same list (new items show up) | a getter exposing an internal list |
| `List.copyOf(list)` | an independent, unmodifiable **copy** | storing a list someone *gave* you (Stage 9: `Bank(List<Notifier>)`) |
- Inside the class, keep using the real list, so `recordTransaction` can still add to it.
- **`Collection` vs `Collections`:** `Collection` (no s) is the *interface* for a group of things (`List`, `Set`…). `Collections` (with s) is a *toolbox class* of `static` helpers, like `Math`, so you never write `new Collections()`.

### 1.6d `record`: an immutable data class in one line
```java
public record Transaction(TransactionType type, double amount, double balanceAfter,
                          String note, LocalDateTime time) {
    public Transaction {                                   // compact constructor: no parameter list
        if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative");
    }                                                      // Java assigns the fields after it runs
}
```
- Java generates `private final` fields, the constructor, getters, `equals`, `hashCode` and `toString`.
- Getters are `amount()`, **not** `getAmount()`. **No setters**, so it can't change after creation.
- Use it for facts that already happened (a transaction, a receipt) or plain values.

### 1.6e Let the caller say *why*: don't hard-code what a method can't know
- ❌ **Mistake I made:** `addFunds` always recorded `DEPOSIT`, so interest showed up as a deposit and `INTEREST`/`FEE` never appeared. Only the **caller** knows why money moved, so it's a parameter: `addFunds(amount, TransactionType.INTEREST, note)`.
- ❌ **Mistake I made:** while adding that parameter, I typed `removeFunds(overdraftLimit, …)` and charged a 1000 fee instead of 25. Rerunning and comparing balances (−425 → −1400) caught it. Named constants (`OVERDRAFT_FEE`) prevent this kind of mix-up.

### 1.6f Guard the door, not the room you built yourself
```java
private final List<Account> accounts = new ArrayList<>();   // can never be null

public void addAccount(Account account) {
    if (account == null) throw new IllegalArgumentException("account is null");   // data from OUTSIDE: check it
    accounts.add(account);
}
public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }   // no null check needed
```
- Validate what **comes in** (parameters). Don't check a field you initialised yourself and never reassign: that check can never fail.
- An empty list is a normal state, not an error. Don't throw for it.
- Without the guard in `addAccount`, a `null` is accepted silently and crashes later in `getTotalBalance()`, far from the real cause.
- Setters and mutators return `void`. `return this.x = x;` compiles but misleads.
- ❌ **Mistake I made:** a null check inside `getAccounts()` that could never trigger, a setter that returned a `String`, and no check where it was needed.

### 1.7 Naming
- Plural for collections: `getTransactions()`, `getAccountsOf()`. A method returning a list shouldn't sound like it returns one item.
- Getters: `getX()`. Booleans: `canX()`, `isX()`, `hasX()`, so they read like a yes/no question.
- Constants: `UPPER_SNAKE_CASE`.
- Class order: fields → constructors → methods → `toString()` last.

---

## 2. Methods

### 2.1 Overloading: the simple version delegates to the detailed one
```java
public void deposit(double amount)              { deposit(amount, "Cash deposit"); }
public void deposit(double amount, String note) { /* the real logic, only here */ }
```
- One source of truth: if the rule changes, you edit one method.

### 2.2 Overloading vs overriding
| | Overloading | Overriding |
|---|---|---|
| Where | same class | parent and child |
| Signature | same name, **different** parameters | same name, **same** parameters |
| Java decides by | the arguments you pass | the real object's type |
| When | compile time | runtime |

### 2.3 Return a condition directly
```java
// instead of: if (x >= y) return true; else return false;
return getBalance() - amount >= MINIMUM_BALANCE;
```

### 2.4 Test the exact boundary
- "Keep **at least** 500" → leaving exactly 500 must be allowed. Choosing between `>` and `>=` matters.
- ❌ **Mistakes I made:** refusing a balance of exactly 500; charging a fee at balance 0 (`<= 0` instead of `< 0`).
- **Habit:** whenever you write a comparison, test it with the limit value itself.

### 2.5 A method that *returns* a value changes nothing until you use the result
```java
calculateMonthlyInterest(getBalance());                     // ❌ result thrown away
double interest = calculateMonthlyInterest(getBalance());   // ✅ keep it...
deposit(interest, "Interest");                              // ...and act on it
```
- "Calculate" methods only **answer a question**. A separate "action" method changes the state.
- ❌ **Mistake I made (twice):** I calculated the interest but never deposited it (Stage 5 and again in Stage 8).

### 2.6 Negative floors: store a positive limit, negate it in the rule
```java
private final double overdraftLimit;            // 1000 = "may owe up to 1000"
return getBalance() - amount >= -overdraftLimit; // floor is -1000
```

### 2.7 Local variables vs fields (scope)
- A **field** belongs to the object and keeps its value between method calls.
- A **local variable** lives inside a method and is created fresh on every call.
- Running totals, counters and other temporary results → **local variable**, so each call starts clean instead of reusing an old value.
```java
public double getTotalDeposits() {
    double total = 0;                       // fresh every call
    for (Account account : accounts) total += account.getBalance();
    return total;
}
```

### 2.8 "Every N times" counters: count first, then check
```java
monthsSinceLastPayout++;                         // 1. this month happened
if (monthsSinceLastPayout == MONTHS_PER_YEAR) {  // 2. was it the 12th?
    payYearlyInterest();
    monthsSinceLastPayout = 0;                   // 3. start a new year
}
```
- Put the counter in the **one class that needs it**, as a `private` instance field (not `static`, not in the parent).
- Test it with a loop that prints every step, and run it past **two** cycles: the second cycle catches reset bugs.
- To check the order, trace the counter in a small table (call → value checked → value after).
- ❌ **Mistake I made:** I checked *before* counting, so the FD paid after **13** months. I "fixed" it by starting the counter at 1. That works, but the name `monthSinceLastPayout` is now wrong (it's 1 right after a payout), and the `12` is a magic number.

---

## 3. Inheritance and abstraction

### 3.1 `super(...)` must be the first line of a child constructor
- The parent part of the object is built first. Don't repeat checks the parent already does.
- ❌ **Mistake I made:** a null check before `super(...)` gave a compile error, and the parent already checks for null anyway.

### 3.2 Constructor chaining with `this(...)` for defaults
```java
public CurrentAccount(Customer o, double bal)   { this(o, bal, 1000); }  // default limit
public CurrentAccount(Customer o, double bal, double limit) { ...real logic... }
```

### 3.3 Template Method pattern: fixed steps, replaceable rule
- The parent writes the **steps** once and marks them `final`. Children only supply the **rule**.
```java
public final void withdraw(double amount) {         // fixed skeleton
    if (amount <= 0) throw ...;                      // 1. validate
    if (!canWithdraw(amount)) throw ...;             // 2. rule (child decides)
    removeFunds(amount, "Withdrawal");               // 3. act
}
protected abstract boolean canWithdraw(double amount);   // the replaceable step
```
- To let children change behaviour, **pull the varying part out into its own method**.

### 3.4 Make a method `abstract` when no sensible default exists
- Ask: "Is there a correct answer that fits **every** child?" If not, make it abstract.
- Abstract = the compiler **forces** every child to implement it, so you can't forget it when adding a new type.
- Make a class abstract when it's an incomplete idea ("an Account" is always savings or current).
- Choosing which version runs works the same for abstract and normal overridden methods. Abstract only adds the *must override* guarantee.

### 3.4b Interface = CAN-DO capability (vs abstract class = IS-A)
| abstract class | interface |
|---|---|
| IS-A (Savings *is an* Account) | CAN-DO (Savings *can earn* interest) |
| can hold fields (state) | no instance fields |
| extend only **one** | implement **many** |
```java
public interface InterestBearing {
    double getAnnualInterestRate();                       // implicitly public abstract
    default double calculateMonthlyInterest(double bal) { // shared body, free for implementers
        return bal * getAnnualInterestRate() / 12;
    }
}
public class SavingsAccount extends Account implements InterestBearing { ... }
```
- Put a capability in an interface when only **some** classes have it. Don't force every class to fake it (`return 0;`).
- A `default` method keeps a formula in **one place**. Implementers don't re-write it.

### 3.4b2 Calling a method that has no body
- You **can** declare a method without a body: it's **abstract**, a *promise* that a body will exist. What can never happen is *running* a method with no body.
- Java guarantees that never happens:
  1. **Declaration = promise.** Interface methods are automatically `public abstract`.
  2. **The compiler enforces it.** A concrete class that `implements` the interface (or `extends` the abstract class) won't compile without a body for every abstract method, so no object can exist with one missing.
  3. **At runtime, the call goes to the real object.** A call like `getAnnualInterestRate()` really means `this.getAnnualInterestRate()`, and `this` is always a real object that has the body (dynamic dispatch, 5.1).
```java
// InterestBearing
double getAnnualInterestRate();                          // no body: a promise
default double calculateMonthlyInterest(double bal) {
    return bal * getAnnualInterestRate() / 12;           // called anyway
}
// SavingsAccount implements InterestBearing
public double getAnnualInterestRate() { return 0.06; }   // the body that actually runs
```
- Same pattern as `Account.withdraw()` calling the abstract `canWithdraw()`: the parent or interface writes the **steps or formula once**, and each class fills in **its own piece**.
- ❌ **Confusion I had:** I thought "you can't declare a method without a body, you can only call one." It's the reverse: you can **declare** it without a body, and the call always lands on a body supplied by the real object's class.

### 3.4c Dependency injection: receive collaborators, don't create them
```java
public Bank(List<Notifier> notifiers) { this.notifiers = List.copyOf(notifiers); }  // Bank
Bank bank = new Bank(List.of(new EmailNotifier(), new SmsNotifier()));            // Main decides
```
- The class depends on the **interface** only. It never says `new EmailNotifier()` and never imports it.
- Changing, adding or removing channels touches **only the caller** (`Main`). This is the Open/Closed Principle.
- `List.copyOf(...)` takes a private, unmodifiable copy, so the caller can't change the list afterwards.
- Testing becomes easy: pass a fake notifier that just records messages.
- This is exactly what Spring does with constructor injection.

### 3.4c2 Testing with a fake: DI's biggest payoff
```java
FakeNotifier fake = new FakeNotifier();          // keep your OWN reference
Bank bank = new Bank(List.of(fake));             // Bank only sees "a Notifier"
bank.openSavingsAccount(customer, 1000);
if (fake.getMessages().size() == 1 && fake.getMessages().get(0).contains("opened")) PASS else FAIL
```
- The fake records instead of acting (no printing, no real SMS), so the test is silent and repeatable.
- **Arrange → Act → Assert:** set up, do one thing, check the result. JUnit tests follow the same shape.
- **Break the test on purpose:** check for a wrong word and make sure it says FAIL. A test that can't fail proves nothing.
- `list.contains(x)` asks whether an **element equals** x. `string.contains(x)` asks whether the text **appears inside**. To search within a message, use `get(i)` first.
- ❌ **Confusion I had:** I wrote `getMessages().contains("")`. That's the wrong `contains`, and an empty `""` matches every string anyway.

### 3.4d Hook method: an empty body that children *may* override
```java
// Account
public final void withdraw(double amount) { ...; removeFunds(...); afterWithdraw(); }
protected void afterWithdraw() { }                       // does nothing by default

// SavingsAccount
private int withdrawalsThisMonth = 0;                    // no static → one counter per account
@Override protected void afterWithdraw() { withdrawalsThisMonth++; }
```
| | Hook | Abstract method |
|---|---|---|
| Body | empty `{ }` | none |
| Children | **may** override | **must** implement |
| Use when | only *some* children care (current accounts don't count withdrawals) | *every* child needs its own version |

### 3.5 Always write `@Override`
- A typo in the name (`canwithdraw`) becomes a compile error instead of a silent new method.

### 3.6 Calling `super.method()` inside an override keeps the parent's behaviour
- Use it only when you want to *extend* the parent, not *replace* it.
- ❌ **Mistake I made:** `return super.canWithdraw(amount);` made the "override" behave exactly like the parent.

---

## 4. Visibility

| Use | When |
|---|---|
| `private` | fields and internal helpers |
| `protected` | **internal hooks** for children (`canWithdraw`) and **power tools that skip rules** (`addFunds`, `removeFunds`) |
| `public` | **actions that outside code triggers** (`deposit`, `processMonthEnd`, `getAccountType`) |

- `protected` constructor on a base class = only children can create it.
- Remember: a `protected` method is invisible to classes in other packages (like `Main` or `Bank`), so anything they call must be `public`.

---

## 5. Polymorphism

### 5.1 Variable type vs object type
| | Decided by | When |
|---|---|---|
| **What you're allowed to call** | the **variable** type (`Account a`) | compile time |
| **Which version runs** | the **object** type (`new SavingsAccount`) | runtime |
- Java starts at the real object's class and uses its version, or goes up to the parent if the child has none.
- This is called **dynamic dispatch** (runtime polymorphism):
```java
Account account = new SavingsAccount(customer, 2000);  // variable: Account, object: SavingsAccount
account.processMonthEnd();                              // runs SavingsAccount's version
```

### 5.2 One loop, many behaviours: no `instanceof` chains
```java
for (Account a : accounts) a.processMonthEnd();   // each type does its own thing
```
- Adding a new type doesn't change this loop. Type-specific logic lives **inside each class**.

### 5.2b `instanceof` for a *capability* is fine
```java
if (account instanceof InterestBearing ib) {   // test + typed view in one step
    ib.getAnnualInterestRate();                // same object, interface "name tag"
}
```
- ✅ Ask "**can** this object do X?" (an interface). New types that implement it are included automatically.
- ❌ Avoid `if (a instanceof SavingsAccount) … else if (a instanceof CurrentAccount) …` chains that pick logic by concrete class. Move that logic into the classes instead.
- ❌ **Mistake I almost made:** thinking I had to "reach `SavingsAccount`" to get the rate. `ib` *is* that object. The variable type only decides which methods I can call.

### 5.2c Casting: same object, more specific "name tag"
```java
if (other instanceof Customer) {
    Customer otherCustomer = (Customer) other;   // the old two-step way
    System.out.println(otherCustomer.getId());
}
```
- A cast creates **no new object** and doesn't change its real type. It only tells the compiler "treat this reference as a `Customer`", so you can call `Customer` methods.
- Always check with `instanceof` first. Casting to the wrong type throws `ClassCastException`.
- `if (other instanceof Customer c)` (pattern matching, 5.2b) does the check and the cast in one step.

### 5.3 `equals()` and `hashCode()` always together, on the same fields
```java
@Override public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Customer other)) return false;
    return id.equals(other.id);
}
@Override public int hashCode() { return id.hashCode(); }
```
- Hash collections check `hashCode` first, then `equals`. If they disagree, you get duplicates or failed lookups.
- The default `Object.equals()` only asks "is this the **exact same object**?" Override it when two objects with the same identity (the same customer ID) should count as equal.
- Use `first.equals(second)` to compare. `hashCode()` returns an `int` for hash collections; it's not something you pass to `equals()`.

### 5.4 Return `Optional<T>` instead of `null` for "might not exist"
```java
bank.findAccount("ACC9999").ifPresentOrElse(
    a  -> System.out.println("Found: " + a),
    () -> System.out.println("No such account"));
```
- **Where `Optional` belongs:** a **getter's return type** ✅. Not fields, not parameters ❌. Store a plain `null` inside the class and wrap it on the way out:
```java
private String phone;                                   // null = no phone
public Optional<String> getPhone() { return Optional.ofNullable(phone); }
```
- **Why it exists:** a return type of `Optional<Account>` says out loud "this might be missing", so the caller can't forget to handle it the way they can forget a `null` check.
- `Optional.of(x)` **crashes** on null. `Optional.ofNullable(x)` gives `empty()`. `Optional.empty()` makes an empty one directly.
- Getting the value out:

| Method | If empty |
|---|---|
| `orElse(fallback)` | returns the fallback |
| `orElseThrow()` | throws an exception |
| `ifPresent(...)` / `ifPresentOrElse(...)` | runs nothing / runs the "else" code |
- Act only if present, otherwise do nothing: `customer.getPhone().ifPresent(p -> send(p));`

### 5.5 Lambdas: a small piece of code handed to a method
```java
phone -> System.out.println(phone)   // given phone, print it
()    -> System.out.println("none")  // no input
```
| Part | Meaning |
|---|---|
| left of `->` | the input(s); `()` means none |
| `->` | "do this with it" |
| right of `->` | the code to run |
- `opt.ifPresentOrElse(a, b)` is the same as `if (opt.isPresent()) {a} else {b}`, but `Optional` decides which branch runs.

---

## 6. Errors and exceptions

### 6.1 Bad input → throw. Business "no" → signal it clearly
- Bad input (negative amount, null owner) = a programming error → `IllegalArgumentException` (unchecked).
- Business failure (not enough money) = expected → a **custom checked exception** (Stage 7), or at least a clear return value.

### 6.2 `throw` is what actually throws
- `new IllegalArgumentException("...")` alone only **creates** the object and does nothing else.
- ❌ **Mistake I made:** I forgot `throw`, so a negative overdraft limit was silently accepted.
- Code after a `throw` is unreachable. Don't put a `return` after it.

### 6.3 Catch the specific exception, show `getMessage()`
```java
try { customer.setEmail(input); }
catch (IllegalArgumentException e) { System.out.println("Error: " + e.getMessage()); }
```
- `catch (Exception e)` hides bugs you'd want to see. Printing `e` shows the class name; `getMessage()` shows only your text.

### 6.4 Custom exception = a data carrier
```java
public class InsufficientFundsException extends Exception {
    private final String accountNumber; private final double requested, available;
    public InsufficientFundsException(String acc, double req, double avail) {
        super(String.format("Account %s: cannot withdraw %.2f (balance %.2f)", acc, req, avail));
        this.accountNumber = acc; this.requested = req; this.available = avail;
    }
    // public getters
}
```
- Pass the message to `super(...)` so `getMessage()` works. Add fields plus public getters for the details.
- **No validation inside it.** It reports a failure that was already detected.
- ❌ **Mistake I made:** validating `requested > available` inside the exception, which is exactly the case it exists for, so it could never be created.

### 6.5 Checked vs unchecked
- `extends Exception` (checked): the compiler **forces** callers to catch or declare it. Use it for expected business failures.
- `extends RuntimeException` (unchecked): use it for programming errors and invalid input.
- A `throws X` in a method signature is a warning label: "calling this may fail with X."

### 6.6 `throw` vs `throws`
| Keyword | Where | Meaning |
|---|---|---|
| `throw` (no s) | inside the body | "throw this exception **now**" |
| `throws` (with s) | in the method signature | "this method **might** throw this; callers must handle it" |
```java
public final void withdraw(double amount) throws InsufficientFundsException {
    if (!canWithdraw(amount)) throw new InsufficientFundsException(...);
    ...
}
```
- A checked exception must be either **caught** or **declared** with `throws`, so the compiler won't let a failure be ignored (unlike `return false`).

### 6.6b Read a stack trace bottom-up
```
IllegalArgumentException: Phone must be exactly 10 digits
    at bank.model.Customer.setPhone(Customer.java:59)   ← where it was thrown
    at bank.model.Customer.<init>(Customer.java:15)     ← constructor (<init>)
    at bank.Main.main(Main.java:19)                     ← MY call that started it
```
- The **top** line is where it broke. The **bottom** lines of your own code show *what you did* to cause it. Usually you fix the call, or the rule it hit.

### 6.6c Optional input: treat blank like null
```java
if (phone == null || phone.isBlank()) { this.phone = null; return; }   // "no phone"
if (!phone.matches("\\d{10}")) throw new IllegalArgumentException(...); // real but wrong
```
- `""` is **not** `null`. Empty form fields usually arrive as `""`.
- ❌ **Mistake I made:** I passed `""` for "no phone", and it crashed on the 10-digit check. I also made the setter return `Optional`. Setters return `void`, and `Optional` goes on the getter.

### 6.7 How big should a `try` block be?
- When an exception is thrown, Java **jumps straight to `catch`**, and the rest of the `try` is skipped.
- **Independent** operations → one `try/catch` each, so one failure doesn't silently skip the others.
- **Dependent** steps (withdraw *then* deposit, in a transfer) → one `try`, so a failed first step stops the second.

---

## 7. General habits

### 7.1 Prefer compile-time errors over runtime errors
- `private`, `final`, `abstract`, `@Override`, checked exceptions and (later) `enum` all turn mistakes into compile errors, which are found before the program runs and are cheap to fix.

### 7.2 Remove duplicated logic
- If two methods contain the same lines, have one call the other (`deposit` → `addFunds`).

### 7.3 Refactoring = change structure, keep behaviour
- After a refactor, run the program again: the output should be the same as before.

### 7.4 Test both sides of every rule
- Prove a rule **allows** what it should **and** refuses what it should (savings refuses 2000; current allows it, allows −900, refuses −1100).
- A test that never reaches the interesting case proves nothing. Check that your test data actually triggers it.

### 7.6 `String.format`: a template plus values, in order
```java
String.format("%s earns %.1f%% per year (≈ %.2f LKR)", accNo, rate * 100, amount);
// ACC1000 earns 6.0% per year (≈ 98.00 LKR)
```
| `%s` text | `%d` int | `%.2f` 2 decimals | `%%` a literal `%` |
|---|---|---|---|
- It **returns** a String and prints nothing. Wrap it in `println(...)`.
- Store fractions (`0.06`) for the maths, and multiply by 100 only for **display**.
- ❌ **Mistake I made:** I printed a monthly *amount* under the label "Interest Rate". Make sure the label matches the value and its unit.
- **Columns:** a number between `%` and the letter sets a width. A `-` means left-aligned.
```java
String.format("%-10s %10.2f", type, amount);
// DEPOSIT      20000.00
// WITHDRAWAL     500.00   ← everything lines up
```
  Make the text width at least as long as the longest value (`WITHDRAWAL` = 10).
- ❌ **Mistake I made:** my first `Transaction.toString()` printed the raw `LocalDateTime` instead of the note. Show the field a reader actually needs.

### 7.7 Money: `BigDecimal`, never `double`
```java
System.out.println(0.1 + 0.2);                                       // 0.30000000000000004
System.out.println(new BigDecimal("0.1").add(new BigDecimal("0.2"))); // 0.3
```
- `double` stores binary fractions, and 0.1 can't be written exactly in binary (like 1/3 in decimal), so tiny errors appear and add up.
- No operators on objects, so use methods:

| `double` | `BigDecimal` |
|---|---|
| `a + b` / `a - b` / `a * b` | `a.add(b)` / `a.subtract(b)` / `a.multiply(b)` |
| `a / b` | `a.divide(b, 2, RoundingMode.HALF_UP)` |
| `a < b`, `a >= b` | `a.compareTo(b) < 0`, `a.compareTo(b) >= 0` |
| `a == b` | `a.compareTo(b) == 0` (**not** `equals`: `2.0` and `2.00` differ) |
| `-a` | `a.negate()` |

- **Immutable:** `a.add(b)` returns a **new** number. Store it: `balance = balance.add(amount);`
- **Create from a String:** `new BigDecimal("0.06")`. `new BigDecimal(0.06)` copies the double's error.
- **Fields start as `null`**, not `0`: write `private BigDecimal balance = BigDecimal.ZERO;`
- **Divide with a scale and rounding rule.** Without a scale it keeps the dividend's scale (`100000` has scale 0, so 817.50 would round to 818), and a non-terminating result (1/3) throws.
- **Don't convert back to `double`** (`.doubleValue()`) in the middle of a calculation: the errors come back. Rates, limits, fees and totals are `BigDecimal` too.
- `String.format("%.2f", bigDecimal)` works, so display code barely changes.
- Convert **one class at a time**, starting with the class that owns the money, and let the compiler list what breaks.
- ❌ **Mistakes I made:** `balance.add(amount);` with the result thrown away, and a `BigDecimal balance;` field that was `null` and crashed the opening deposit.

### 7.5 Run with a clean compile when the IDE acts strangely
- "Unresolved compilation problem" can come from a stale IDE build. Save all files, or compile from the terminal with `javac`.
- **Debugging trick:** if the error mentions code **you never wrote** (a method signature or type that isn't in your files), the program is running a different copy of the code than the one you're editing. Search your source for it. If it isn't there, the problem is the build setup, not your code.
- Tell the IDE exactly where your source lives (`"java.project.sourcePaths": ["src"]` in `.vscode/settings.json`). Otherwise it may also compile other folders that contain classes with the same names.
- Keep `java.debug.settings.onBuildFailureProceed` set to `false`, so a failed build stops instead of running a broken program.

---

## 8. Collections and loops

### 8.1 Generics: say what the collection holds
```java
List<Account> accounts = new ArrayList<>();
```
- `<Account>` is the element type. Adding the wrong kind of object is a **compile error**.
- A `List<Account>` also holds `SavingsAccount` and `CurrentAccount` objects, because each one *is an* Account. That's what makes the polymorphic loop in 5.2 possible.

### 8.2 `List` vs array
| | Array | `List` (`ArrayList`) |
|---|---|---|
| Size | fixed when created | grows and shrinks |
| Add an item | `arr[i] = x;` | `list.add(x);` |
- Use a `List` when the number of items can change, like a bank gaining accounts.

### 8.3 Enhanced `for` loop
```java
for (Account account : accounts) {
    account.processMonthEnd();
}
```
- Read `:` as "in": *for each `Account` called `account` in `accounts`*.
- No index to manage. Use it whenever you just need to visit every item.

### 8.4 Filtering: build a new list of matches
```java
List<Account> customerAccounts = new ArrayList<>();
for (Account account : accounts) {
    if (account.getOwner().getId().equals(customer.getId())) {
        customerAccounts.add(account);
    }
}
return customerAccounts;
```
- The original list isn't changed. The method returns a new list containing only the matches.
- Compare Strings (and other objects) with `.equals()`, not `==`.

### 8.5 `List.contains` vs `String.contains`
```java
List<String> messages = List.of("Your savings account has been opened ...");
messages.contains("opened");          // false: no element is EXACTLY "opened"
messages.get(0).contains("opened");   // true: the word is INSIDE the first message
```
- `List.contains(x)` asks whether a **whole element** equals `x`. `String.contains(x)` asks whether `x` appears **inside** the text.
- To search inside the messages, take one out first (`get(0)`) or loop over them.
- `anything.contains("")` is always `true`. A test that checks for `""` can never fail.
- ❌ **Mistake I made:** my `FakeNotifier` test used `getMessages().contains(...)` and would never have matched the sentence.
