package ma.glsid.ap6.aspect;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import ma.glsid.ap6.model.Agent;
import ma.glsid.ap6.model.Transaction;
import ma.glsid.ap6.model.TransactionType;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import ma.glsid.ap6.security.SecurityContext;
import static org.junit.Assert.assertTrue;

public class LoggingAspectTest {
    @Before
    public void login() { SecurityContext.login("admin", "admin123"); }

    @After
    public void logout() { SecurityContext.logout(); }

    @Test
    public void logsDurationForAnnotatedMethod() throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            Agent agent = new Agent("Log test");
            agent.addTransaction(Transaction.builder().id("L1").date(LocalDate.of(2026, 1, 1))
                    .montant(BigDecimal.ONE).type(TransactionType.VENTE).build());
        } finally {
            System.setOut(original);
        }
        String log = output.toString("UTF-8");
        assertTrue(log.contains("[Log]"));
        assertTrue(log.contains("addTransaction"));
        assertTrue(log.contains("duration="));
    }
}
