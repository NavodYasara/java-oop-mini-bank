# 🧭 Learning Journey

A stage-by-stage log of how this project grew: what I built, what went wrong, and what I took away. The mistakes are on purpose. They're the parts I learned the most from.

← Back to the [README](../README.md)

---

## How I worked

- **The plan:** an 11-stage workbook ([ASSIGNMENT.md](../ASSIGNMENT.md)). Each stage has *the idea*, *tasks*, *break it on purpose* experiments, *think questions*, and a *done when* checklist.
- **The rule:** I write all the code. An AI mentor gave me one small step at a time, then reviewed what I wrote and pointed out problems. It never handed me a solution.
- **The notebook:** every time a reusable technique came up, or I made a mistake worth remembering, it went into [PROGRAMMING_NOTEBOOK.md](../PROGRAMMING_NOTEBOOK.md) as *rule + tiny example + mistake I made*.

---

## Stage 1: Class and object ✅

**Built:** a `Customer` class with a name, email and phone, and two customer objects in `Main`.

**Key idea:** a class is a blueprint, an object is one thing built from it. Two `Customer` objects share the same code but hold their own data.

---

## Stage 2: Encapsulation ✅

**Built:** private fields, validating setters, a `final` auto-generated `id` from a `static` counter, and a static `getCustomerCount()`.

**Decisions:**
- The constructor **calls the setters**, so validation exists only once.
- The phone must be exactly 10 digits (`phone.matches("\\d{10}")`). Email must contain `@`.

**Break it on purpose:** I accessed a private field from `Main` and saw the compile error. That error *is* the protection.

**Takeaway:** encapsulation isn't "make fields private and add getters/setters for all of them". It means the object **refuses to enter an invalid state**.

---

## Stage 3: Composition and overloading ✅

**Built:** `Account` with an owner (`Customer`), an auto account number, and a balance. Two `deposit` methods, and `withdraw`.

**Decisions:**
- The owner is a `Customer` object, not a name string (HAS-A).
- `deposit(amount)` delegates to `deposit(amount, note)`.
- **No `setBalance()`.**

**Mistake I made:** `getBalance()` printed the balance. Getters should only return a value. The caller decides what to do with it.

---

## Stage 4: Inheritance ✅

**Built:** `SavingsAccount` (minimum balance 500) and `CurrentAccount` (overdraft limit).

**Decisions:**
- Each child overrides `canWithdraw` and `getAccountType` with `@Override`.
- `CurrentAccount` has two constructors, and the short one calls `this(owner, balance, 1000)`.

**Mistakes I made:**
- `private final double overdraftLimit = 1000;` A `final` field with a value at the declaration can never be reassigned, so the constructor parameter was **silently ignored**.
- I wrote `new IllegalArgumentException(...)` without `throw`. The exception was created and then thrown away, so negative limits got through.
- A null check *before* `super(...)` doesn't compile, because `super(...)` must be first. The parent already checked it anyway.
- `return super.canWithdraw(amount);` inside an override, which made it behave exactly like the parent.
- **Boundary bug:** I refused a withdrawal that left exactly 500 in savings ("at least 500" includes 500).

**Takeaway:** test every rule at the exact limit, and on both sides (savings refuses 2000, current allows it, allows −900, refuses −1100).

---

## Stage 5: Abstraction ✅

**Built:** `Account` became `abstract`, with abstract `canWithdraw`, `getAccountType` and `processMonthEnd`. `deposit`/`withdraw` became `final`. Monthly interest (6% / 12) for savings, and a 25 overdraft fee for current accounts.

**Key idea (Template Method):** the parent fixes the *steps* of `withdraw`, and the children only supply the *rule*. To let children vary behaviour safely, pull the varying part out into its own method.

**Mistake I made:** charged the overdraft fee at a balance of exactly 0 (`<= 0` instead of `< 0`). Another boundary bug.

**Takeaway:** make a method abstract when there's no correct default for *every* child. Then the compiler guarantees no future subclass forgets it.

---

## Stage 6: Polymorphism ✅

