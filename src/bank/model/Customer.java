package bank.model;

import java.util.Optional;

public class Customer {
    private final String id;
    private String name;
    private String email;
    private String phone;
    private static int counter = 0;

    public Customer(String name, String email, String phone) {
        this.setName(name);
        this.setEmail(email);
        this.setPhone(phone);
        counter++;
        this.id = "C" + counter;
    }

    public static int getCustomerCount() {
        return counter;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Optional<String> getPhone() {
        return Optional.ofNullable(phone);
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be empty");
        }
        this.name = name.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        this.email = email.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            this.phone = null;
            return;
        }

        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone must be exactly 10 digits");
        }

        this.phone = phone;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Customer)) {
            return false;
        }
        Customer otherCustomer = (Customer) other; // casting
        return this.id.equals(otherCustomer.getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return (name + " " + "(" + id + ")");
    }

}
