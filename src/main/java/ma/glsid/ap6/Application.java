package ma.glsid.ap6;

import java.math.BigDecimal;
import java.time.LocalDate;
import ma.glsid.ap6.aspect.CacheAspect;
import ma.glsid.ap6.display.HdmiMonitor;
import ma.glsid.ap6.display.VgaMonitor;
import ma.glsid.ap6.display.VgaToHdmiAdapter;
import ma.glsid.ap6.model.Agent;
import ma.glsid.ap6.model.Container;
import ma.glsid.ap6.model.Transaction;
import ma.glsid.ap6.model.TransactionType;
import ma.glsid.ap6.prototype.TransactionTemplate;
import ma.glsid.ap6.security.SecurityContext;
import ma.glsid.ap6.strategy.HistoryStrategy;
import ma.glsid.ap6.strategy.ScoringStrategy;

public final class Application {
    private Application() { }

    public static void main(String[] args) {
        Container container = Container.getInstance();
        Agent alice = new Agent("Alice");
        Agent bob = new Agent("Bob");
        Agent clara = new Agent("Clara");
        ScoringStrategy scoring = new ScoringStrategy();
        HistoryStrategy history = new HistoryStrategy();

        SecurityContext.login("admin", "admin123");
        try {
            container.addAgent(alice);
            container.addAgent(bob);
            container.addAgent(clara);
            bob.setStrategy(scoring);
            clara.setStrategy(history);
            bob.subscribeTo(alice);
            clara.subscribeTo(alice);

            Transaction sale = transaction("V1", "120", TransactionType.VENTE);
            Transaction purchase = transaction("A1", "35", TransactionType.ACHAT);
            alice.addTransaction(sale);
            alice.addTransaction(purchase);
            System.out.println("Score de Bob : " + scoring.getBalance());
            System.out.println("Historique de Clara : " + history.getHistory().size() + " événements");

            bob.setStrategy(history);
            alice.addTransaction(transaction("V2", "180", TransactionType.VENTE));
            System.out.println("Nouvelle stratégie de Bob : " + history.getHistory().size() + " événements partagés");

            CacheAspect.clear();
            System.out.println("Maximum : " + alice.getLargestTransaction().get());
            alice.getLargestTransaction();
            System.out.println("Cache avant modification : " + CacheAspect.getHits() + " hit, "
                    + CacheAspect.getMisses() + " miss");
            alice.addTransaction(transaction("V3", "250", TransactionType.VENTE));
            System.out.println("Maximum après modification : " + alice.getLargestTransaction().get());
            System.out.println("Cache après modification : " + CacheAspect.getHits() + " hit, "
                    + CacheAspect.getMisses() + " misses");

            container.connectDisplay(new HdmiMonitor());
            container.display();
            container.connectDisplay(new VgaToHdmiAdapter(new VgaMonitor()));
            container.display();

            TransactionTemplate template = new TransactionTemplate(LocalDate.of(2026, 1, 15),
                    new BigDecimal("10"), TransactionType.ACHAT);
            TransactionTemplate copy = template.clone();
            copy.setMontant(new BigDecimal("15"));
            System.out.println("Prototype original : " + template.create("P1"));
            System.out.println("Prototype copié : " + copy.create("P2"));

            SecurityContext.login("analyst", "analyst123");
            System.out.println("Lecture analyste : " + alice.getLargestTransaction().get());
            try {
                alice.addTransaction(transaction("X", "1", TransactionType.ACHAT));
                throw new IllegalStateException("Écriture non autorisée acceptée");
            } catch (SecurityException expected) {
                System.out.println("Écriture analyste refusée : " + expected.getMessage());
            }
        } finally {
            SecurityContext.login("admin", "admin123");
            container.removeAgent("Alice");
            container.removeAgent("Bob");
            container.removeAgent("Clara");
            SecurityContext.logout();
        }
        try {
            alice.getLargestTransaction();
            throw new IllegalStateException("Lecture sans session acceptée");
        } catch (SecurityException expected) {
            System.out.println("Lecture sans session refusée : " + expected.getMessage());
        }
    }

    private static Transaction transaction(String id, String amount, TransactionType type) {
        return Transaction.builder().id(id).date(LocalDate.of(2026, 1, 15))
                .montant(new BigDecimal(amount)).type(type).build();
    }
}
