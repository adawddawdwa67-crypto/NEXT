package nextech.gui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GuiEntrypoint implements ClientModInitializer {

    private static final Logger LOG = LoggerFactory.getLogger("nextechgui");

    /** Chosen by me; the existing mod already uses R and Delete. */
    private static final int OPEN_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;

    private static volatile boolean openRequested;

    private boolean openKeyWasDown;

    @Override
    public void onInitializeClient() {
        GuiState.set(SettingsStore.load());
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("ngui").executes(context -> {
                    openRequested = true;
                    return 1;
                })));
        LOG.info("nextechgui initialised: open the menu with /ngui or Right Shift");
    }

    private void onEndTick(MinecraftClient client) {
        if (client.getWindow() == null) {
            return;
        }
        boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), OPEN_KEY) == GLFW.GLFW_PRESS;
        boolean keyPressed = down && !openKeyWasDown;
        openKeyWasDown = down;

        if (client.world == null) {
            openRequested = false;
            return;
        }
        if ((keyPressed || openRequested) && client.currentScreen == null) {
            openRequested = false;
            client.setScreen(new TriggerScreen());
        }
    }
}
