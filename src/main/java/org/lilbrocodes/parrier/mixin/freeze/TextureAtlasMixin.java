package org.lilbrocodes.parrier.mixin.freeze;

import net.minecraft.client.renderer.texture.TextureAtlas;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mojang name for Yarn's {@code SpriteAtlasTexture}. Yarn's {@code tickAnimatedSprites} is just
 * the {@link net.minecraft.client.renderer.texture.Tickable#tick()} implementation here.
 */
@Mixin(TextureAtlas.class)
public class TextureAtlasMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void pauseAnimations(CallbackInfo ci) {
        if (ParrierClient.animationsFrozen) ci.cancel();
    }
}
