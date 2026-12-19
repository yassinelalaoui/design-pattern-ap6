package ma.glsid.ap6.strategy;

import java.math.BigDecimal;
import ma.glsid.ap6.model.TransactionType;
import ma.glsid.ap6.observer.TransactionEvent;

public final class ScoringStrategy implements NotificationStrategy {
    private BigDecimal balance = BigDecimal.ZERO;

    @Override
    public synchronized void handle(TransactionEvent event) {
        BigDecimal amount = event.getTransaction().getMontant();
        balance = event.getTransaction().getType() == TransactionType.VENTE
                ? balance.add(amount) : balance.subtract(amount);
    }

    public synchronized BigDecimal getBalance() { return balance; }
}
