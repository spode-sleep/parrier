package org.lilbrocodes.parrier.mixin.parry;

import net.minecraft.client.Minecraft;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mojang name for Yarn's {@code MinecraftClient}; {@code doAttack()} is {@code startAttack()}.
 */
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void preventAttackDuringParryAnimation(CallbackInfoReturnable<Boolean> cir) {
        if (ParrierConfig.oneParryAtATime && ParrierClient.parryAnimationTicks > 0) {
            cir.setReturnValue(false);
        }
    }
}
