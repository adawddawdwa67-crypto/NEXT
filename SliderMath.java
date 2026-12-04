package nextech.gui;

/** Pure slider mapping, checkable without the game. */
public final class SliderMath {

    private SliderMath() {
    }

    public static int percentFromMouse(int mouseX, int trackX, int trackWidth, int maxPercent) {
        if (trackWidth <= 0 || maxPercent <= 0) {
            return 0;
        }
        double f = (mouseX - trackX) / (double) trackWidth;
        f = Math.max(0.0, Math.min(1.0, f));
        return (int) Math.round(f * maxPercent);
    }

    public static int fillWidth(int percent, int trackWidth, int maxPercent) {
        if (maxPercent <= 0 || trackWidth <= 0) {
            return 0;
        }
        int p = Math.max(0, Math.min(maxPercent, percent));
        return (int) Math.round(trackWidth * (p / (double) maxPercent));
    }
}
