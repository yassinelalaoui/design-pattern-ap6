package ma.glsid.ap6.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import ma.glsid.ap6.strategy.HistoryStrategy;
import ma.glsid.ap6.strategy.ScoringStrategy;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import ma.glsid.ap6.security.SecurityContext;
import static org.junit.Assert.*;

public class AgentTest {
    @Before
    public void login() { SecurityContext.login("admin", "admin123"); }

    @After
    public void logout() { SecurityContext.logout(); }

    private Transaction transaction(String id, String amount, TransactionType type) {
        return Transaction.builder().id(id).date(LocalDate.of(2026, 1, 1))
                .montant(new BigDecimal(amount)).type(type).build();
    }

    @Test
    public void notifiesSubscribersAndChangesStrategyAtRuntime() {
        Agent publisher = new Agent("Alice");
        Agent observer = new Agent("Bob");
        ScoringStrategy scoring = new ScoringStrategy();
        observer.setStrategy(scoring);
        assertTrue(observer.subscribeTo(publisher));
        assertFalse(observer.subscribeTo(publisher));
        publisher.addTransaction(transaction("1", "100", TransactionType.VENTE));
        publisher.addTransaction(transaction("2", "25", TransactionType.ACHAT));
        assertEquals(new BigDecimal("75"), scoring.getBalance());
        HistoryStrategy history = new HistoryStrategy();
        observer.setStrategy(history);
        publisher.addTransaction(transaction("3", "40", TransactionType.VENTE));
        assertEquals(1, history.getHistory().size());
        assertEquals("Alice", history.getHistory().get(0).getAgentName());
        assertEquals("3", history.getHistory().get(0).getTransaction().getId());
        assertTrue(observer.unsubscribeFrom(publisher));
        publisher.addTransaction(transaction("4", "10", TransactionType.ACHAT));
        assertEquals(1, history.getHistory().size());
    }

    @Test
    public void findsLargestAndHandlesEmptyAgent() {
        Agent agent = new Agent("Alice");
        assertFalse(agent.getLargestTransaction().isPresent());
        Transaction large = transaction("2", "100", TransactionType.VENTE);
        agent.addTransaction(transaction("1", "20", TransactionType.ACHAT));
        agent.addTransaction(large);
        assertEquals(large, agent.getLargestTransaction().get());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateTransactionIds() {
        Agent agent = new Agent("Alice");
        Transaction t = transaction("1", "20", TransactionType.ACHAT);
        agent.addTransaction(t);
        agent.addTransaction(t);
    }
}
