package ma.glsid.ap6.display;

public final class HdmiMonitor implements HDMI {
    @Override
    public void display(String state) { System.out.println("Moniteur HDMI\n" + state); }
}
