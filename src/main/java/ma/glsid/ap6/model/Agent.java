package ma.glsid.ap6.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import ma.glsid.ap6.aspect.Log;
import ma.glsid.ap6.aspect.Cachable;
import ma.glsid.ap6.aspect.Versioned;
import ma.glsid.ap6.aspect.SecuredBy;
import ma.glsid.ap6.observer.TransactionEvent;
import ma.glsid.ap6.observer.TransactionObserver;
import ma.glsid.ap6.strategy.DefaultStrategy;
import ma.glsid.ap6.strategy.NotificationStrategy;

public final class Agent implements TransactionObserver, Versioned {
    private final String name;
    private final LinkedHashMap<String, Transaction> transactions = new LinkedHashMap<>();
    private final Set<TransactionObserver> subscribers = new LinkedHashSet<>();
    private volatile NotificationStrategy strategy = new DefaultStrategy();
    private long revision;

    public Agent(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        this.name = name.trim();
    }

    public String getName() { return name; }

    @SecuredBy(roles = {"ADMIN", "USER"})
    public synchronized List<Transaction> getTransactions() {
        return Collections.unmodifiableList(new ArrayList<>(transactions.values()));
    }

    @Log
    @SecuredBy(roles = {"ADMIN"})
    public void addTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "La transaction est obligatoire");
        List<TransactionObserver> observers;
        synchronized (this) {
            if (transactions.containsKey(transaction.getId())) {
                throw new IllegalArgumentException("Identifiant déjà présent : " + transaction.getId());
            }
            transactions.put(transaction.getId(), transaction);
            revision++;
            observers = new ArrayList<>(subscribers);
        }
        TransactionEvent event = new TransactionEvent(name, transaction);
        RuntimeException failure = null;
        for (TransactionObserver observer : observers) {
            try {
                observer.onTransaction(event);
            } catch (RuntimeException ex) {
                if (failure == null) failure = new IllegalStateException("Échec de notification", ex);
                else failure.addSuppressed(ex);
            }
        }
        if (failure != null) throw failure;
    }

    @Log
    @Cachable
    @SecuredBy(roles = {"ADMIN", "USER"})
    public synchronized Optional<Transaction> getLargestTransaction() {
        Transaction largest = null;
        for (Transaction transaction : transactions.values()) {
            if (largest == null || transaction.getMontant().compareTo(largest.getMontant()) > 0) {
                largest = transaction;
            }
        }
        return Optional.ofNullable(largest);
    }

    @Override
    public synchronized long getRevision() { return revision; }

    @SecuredBy(roles = {"ADMIN"})
    public synchronized boolean subscribe(Agent observer) {
        Objects.requireNonNull(observer, "L'observateur est obligatoire");
        if (observer == this) throw new IllegalArgumentException("Un agent ne peut pas s'abonner à lui-même");
        return subscribers.add(observer);
    }

    @SecuredBy(roles = {"ADMIN"})
    public synchronized boolean unsubscribe(Agent observer) { return subscribers.remove(observer); }
    public boolean subscribeTo(Agent publisher) { return Objects.requireNonNull(publisher).subscribe(this); }
    public boolean unsubscribeFrom(Agent publisher) { return Objects.requireNonNull(publisher).unsubscribe(this); }

    @SecuredBy(roles = {"ADMIN"})
    public void setStrategy(NotificationStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "La stratégie est obligatoire");
    }

    @SecuredBy(roles = {"ADMIN", "USER"})
    public NotificationStrategy getStrategy() { return strategy; }

    @Override
    @SecuredBy(roles = {"ADMIN"})
    public void onTransaction(TransactionEvent event) { strategy.handle(event); }

    @Override
    public String toString() { return "Agent{name='" + name + "', transactions=" + getTransactions() + "}"; }
}
