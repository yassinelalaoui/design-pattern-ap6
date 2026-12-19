package ma.glsid.ap6.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import ma.glsid.ap6.aspect.Log;
import ma.glsid.ap6.aspect.SecuredBy;
import ma.glsid.ap6.display.HDMI;

public final class Container {
    private static final Container INSTANCE;

    static {
        INSTANCE = new Container();
    }

    private final HashMap<String, Agent> agents = new HashMap<>();
    private HDMI display;

    private Container() { }

    public static Container getInstance() { return INSTANCE; }

    @Log
    @SecuredBy(roles = {"ADMIN"})
    public synchronized void addAgent(Agent agent) {
        Objects.requireNonNull(agent, "L'agent est obligatoire");
        if (agents.containsKey(agent.getName())) {
            throw new IllegalArgumentException("Nom d'agent déjà présent : " + agent.getName());
        }
        agents.put(agent.getName(), agent);
    }

    @Log
    @SecuredBy(roles = {"ADMIN"})
    public synchronized Optional<Agent> removeAgent(String name) {
        return Optional.ofNullable(agents.remove(name));
    }

    @SecuredBy(roles = {"ADMIN", "USER"})
    public synchronized Optional<Agent> findAgent(String name) {
        return Optional.ofNullable(agents.get(name));
    }

    @SecuredBy(roles = {"ADMIN", "USER"})
    public synchronized Map<String, Agent> getAgents() {
        return Collections.unmodifiableMap(new HashMap<>(agents));
    }

    @SecuredBy(roles = {"ADMIN"})
    public synchronized void connectDisplay(HDMI display) {
        this.display = Objects.requireNonNull(display, "L'afficheur est obligatoire");
    }

    @SecuredBy(roles = {"ADMIN", "USER"})
    public void display() {
        HDMI connected;
        String state;
        synchronized (this) {
            connected = display;
            if (connected == null) throw new IllegalStateException("Aucun afficheur connecté");
            state = new TreeMap<>(agents).values().toString();
        }
        connected.display(state);
    }
}
