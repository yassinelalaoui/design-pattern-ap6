package ma.glsid.ap6.strategy;

import ma.glsid.ap6.observer.TransactionEvent;

public interface NotificationStrategy {
    void handle(TransactionEvent event);
}
