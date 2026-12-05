package bank.notification;

import bank.model.Customer;

public class EmailNotifier implements Notifier {
    @Override
    public void send(Customer customer, String message) {
        System.out.println(String.format("[Email to %s: %s]", customer.getEmail(), message));
    }

    @Override
    public String channelName() {
        return "Email";
    }
}
