package org.lilbrocodes.parrier.mixin.parry;

import net.minecraft.client.MinecraftClient;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"), cancellable = true)
    private void preventAttackDuringParryAnimation(CallbackInfoReturnable<Boolean> cir) {
        if (ParrierConfig.oneParryAtATime && ParrierClient.parryAnimationTicks > 0) {
            cir.setReturnValue(false);
        }
    }
}
