package ma.glsid.ap6.model;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import ma.glsid.ap6.security.SecurityContext;
import static org.junit.Assert.*;

public class ContainerTest {
    @Before
    public void login() { SecurityContext.login("admin", "admin123"); }

    @After
    public void logout() { SecurityContext.logout(); }

    @Test
    public void singletonStoresFindsAndRemovesAgents() {
        Container container = Container.getInstance();
        assertSame(container, Container.getInstance());
        Agent agent = new Agent("ContainerTest");
        try {
            container.addAgent(agent);
            assertSame(agent, container.findAgent("ContainerTest").get());
            assertTrue(container.getAgents().containsKey("ContainerTest"));
        } finally {
            container.removeAgent("ContainerTest");
        }
        assertFalse(container.findAgent("ContainerTest").isPresent());
    }

    @Test
    public void delegatesDisplayThroughHdmiContract() {
        Container container = Container.getInstance();
        Agent agent = new Agent("DisplayTest");
        AtomicReference<String> displayed = new AtomicReference<>();
        try {
            container.addAgent(agent);
            container.connectDisplay(displayed::set);
            container.display();
            assertTrue(displayed.get().contains("DisplayTest"));
        } finally {
            container.removeAgent("DisplayTest");
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateAgentNames() {
        Container container = Container.getInstance();
        try {
            container.addAgent(new Agent("DuplicateTest"));
            container.addAgent(new Agent("DuplicateTest"));
        } finally {
            container.removeAgent("DuplicateTest");
        }
    }
}
