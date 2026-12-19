package ma.glsid.ap6.observer;

import java.util.Objects;
import ma.glsid.ap6.model.Transaction;

public final class TransactionEvent {
    private final String agentName;
    private final Transaction transaction;

    public TransactionEvent(String agentName, Transaction transaction) {
        this.agentName = Objects.requireNonNull(agentName, "Le nom est obligatoire");
        this.transaction = Objects.requireNonNull(transaction, "La transaction est obligatoire");
    }

    public String getAgentName() { return agentName; }
    public Transaction getTransaction() { return transaction; }
}
