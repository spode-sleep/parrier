package org.lilbrocodes.parrier.mixin.freeze;

import net.minecraft.client.renderer.texture.TextureAtlas;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mojang name for Yarn's SpriteAtlasTexture; the sprite-animation tick method is named
 * cycleAnimationFrames() rather than tickAnimatedSprites().
 */
@Mixin(TextureAtlas.class)
public class TextureAtlasMixin {
    @Inject(method = "cycleAnimationFrames", at = @At("HEAD"), cancellable = true)
    public void pauseAnimations(CallbackInfo ci) {
        if (ParrierClient.animationsFrozen) ci.cancel();
    }
}
