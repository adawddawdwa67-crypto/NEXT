package nextech.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Settings panel modelled on the screenshot: dark rounded-look panel, accent border,
 * left tab column, a TriggerBot switch row. Pointer input is polled from GLFW inside render()
 * so no mouse-event signature of this Minecraft build is relied on.
 */
public final class TriggerScreen extends Screen {

    private static final int PANEL_W = 320;
    private static final int PANEL_H = 150;

    private static final int C_PANEL = 0xFF1E1F26;
    private static final int C_HEADER = 0xFF191A20;
    private static final int C_BORDER = 0xFF5B3FD9;
    private static final int C_ACCENT = 0xFF7C5CFF;
    private static final int C_ROW = 0xFF24252E;
    private static final int C_OFF = 0xFF3A3B46;
    private static final int C_TEXT = 0xFFFFFFFF;
    private static final int C_MUTED = 0xFF8A8AA0;
    private static final int C_ERROR = 0xFFFF5555;

    private record Rect(int x, int y, int w, int h) {
        boolean contains(int px, int py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private boolean leftWasDown;
    private boolean draggingSlider;

    public TriggerScreen() {
        super(Text.literal("NexTech"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        int px = (this.width - PANEL_W) / 2;
        int py = (this.height - PANEL_H) / 2;
        Rect tab = new Rect(px + 10, py + 34, 28, 28);
        Rect toggleRow = new Rect(px + 48, py + 34, PANEL_W - 58, 28);
        Rect sliderRow = new Rect(px + 48, py + 68, PANEL_W - 58, 44);
        Rect track = new Rect(px + 58, py + 98, PANEL_W - 78, 6);

        handlePointer(mouseX, mouseY, toggleRow, track);

        ctx.fill(px - 1, py - 1, px + PANEL_W + 1, py + PANEL_H + 1, C_BORDER);
        ctx.fill(px, py, px + PANEL_W, py + PANEL_H, C_PANEL);
        ctx.fill(px, py, px + PANEL_W, py + 24, C_HEADER);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("NexTech"), px + 10, py + 8, C_ACCENT);

        ctx.fill(tab.x(), tab.y(), tab.x() + tab.w(), tab.y() + tab.h(), C_ACCENT);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("S"), tab.x() + 11, tab.y() + 10, C_TEXT);
        ctx.fill(px + 42, py + 30, px + 43, py + PANEL_H - 10, C_OFF);

        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Settings"), px + 48, py + 28 - 10, C_ACCENT);

        drawToggleRow(ctx, toggleRow);
        drawSliderRow(ctx, sliderRow, track);

        if (!NextechBridge.available()) {
            ctx.drawTextWithShadow(this.textRenderer,
                    Text.literal("TriggerBot unavailable: " + trim(NextechBridge.error(), 44)),
                    px + 10, py + PANEL_H - 14, C_ERROR);
        }
    }

    private void handlePointer(int mouseX, int mouseY, Rect toggleRow, Rect track) {
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;

        if (down && !leftWasDown) {
            if (toggleRow.contains(mouseX, mouseY) && NextechBridge.available()) {
                NextechBridge.setEnabled(!NextechBridge.isEnabled());
            } else if (new Rect(track.x() - 4, track.y() - 8, track.w() + 8, track.h() + 16).contains(mouseX, mouseY)) {
                draggingSlider = true;
            }
        }
        if (draggingSlider && down) {
            int percent = SliderMath.percentFromMouse(mouseX, track.x(), track.w(), TriggerSettings.MISS_CHANCE_MAX_PERCENT);
            GuiState.set(GuiState.get().withMissChancePercent(percent));
        }
        if (!down && draggingSlider) {
            draggingSlider = false;
            SettingsStore.save(GuiState.get());
        }
        leftWasDown = down;
    }

    private void drawToggleRow(DrawContext ctx, Rect row) {
        ctx.fill(row.x(), row.y(), row.x() + row.w(), row.y() + row.h(), C_ROW);
        ctx.fill(row.x(), row.y(), row.x() + row.w(), row.y() + 1, C_BORDER);
        ctx.fill(row.x(), row.y() + row.h() - 1, row.x() + row.w(), row.y() + row.h(), C_BORDER);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("TriggerBot"), row.x() + 8, row.y() + 10, C_TEXT);

        boolean on = NextechBridge.isEnabled();
        int sx = row.x() + row.w() - 38;
        int sy = row.y() + 8;
        ctx.fill(sx, sy, sx + 28, sy + 12, on ? C_ACCENT : C_OFF);
        int kx = on ? sx + 16 : sx + 2;
        ctx.fill(kx, sy + 2, kx + 10, sy + 10, C_TEXT);
    }

    private void drawSliderRow(DrawContext ctx, Rect row, Rect track) {
        ctx.fill(row.x(), row.y(), row.x() + row.w(), row.y() + row.h(), C_ROW);
        int percent = GuiState.get().missChancePercent();
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("Miss chance"), row.x() + 8, row.y() + 8, C_TEXT);
        String value = percent + "%";
        int valueW = this.textRenderer.getWidth(value);
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(value), row.x() + row.w() - 8 - valueW, row.y() + 8, C_MUTED);

        ctx.fill(track.x(), track.y(), track.x() + track.w(), track.y() + track.h(), C_OFF);
        int fill = SliderMath.fillWidth(percent, track.w(), TriggerSettings.MISS_CHANCE_MAX_PERCENT);
        ctx.fill(track.x(), track.y(), track.x() + fill, track.y() + track.h(), C_ACCENT);
        ctx.fill(track.x() + fill - 3, track.y() - 4, track.x() + fill + 3, track.y() + track.h() + 4, C_TEXT);
    }

    private static String trim(String s, int max) {
        if (s == null) {
            return "unknown";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
