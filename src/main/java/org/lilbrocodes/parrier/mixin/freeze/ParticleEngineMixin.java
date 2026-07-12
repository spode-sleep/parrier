package org.lilbrocodes.parrier.mixin.freeze;

import net.minecraft.client.particle.ParticleEngine;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.util.Environment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mojang name for Yarn's {@code ParticleManager}.
 */
@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void tickMove(CallbackInfo ci) {
        if (Environment.isClient()) {
            if (ParrierClient.particlesFrozen) {
                ci.cancel();
            }
        } else {
            if (!Parrier.queuedParries.isEmpty() && ParrierConfig.freezeParticles) {
                ci.cancel();
            }
        }
    }
}
