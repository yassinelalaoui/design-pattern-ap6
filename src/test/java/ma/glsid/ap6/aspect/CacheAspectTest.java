package ma.glsid.ap6.aspect;

import java.math.BigDecimal;
import java.time.LocalDate;
import ma.glsid.ap6.model.Agent;
import ma.glsid.ap6.model.Transaction;
import ma.glsid.ap6.model.TransactionType;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import ma.glsid.ap6.security.SecurityContext;
import static org.junit.Assert.*;

public class CacheAspectTest {
    @Before
    public void login() { SecurityContext.login("admin", "admin123"); }

    @After
    public void logout() { SecurityContext.logout(); }

    private Transaction transaction(String id, String amount) {
        return Transaction.builder().id(id).date(LocalDate.of(2026, 1, 1))
                .montant(new BigDecimal(amount)).type(TransactionType.VENTE).build();
    }

    @Test
    public void reusesResultUntilAgentChanges() {
        CacheAspect.clear();
        Agent agent = new Agent("Cache test");
        agent.addTransaction(transaction("1", "10"));
        assertEquals("1", agent.getLargestTransaction().get().getId());
        assertEquals("1", agent.getLargestTransaction().get().getId());
        assertEquals(1, CacheAspect.getHits());
        assertEquals(1, CacheAspect.getMisses());
        agent.addTransaction(transaction("2", "50"));
        assertEquals("2", agent.getLargestTransaction().get().getId());
        assertEquals(2, CacheAspect.getMisses());
    }
}