**Built:** the `Bank` service with one `List<Account>`, `openSavingsAccount` / `openCurrentAccount`, `runMonthEnd()`, `printAllAccounts()`, `getTotalDeposits()`, `findAccount()` returning `Optional`, and `getAccountsOf(customer)`. Also `equals`/`hashCode` on `Customer`.

**Key idea:**

| | Decided by | When |
|---|---|---|
| What I'm *allowed* to call | the **variable** type (`Account a`) | compile time |
| *Which version* runs | the **object** type (`new SavingsAccount`) | runtime |

**Things I looked up along the way** (in [PROGRAMMING_NOTEBOOK.md](../PROGRAMMING_NOTEBOOK.md)): `Optional`, generics, the enhanced `for` loop, local variables vs fields, casting after `instanceof`, `List` vs arrays.

**A debugging lesson:** I hit an "unresolved compilation problem" mentioning code I had never written. The IDE was compiling a *different* folder that had classes with the same names. Fix: tell VS Code exactly where the source lives (`"java.project.sourcePaths": ["src"]`), and stop the run when the build fails. **If an error mentions code that isn't in your files, the problem is the build setup, not your code.**

---

## Stage 7: Custom exceptions ✅

**Built:** `InsufficientFundsException` (checked), thrown by `withdraw` instead of returning `false`. `Bank.transfer()` handles success, account not found, and insufficient funds.

**Mistakes I made:**
- I first put placeholder values on the exception's `final` fields (the same `final` trap as Stage 4).
- I validated `requested > available` *inside* the exception. That's exactly the situation it exists to report, so it could never be created. An exception reports a failure that was already detected. It doesn't check anything itself.

**Takeaways:**
- `throw` (inside the body) means "fail now". `throws` (in the signature) means "callers must handle this".
- **Try-block size matters.** Independent operations get their own `try`. Dependent steps (withdraw *then* deposit) share one, so a failed first step stops the second.

---

## Stage 8: Interfaces as capabilities ✅

**Built:** an `InterestBearing` interface (`getAnnualInterestRate()` plus a `default` method `calculateMonthlyInterest(balance)`). `SavingsAccount` now `extends Account implements InterestBearing` and uses the default method at month end. `Bank.printInterestReport()` lists only accounts that can earn interest.

**Key idea:** an abstract class says what something **is** (IS-A). An interface says what it **can do** (CAN-DO). Current accounts don't earn interest, so putting the rate in `Account` would force them to fake it with `return 0;`.

**Things that confused me, and how I sorted them out:**
- *"To get the rate, I have to reach `SavingsAccount`."* No. In `if (account instanceof InterestBearing ib)`, `ib` is **the same object** as `account`, viewed through a different type. `ib.getAnnualInterestRate()` runs the savings account's version (polymorphism again).
- *"Only savings accounts use it, so check for `SavingsAccount`."* Check the **capability**, not the class. A future `FixedDepositAccount implements InterestBearing` then shows up in the report with no change to `Bank`.

**Mistakes I made:**
- `calculateMonthlyInterest(getBalance());` on its own line. The result was thrown away and nothing was deposited (the same bug I had in Stage 5).
- My first report printed the monthly interest *amount* (98.00 LKR) labelled "Interest Rate". A rate is 6% per year. An amount is LKR per month.

**Takeaway:** `instanceof` is fine when it asks "does this object have this capability?" It's a problem when it's a chain of concrete class checks that picks different logic.

---

## Stage 9: Dependency injection ✅

**Built:** a `Notifier` interface with `EmailNotifier` and `SmsNotifier`. `Bank(List<Notifier>)` stores `List.copyOf(...)`, and a private `notify()` sends through every channel when an account opens and when a transfer is sent, received or declined.

**Key idea:** `Bank` doesn't create its collaborators. It **receives** them. I ran the same code with email + SMS, email only, and no notifiers, and `Bank.java` didn't change once. Adding WhatsApp later means a new class plus one line in `Main` (Open/Closed Principle).

**New tools:** `Optional<String> getPhone()` with `Optional.ofNullable`, and **lambdas** (`phone -> ...`) with `ifPresent`, so "no phone → skip silently" needs no `if`.

