package ma.glsid.ap6.prototype;

import java.math.BigDecimal;
import java.time.LocalDate;
import ma.glsid.ap6.model.TransactionType;
import org.junit.Test;
import static org.junit.Assert.*;

public class TransactionTemplateTest {
    @Test
    public void clonesParametersAndBuildsTransactionsWithDistinctIds() {
        TransactionTemplate original = new TransactionTemplate(LocalDate.of(2026, 1, 1),
                new BigDecimal("20"), TransactionType.ACHAT);
        TransactionTemplate copy = original.clone();
        assertNotSame(original, copy);
        copy.setMontant(new BigDecimal("30"));
        assertEquals(new BigDecimal("20"), original.create("A").getMontant());
        assertEquals(new BigDecimal("30"), copy.create("B").getMontant());
        assertEquals("B", copy.create("B").getId());
    }
}
