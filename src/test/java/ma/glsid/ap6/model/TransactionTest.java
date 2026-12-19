package ma.glsid.ap6.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

public class TransactionTest {
    @Test
    public void builderCreatesCompleteTransaction() {
        Transaction transaction = Transaction.builder().id("T1").date(LocalDate.of(2026, 1, 10))
                .montant(new BigDecimal("125.50")).type(TransactionType.VENTE).build();
        assertEquals("T1", transaction.getId());
        assertEquals(LocalDate.of(2026, 1, 10), transaction.getDate());
        assertEquals(new BigDecimal("125.50"), transaction.getMontant());
        assertEquals(TransactionType.VENTE, transaction.getType());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingId() {
        Transaction.builder().date(LocalDate.now()).montant(BigDecimal.ONE).type(TransactionType.ACHAT).build();
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNonPositiveAmount() {
        Transaction.builder().id("T2").date(LocalDate.now()).montant(BigDecimal.ZERO).type(TransactionType.ACHAT).build();
    }

    @Test(expected = NullPointerException.class)
    public void rejectsMissingType() {
        Transaction.builder().id("T3").date(LocalDate.now()).montant(BigDecimal.ONE).build();
    }
}
