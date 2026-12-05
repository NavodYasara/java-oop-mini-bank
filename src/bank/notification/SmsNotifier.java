package bank.notification;

import bank.model.Customer;

public class SmsNotifier implements Notifier {

    @Override
    public void send(Customer customer, String message) {
        customer.getPhone().ifPresent(
                phone -> System.out.println(String.format("[SMS to %s: %s]", phone, message)));
    }

    @Override
    public String channelName() {
        return "SMS";
    }
}
