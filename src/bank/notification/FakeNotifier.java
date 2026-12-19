package bank.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import bank.model.Customer;

public class FakeNotifier implements Notifier {

    private List<String> fakeMessagesList = new ArrayList<>();

    @Override
    public void send(Customer customer, String message) {
        fakeMessagesList.add(message);
    }

    @Override
    public String channelName() {
        return "FAKENOTIFIER";
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(fakeMessagesList);
    }

}
