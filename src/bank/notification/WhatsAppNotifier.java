package bank.notification;

import bank.model.Customer;

public class WhatsAppNotifier implements Notifier {
    @Override
    public void send(Customer customer, String message) {
        customer.getPhone()
                .ifPresent(phone -> System.out.println(String.format("[WHATSAPP to %s] %s", phone, message)));
    }

    @Override
    public String channelName() {
        return "WHATSAPP";
    }

}
