package ma.glsid.ap6.display;

import java.util.Objects;

/** Adapte un afficheur VGA au contrat HDMI du conteneur. */
public final class VgaToHdmiAdapter implements HDMI {
    private final VGA monitor;

    public VgaToHdmiAdapter(VGA monitor) {
        this.monitor = Objects.requireNonNull(monitor, "Le moniteur VGA est obligatoire");
    }

    @Override
    public void display(String state) { monitor.displayVga(state); }
}
