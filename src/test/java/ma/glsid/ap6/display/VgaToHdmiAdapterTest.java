package ma.glsid.ap6.display;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import static org.junit.Assert.*;

public class VgaToHdmiAdapterTest {
    @Test
    public void forwardsHdmiDisplayToVga() {
        AtomicReference<String> displayed = new AtomicReference<>();
        HDMI adapter = new VgaToHdmiAdapter(displayed::set);
        adapter.display("Alice");
        assertEquals("Alice", displayed.get());
    }

    @Test(expected = NullPointerException.class)
    public void requiresVgaMonitor() { new VgaToHdmiAdapter(null); }
}