**Mistakes I made:**
- I passed `""` for "no phone", and it crashed the 10-digit check. `""` isn't `null`, so blank input now means "no phone" too.
- I made `setPhone` return `Optional`. Setters return `void`. `Optional` belongs on the getter.
- I learned to read a stack trace from the bottom up, to find *my* line that triggered the error.

---

## Stage 10: Immutability ✅

**Built:** a `TransactionType` enum (`DEPOSIT`, `WITHDRAWAL`, `INTEREST`, `FEE`) and an immutable `Transaction` record that rejects negative amounts in its compact constructor and overrides `toString()` to print one aligned line. Every balance change in `Account` goes through `addFunds`/`removeFunds`, which record a transaction via a private helper. `getTransactions()` returns `Collections.unmodifiableList(...)`, so outside code can read the history but `.clear()` throws. Savings accounts now allow at most 3 withdrawals a month, and the counter resets at month end.

**Key ideas:**
- An `enum` turns "any string" into "one of these four values", so the compiler catches a typo like `DEPOSTI`.
- A `record` is a data class that can't change after it's created. Java writes the constructor, getters, `equals`, `hashCode` and `toString` for me.
- Never hand out your internal list. A read-only view lets callers look but not touch.
- A **hook** method (`afterWithdraw()`, empty in `Account`) lets a child add a step to the `final` `withdraw()` without breaking the Template Method.

**Mistakes I made:**
- `addFunds`/`removeFunds` hard-coded `DEPOSIT`/`WITHDRAWAL`, so interest and fees were recorded with the wrong type. The fix was to let the **caller** pass the type and the note, because the caller knows *why* the money moved.
- While refactoring, I accidentally charged the overdraft *limit* (1000) as the fee instead of 25.
- A stray field and a half-renamed getter (`getTransaction` vs `getTransactions`) broke the build. Methods that return a list get plural names.
- My first `toString()` printed the raw timestamp instead of the note. The note is what explains the row.

---

## Stage 11: Final challenges ✅

**Built:** seven challenges, done without hints.
1. `FixedDepositAccount`: no withdrawals, 9% interest paid every 12th month-end, opened through `Bank.openFixedDepositAccount`.
2. `WhatsAppNotifier`: added by editing only `Main` and the new class.
3. `FakeNotifier`: stores messages in a list so a self-check can assert on them.
4. A 2.00 fee on every current-account withdrawal, using the `afterWithdraw()` hook.
5. `Branch`: has a name and a list of accounts and reports its total balance (composition).
6. `BigDecimal` replaces `double` everywhere.
7. A `Scanner` console menu: open account, deposit, withdraw, transfer, month-end, print, interest report, history, branch total, self-check.

**Key ideas:**
- Open/Closed in practice: the new account type and the new channel needed **no edits** to the loops that use them.
- A fake object is how dependency injection makes code testable.
- `BigDecimal` is immutable: `balance.add(x)` returns a new value, so I must assign it.
- A menu is just a loop, a `switch` and a few small helpers. The rules stay in the model.

**Mistakes I made:**
- My first `FixedDepositAccount` started its month counter at 1, so the first payout came after 11 months instead of 12.
- I made a constant a non-`static` field (`MONTHS_PER_YEAR`), so every object carried its own copy.
- In `Main` I created accounts with `new` instead of `bank.open...`, so the bank didn't know about them and transfers said "account not found".
- I wrote `balance.add(amount);` and threw the result away, so nothing changed.
- `Branch` had a setter that returned a `String`, an impossible null check on a field that was never null, and no check for a `null` account.

---

## What's next

| Idea | Plan |
|---|---|
| JUnit tests | Replace the PASS/FAIL printout with real tests |
| Persistence | Save customers and accounts to a file or a database |
| Review | Answer the 12-question self-test in [ASSIGNMENT.md](../ASSIGNMENT.md) and compare my version with the reference solution |

---

## The habits I'm keeping

1. **Prefer compile-time errors over runtime errors.** `private`, `final`, `abstract`, `@Override` and checked exceptions all turn mistakes into errors the compiler catches.
2. **One source of truth.** If two methods have the same lines, one should call the other.
3. **Test the boundary and both sides of every rule.**
4. **Ask "is-a or has-a?"** before reaching for inheritance.
5. **Change state through business actions, not setters.**
