package bank.notification;
import bank.model.Customer;

public interface Notifier {
    void send(Customer customer, String message);
    String channelName();
}

