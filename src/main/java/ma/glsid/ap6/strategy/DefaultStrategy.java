package ma.glsid.ap6.strategy;

import ma.glsid.ap6.observer.TransactionEvent;

public final class DefaultStrategy implements NotificationStrategy {
    @Override
    public void handle(TransactionEvent event) {
        System.out.println("Notification de " + event.getAgentName() + " : " + event.getTransaction());
    }
}
