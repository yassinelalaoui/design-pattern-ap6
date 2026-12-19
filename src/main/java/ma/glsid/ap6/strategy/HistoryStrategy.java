package ma.glsid.ap6.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.glsid.ap6.observer.TransactionEvent;

public final class HistoryStrategy implements NotificationStrategy {
    private final List<TransactionEvent> history = new ArrayList<>();

    @Override
    public synchronized void handle(TransactionEvent event) { history.add(event); }

    public synchronized List<TransactionEvent> getHistory() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }
}
