package ma.glsid.ap6.prototype;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import ma.glsid.ap6.model.Transaction;
import ma.glsid.ap6.model.TransactionType;

/** Prototype de paramètres réutilisables. Chaque transaction finale passe par le builder. */
public final class TransactionTemplate implements Cloneable {
    private LocalDate date;
    private BigDecimal montant;
    private TransactionType type;

    public TransactionTemplate(LocalDate date, BigDecimal montant, TransactionType type) {
        this.date = Objects.requireNonNull(date);
        setMontant(montant);
        this.type = Objects.requireNonNull(type);
    }

    public void setMontant(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) throw new IllegalArgumentException("Montant invalide");
        this.montant = montant;
    }

    public Transaction create(String id) {
        return Transaction.builder().id(id).date(date).montant(montant).type(type).build();
    }

    @Override
    public TransactionTemplate clone() {
        try {
            // Les trois valeurs partagées sont immuables.
            return (TransactionTemplate) super.clone();
        } catch (CloneNotSupportedException ex) {
            throw new AssertionError(ex);
        }
    }
}
