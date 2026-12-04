package nextech.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

/** Called from the mixin at the head of Nextech.performAttack. */
public final class AttackGate {

    private static final Logger LOG = LoggerFactory.getLogger("nextechgui");
    private static final MissPolicy POLICY = new MissPolicy(() -> ThreadLocalRandom.current().nextDouble());
    private static boolean failureLogged;

    private AttackGate() {
    }

    /** @return true when the original attack must be cancelled. Fails open: on error the attack proceeds. */
    public static boolean shouldCancel() {
        try {
            switch (POLICY.decide(GuiState.get(), System.currentTimeMillis())) {
                case ATTACK:
                    return false;
                case MISS_SWING:
                    ClientPlayerEntity player = MinecraftClient.getInstance().player;
                    if (player != null) {
                        player.swingHand(Hand.MAIN_HAND);
                    }
                    return true;
                case SUPPRESS:
                    return true;
                default:
                    return false;
            }
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                LOG.warn("AttackGate failed, letting attacks through", e);
            }
            return false;
        }
    }
}
