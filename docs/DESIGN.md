# 🧩 Design Decisions

This document explains **why** the Mini Bank code looks the way it does. For each decision: what I chose, what the alternative was, and why I picked this one.

← Back to the [README](../README.md)

---

## Contents

1. [Validation lives in the setters, and the constructor reuses them](#1-validation-lives-in-the-setters-and-the-constructor-reuses-them)
2. [Auto-generated IDs from a static counter](#2-auto-generated-ids-from-a-static-counter)
3. [No `setBalance()`: money moves only through business actions](#3-no-setbalance-money-moves-only-through-business-actions)
4. [An Account *has a* Customer (composition)](#4-an-account-has-a-customer-composition)
5. [Overloaded `deposit` delegates to one real implementation](#5-overloaded-deposit-delegates-to-one-real-implementation)
6. [`Account` is abstract](#6-account-is-abstract)
7. [Template Method: `final withdraw()` + abstract `canWithdraw()`](#7-template-method-final-withdraw--abstract-canwithdraw)
8. [Visibility: what is public, protected and private](#8-visibility-what-is-public-protected-and-private)
9. [Overdraft stored as a positive limit](#9-overdraft-stored-as-a-positive-limit)
10. [One list, no `instanceof`: polymorphic month-end](#10-one-list-no-instanceof-polymorphic-month-end)
11. [Customer equality is based on ID](#11-customer-equality-is-based-on-id)
12. [`Optional<Account>` instead of `null`](#12-optionalaccount-instead-of-null)
13. [Checked exception for insufficient funds](#13-checked-exception-for-insufficient-funds)
14. [Two kinds of failure, two kinds of exception](#14-two-kinds-of-failure-two-kinds-of-exception)
15. [Money is `BigDecimal`, not `double`](#15-money-is-bigdecimal-not-double)
16. [New behaviour by adding classes, not editing loops](#16-new-behaviour-by-adding-classes-not-editing-loops)
17. [`Main` is a thin console menu](#17-main-is-a-thin-console-menu)
18. [Known limitations](#18-known-limitations)

---

## 1. Validation lives in the setters, and the constructor reuses them

**File:** `Customer.java`

```java
public Customer(String name, String email, String phone) {
    this.setName(name);
    this.setEmail(email);
    this.setPhone(phone);
    ...
}
```

- **Alternative:** validate in the constructor *and* again in each setter.
- **Why this way:** each rule exists in **one** place. If the email rule changes, I edit one method, and both object creation and later updates follow it. An invalid `Customer` can never exist.

## 2. Auto-generated IDs from a static counter

**Files:** `Customer.java` (`C1`, `C2`…), `Account.java` (`ACC1000`, `ACC1001`…)

```java
private static int nextNumber = 1000;          // one copy, shared by all accounts
this.accountNumber = "ACC" + (nextNumber++);   // each new account takes the next number
```

- **Alternative:** let the caller pass an ID in.
- **Why this way:** callers can't create duplicates or typos. `static` means the counter belongs to the class, not to any one object. The ID field is `final`, so it can never change after creation.

## 3. No `setBalance()`: money moves only through business actions

**File:** `Account.java`

- **Alternative:** a public `setBalance(double)`.
- **Why this way:** in a real bank a balance never just "gets set". It changes because of a deposit, withdrawal, interest or a fee, and each of those has rules. Exposing a setter would let any code skip all the rules. The question I now ask is: *"What real-world action changes this value?"* That action becomes the method.

## 4. An Account *has a* Customer (composition)

```java
private final Customer owner;
```

- **Alternative:** store `String ownerName`, or make `Account extends Customer`.
- **Why this way:** an account is not a kind of customer (so not inheritance). Storing a reference instead of copied strings means a customer's updated email is seen by every account they own, and the bank can find all of a customer's accounts by comparing owners.

## 5. Overloaded `deposit` delegates to one real implementation

```java
public final void deposit(double amount)              { deposit(amount, "Cash deposit"); }
public final void deposit(double amount, String note) { addFunds(amount, note); }
```

- **Why:** callers get a convenient short form, but there's a single source of truth. The validation ("amount must be positive") lives in `addFunds` and runs no matter which path is taken.

## 6. `Account` is abstract

- **Alternative:** a concrete `Account` class.
- **Why:** "an account" on its own is an incomplete idea. In this bank it is always either savings or current. Making it `abstract` means `new Account(...)` **doesn't compile**, and every subclass is **forced** by the compiler to implement `canWithdraw`, `getAccountType` and `processMonthEnd`. If I add a third account type later, I can't forget one of them.
- The constructor is `protected`, so only subclasses can call it.

## 7. Template Method: `final withdraw()` + abstract `canWithdraw()`

```java
public final void withdraw(double amount) throws InsufficientFundsException {
    if (amount <= 0)          throw new IllegalArgumentException(...);              // 1. validate input
    if (!canWithdraw(amount)) throw new InsufficientFundsException(...);            // 2. ask the subclass
    removeFunds(amount, "Withdrawal");                                              // 3. move the money
}
protected abstract boolean canWithdraw(double amount);
```

- **Alternative:** let each subclass override `withdraw` entirely.
- **Why this way:** the *steps* of a withdrawal are the same for every account. Only the *rule* differs (minimum balance vs overdraft). If subclasses overrode the whole method, each one could forget the input check or the exception. Marking `withdraw` `final` locks the steps. Subclasses can only answer the one question that differs: *"may this amount be withdrawn?"*
- **The general lesson:** to let children change behaviour safely, pull the part that varies out into its own method.

## 8. Visibility: what is public, protected and private

| Visibility | Members | Reasoning |
|---|---|---|
| `private` | all fields | nobody outside the class touches state directly |
| `protected` | `canWithdraw`, `addFunds`, `removeFunds`, the constructor | internal hooks for subclasses. `addFunds`/`removeFunds` skip business rules, so outside code must never call them |
| `public` | `deposit`, `withdraw`, getters, `getAccountType`, `processMonthEnd` | actions that outside code (`Bank`, `Main`) is meant to trigger |

## 9. Overdraft stored as a positive limit

**File:** `CurrentAccount.java`

```java
private final double overdraftLimit;               // 1000 means "may owe up to 1000"
return getBalance() - amount >= -overdraftLimit;   // the floor is -1000
```

- **Why:** a limit is naturally talked about as a positive number. The constructor rejects negative limits, and the rule negates the limit in one place.
- `final` *without* `static`: each current account can have its own limit. Compare `SavingsAccount.MINIMUM_BALANCE`, which is `static final`: one constant shared by all.
- A second constructor uses `this(owner, balance, 1000)` to supply the default, so the real logic still lives in one constructor.

## 10. One list, no `instanceof`: polymorphic month-end

**File:** `Bank.java`

```java
private final List<Account> accounts = new ArrayList<>();

public void runMonthEnd() {
    for (Account account : accounts) {
        account.processMonthEnd();     // savings adds interest, current charges a fee
    }
}
```

- **Alternative:** separate lists per type, or `if (account instanceof SavingsAccount) ... else if ...`.
- **Why this way:** type-specific behaviour belongs **inside each class**. `Bank` doesn't need to know which types exist. Adding a new account type requires **zero changes** to this loop. The variable type (`Account`) decides what I'm *allowed* to call. The object's real type decides *which version runs*.

## 11. Customer equality is based on ID

```java
@Override public boolean equals(Object other) { ... return this.id.equals(otherCustomer.getId()); }
@Override public int hashCode()               { return id.hashCode(); }
```

- **Why:** the default `equals` only checks whether two references point to the same object. A customer's identity is their ID, so that's what equality compares. `hashCode` is based on the **same field**, so hash-based collections (`HashSet`, `HashMap`) behave correctly. `Bank.getAccountsOf(customer)` relies on this.

## 12. `Optional<Account>` instead of `null`

```java
public Optional<Account> findAccount(String accountNumber)
```

- **Alternative:** return `null` when nothing is found.
- **Why:** the return type itself says *"this might not exist"*, so the caller is pushed to handle the empty case. A forgotten `null` check only shows up as a `NullPointerException` at runtime.

## 13. Checked exception for insufficient funds

```java
public class InsufficientFundsException extends Exception { ... }
```

- **Before (Stage 6):** `withdraw` returned `false`. A caller could simply ignore the return value, and a failed withdrawal would go unnoticed.
- **Now:** it's a **checked** exception, so the compiler forces every caller to either `catch` it or declare `throws`. It's impossible to ignore by accident.
- The exception is a **data carrier**: it passes a readable message to `super(...)` and also keeps `accountNumber`, `requested` and `available` with getters, so a caller can react programmatically.
- In `Bank.transfer`, the withdraw and the deposit share **one** `try` block. If the withdraw fails, the deposit is skipped, so money is never created out of thin air.

## 14. Two kinds of failure, two kinds of exception

| Situation | Example | Type | Why |
|---|---|---|---|
| **Programming error / bad input** | negative amount, null owner, invalid email | `IllegalArgumentException` (unchecked) | it shouldn't happen if the calling code is correct. Fix the caller |
| **Expected business outcome** | not enough money | `InsufficientFundsException` (checked) | it *will* happen in normal use, and callers must plan for it |

## 15. Money is `BigDecimal`, not `double`

- **Before:** every amount was a `double`. `0.1 + 0.2` gives `0.30000000000000004`, and over many interest payments such errors add up.
- **Now:** amounts, balances, limits and rates are `BigDecimal`, created from a `String` (`new BigDecimal("0.06")`), because `new BigDecimal(0.06)` copies the double's error.
- `BigDecimal` is immutable, so every operation returns a new value that must be assigned. Values are compared with `compareTo`, not `equals` or `==`.
- Rounding is now my decision to make, not an accident of the hardware.

## 16. New behaviour by adding classes, not editing loops

`FixedDepositAccount` and `WhatsAppNotifier` were added **without editing** `runMonthEnd()`, `transfer()`, `printInterestReport()` or `Bank`'s notification loop.

- `runMonthEnd()` calls `processMonthEnd()` on every `Account`, so a new account type is picked up automatically.
- The interest report asks "can this earn interest?" (`InterestBearing`), so the new FD account appears in it for free.
- `Bank` only knows the `Notifier` interface, so a new channel only changes the list that `Main` passes in.
- `FakeNotifier` is the same idea used for testing: swap in a notifier that records messages, and check them.
- `CurrentAccount` charges its per-withdrawal fee by overriding the `afterWithdraw()` hook, so the `final withdraw()` is untouched.

## 17. `Main` is a thin console menu

- `Main` reads input and calls the model and `Bank`. It contains **no account rules**. Whether a withdrawal is allowed is still decided by the account itself.
- Input helpers (`readAmount`, `readPositiveAmount`, `readCustomer`) re-prompt until the value is valid. `Customer` validates its own name and email, and `Main` just catches the `IllegalArgumentException`.
- The account type is checked **before** any other question is asked, so the user isn't made to type details for nothing.
- Expected failures (`InsufficientFundsException`, bad input) are caught and printed as `[FAIL]`, so one bad entry never ends the program.
- `Branch` has the same shape as `Bank`: it *has* a list of accounts, hands out only an unmodifiable view, and rejects `null`.

## 18. Known limitations

These are deliberate simplifications for now, and I'm aware of them:

- **`Bank` and `Main` print to the console.** A bigger system would return results or events and let a separate layer print them.
- **Accounts live only in memory.** When the program ends, every customer and account is gone.
- **Static counters aren't thread-safe** and reset every time the program restarts. That's fine for a single-threaded demo with no database.
- **No automated tests yet.** Behaviour is checked by running the menu, plus one `FakeNotifier` self-check. Adding JUnit is on the roadmap.
