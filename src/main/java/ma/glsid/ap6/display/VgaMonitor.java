package ma.glsid.ap6.display;

public final class VgaMonitor implements VGA {
    @Override
    public void displayVga(String state) { System.out.println("Moniteur VGA\n" + state); }
}
