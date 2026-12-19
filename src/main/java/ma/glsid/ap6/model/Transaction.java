package ma.glsid.ap6.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Une transaction est créée entièrement par son constructeur privé et son builder. */
public final class Transaction {
    private final String id;
    private final LocalDate date;
    private final BigDecimal montant;
    private final TransactionType type;

    private Transaction(Builder builder) {
        if (builder.id == null || builder.id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant est obligatoire");
        }
        if (builder.montant == null || builder.montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        id = builder.id.trim();
        date = Objects.requireNonNull(builder.date, "La date est obligatoire");
        montant = builder.montant;
        type = Objects.requireNonNull(builder.type, "Le type est obligatoire");
    }

    public static Builder builder() { return new Builder(); }
    public String getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getMontant() { return montant; }
    public TransactionType getType() { return type; }

    @Override
    public String toString() {
        return "Transaction{id='" + id + "', date=" + date + ", montant=" + montant + ", type=" + type + "}";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Transaction)) return false;
        Transaction that = (Transaction) other;
        return id.equals(that.id) && date.equals(that.date) && montant.equals(that.montant) && type == that.type;
    }

    @Override
    public int hashCode() { return Objects.hash(id, date, montant, type); }

    public static final class Builder {
        private String id;
        private LocalDate date;
        private BigDecimal montant;
        private TransactionType type;

        private Builder() { }
        public Builder id(String id) { this.id = id; return this; }
        public Builder date(LocalDate date) { this.date = date; return this; }
        public Builder montant(BigDecimal montant) { this.montant = montant; return this; }
        public Builder type(TransactionType type) { this.type = type; return this; }
        public Transaction build() { return new Transaction(this); }
    }
}
