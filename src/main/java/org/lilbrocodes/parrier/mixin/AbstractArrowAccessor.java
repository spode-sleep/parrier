package org.lilbrocodes.parrier.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Replaces the Fabric access widener (which widened PersistentProjectileEntity#inGround) with a
 * Mixin accessor, as recommended for NeoForge - this is checked/verified by the build itself.
 */
@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
    @Accessor("inGround")
    boolean isInGround();
}
