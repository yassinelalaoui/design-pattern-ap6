package ma.glsid.ap6.aspect;

import java.math.BigDecimal;
import java.time.LocalDate;
import ma.glsid.ap6.model.Agent;
import ma.glsid.ap6.model.Transaction;
import ma.glsid.ap6.model.TransactionType;
import ma.glsid.ap6.security.SecurityContext;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecurityAspectTest {
    @After
    public void logout() { SecurityContext.logout(); }

    @Test(expected = SecurityException.class)
    public void rejectsInvalidCredentials() { SecurityContext.login("admin", "incorrect"); }

    @Test(expected = SecurityException.class)
    public void rejectsWriteForUser() {
        SecurityContext.login("analyst", "analyst123");
        new Agent("A").addTransaction(Transaction.builder().id("1").date(LocalDate.of(2026, 1, 1))
                .montant(BigDecimal.ONE).type(TransactionType.VENTE).build());
    }

    @Test
    public void checksAuthorizationBeforeReturningCachedValue() {
        CacheAspect.clear();
        SecurityContext.login("admin", "admin123");
        Agent agent = new Agent("A");
        agent.addTransaction(Transaction.builder().id("1").date(LocalDate.of(2026, 1, 1))
                .montant(BigDecimal.ONE).type(TransactionType.VENTE).build());
        assertTrue(agent.getLargestTransaction().isPresent());
        assertTrue(agent.getLargestTransaction().isPresent());
        assertEquals(1, CacheAspect.getHits());
        SecurityContext.logout();
        try {
            agent.getLargestTransaction();
            fail("Une valeur en cache ne doit pas contourner la sécurité");
        } catch (SecurityException expected) {
            assertEquals(1, CacheAspect.getHits());
        }
        SecurityContext.login("analyst", "analyst123");
        assertTrue(agent.getLargestTransaction().isPresent());
    }
}
