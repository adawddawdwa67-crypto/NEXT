package nextech.gui;

public final class GuiState {

    private static volatile TriggerSettings current = TriggerSettings.defaults();

    private GuiState() {
    }

    public static TriggerSettings get() {
        return current;
    }

    public static void set(TriggerSettings settings) {
        current = settings;
    }
}
