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

**Things I looked up along the way** (in [PROGRAMMING_TECHNIQUE_NOTEBOOK.md](../PROGRAMMING_TECHNIQUE_NOTEBOOK.md)): `Optional`, generics, the enhanced `for` loop, local variables vs fields, casting after `instanceof`, `List` vs arrays.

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

## What's next

| Stage | Concept | Plan |
|---|---|---|
| 8 | Interfaces as capabilities | `InterestBearing` interface with a default method. `SavingsAccount` both `extends` and `implements`. A report listing only interest-bearing accounts |
| 9 | Dependency injection | `Notifier` interface with `EmailNotifier` and `SmsNotifier`. `Bank` receives notifiers instead of creating them, so changing channels only touches `Main` |
| 10 | Immutability | `TransactionType` enum, `Transaction` record, a read-only transaction history, and a monthly savings withdrawal limit |
| 11 | Final challenges | Extend the system without breaking the existing design |

---

## The habits I'm keeping

1. **Prefer compile-time errors over runtime errors.** `private`, `final`, `abstract`, `@Override` and checked exceptions all turn mistakes into errors the compiler catches.
2. **One source of truth.** If two methods have the same lines, one should call the other.
3. **Test the boundary and both sides of every rule.**
4. **Ask "is-a or has-a?"** before reaching for inheritance.
5. **Change state through business actions, not setters.**
