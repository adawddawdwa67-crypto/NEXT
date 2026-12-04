package nextech.gui.mixin;

import nextech.gui.AttackGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Target: private static void performAttack(Entity, long) in nextechdlc-1_0.jar. remap=false: not a Minecraft method. */
@Mixin(targets = "nextech.dlc.Nextech")
public abstract class NextechAttackMixin {

    @Inject(method = "performAttack", at = @At("HEAD"), cancellable = true, remap = false)
    private static void nextechgui$gateAttack(CallbackInfo ci) {
        if (AttackGate.shouldCancel()) {
            ci.cancel();
        }
    }
}
