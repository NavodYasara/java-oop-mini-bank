# Programming technique notebook

Concepts worth remembering and reusing in real programs.

## Java `Optional`

**What is it?**

A container that may or may not contain a non-null value.

**Why does it exist?**

To represent potentially absent values explicitly and encourage safer handling than relying on `null`.

**Methods I discovered:**

- `Optional.of(value)` — creates an `Optional` containing a non-null value; passing `null` throws `NullPointerException`.
- `Optional.ofNullable(value)` — creates an `Optional` that is empty if the value is `null`.
- `Optional.empty()` — creates an empty `Optional`.
- `orElse(value)` — provides a fallback value if the `Optional` is empty.
- `orElseThrow()` — returns the value or throws if the `Optional` is empty.

**When would I use it?**

When a method needs to communicate that a result might not exist, such as searching for an account by account number.

**My own example:**

```java
Optional<String> username = Optional.of("Navod");
```

## Java generics and typed collections

**What is it?**

Generics let a collection declare what type of values it holds. In `List<Account>`, `Account` is the element type.

**Why does it exist?**

Java can catch adding the wrong kind of value at compile time. A `List<Account>` can hold `Account` objects and subclasses such as `SavingsAccount` and `CurrentAccount`.

**When would I use it?**

When storing multiple values of one type, especially when different subclasses should be handled through a shared parent type.

**My own example:**

```java
List<Account> accounts = new ArrayList<>();
```

## Enhanced `for` loop

**What is it?**

A loop that visits each item in a collection, one at a time.

**Why does it exist?**

It avoids manual index management when the task is simply to process every item.

**When would I use it?**

When iterating through a list to print, total, or invoke behavior on every item.

**My own example:**

```java
for (Account account : accounts) {
    account.processMonthEnd();
}
```

Read `:` as “in”: for each `Account` named `account` in `accounts`.

## Runtime polymorphism (dynamic dispatch)

**What is it?**

When an overridden method is selected at runtime based on the object's actual class, even if the variable is declared as a parent type.

**Why does it exist?**

It lets one piece of code work with many related types without checking each type using `if`/`else`.

The variable's declared type determines which methods are available to call at compile time. The object's actual class determines which overridden implementation runs at runtime.

**When would I use it?**

When different subclasses implement a shared behavior differently, such as month-end processing for savings and current accounts.

**My own example:**

```java
Account account = new SavingsAccount(customer, 2000);
account.processMonthEnd(); // Runs SavingsAccount's implementation.
```

Here, the variable type is `Account` and the object's actual type is `SavingsAccount`.

## Local variables, fields, and scope

**What is it?**

A field belongs to an object and can retain its value between method calls. A local variable is declared inside a method and exists only while that method runs.

**Why does it matter?**

Temporary calculations should usually use local variables so each method call starts with a fresh value instead of reusing stale state.

**When would I use it?**

For running totals, counters, and other intermediate values calculated during one method call.

**My own example:**

```java
public double getTotalDeposits() {
    double total = 0;
    for (Account account : accounts) {
        total += account.getBalance();
    }
    return total;
}
```

## Following object references (composition)

**What is it?**

One object can hold a reference to another object. In this bank, an `Account` has an owner of type `Customer`.

**Why does it matter?**

Objects can work together through their references and public methods. You don't need to copy a customer's details into the bank or account to access them.

**When would I use it?**

When one object needs information or behavior from another object it already refers to, such as getting an account's owner's ID.

**My own example:**

```java
Customer owner = account.getOwner();
String ownerId = owner.getId();
```

The calls can also be chained as `account.getOwner().getId()`.

## Filtering a collection with a condition

**What is it?**

Building a new collection containing only the items that match a condition.

**Why does it matter?**

It lets a method return only the relevant items without changing the original collection.

**When would I use it?**

When looking up accounts belonging to a particular customer, or whenever a list needs to be narrowed by a rule.

**My own example:**

```java
List<Account> customerAccounts = new ArrayList<>();
for (Account account : accounts) {
    if (account.getOwner().getId().equals(customer.getId())) {
        customerAccounts.add(account);
    }
}
return customerAccounts;
```

The comparison produces a `boolean`; the `if` uses that result to decide whether to add the item.

## Java `List` versus array

**What is it?**

An array has a fixed length and uses indexes. A `List` is a collection that can grow or shrink; `ArrayList` is a common implementation.

**Why does it matter?**

The operations differ: arrays use indexed assignment, while lists provide methods such as `add()` to append an item.

**When would I use it?**

Use a `List` when the number of items may change, such as a bank gaining accounts over time.

**My own example:**

```java
List<Account> matches = new ArrayList<>();
matches.add(account);
```

`matches` is a variable referring to a `List<Account>`, and `account` is an `Account` object. `add(account)` stores that object in the list.

## Overriding `equals()` and `hashCode()`

**What is it?**

`equals(Object)` and `hashCode()` are methods inherited from `Object`. A class can override them to define when two different objects should count as equal.

**Why does it matter?**

The default `Object.equals()` checks whether two references point to the exact same object. A value-based override can instead compare meaningful identity, such as a customer's ID. `hashCode()` must use the same equality fields so hash-based collections behave correctly.

**When would I use it?**

When objects should compare by their identity or value rather than by whether they are the same instance.

**My own example:**

For `Customer`, two different instances should be equal if their IDs are equal. `equals()` should compare IDs, and `hashCode()` should be based on the ID too.

Use `first.equals(second)` to ask whether two objects are logically equal. `first.hashCode()` instead returns an integer used by hash-based collections; it is not the object to pass to `equals()`.

## Casting an object reference

**What is it?**

A cast tells the compiler to treat a reference as a more specific type. It does not create a new object or change the object's actual type.

**Why does it matter?**

When a parameter is declared as a broad type such as `Object`, a cast is needed before using members that belong to a more specific type such as `Customer`.

**When would I use it?**

After checking a reference with `instanceof`, when code needs to access the specific type's methods or fields.

**My own example:**

```java
if (other instanceof Customer) {
    Customer otherCustomer = (Customer) other;
    System.out.println(otherCustomer.getId());
}
```

The `instanceof` check matters: casting a reference to an incompatible type can throw `ClassCastException`.
