package org.lilbrocodes.parrier.mixin.access;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the protected {@code inGround} field on {@link AbstractArrow} (Mojang name for the
 * Yarn {@code PersistentProjectileEntity#inGround} field, widened via an access widener on the
 * Fabric side of this mod).
 */
@Mixin(AbstractArrow.class)
public interface AbstractArrowAccessor {
    @Accessor("inGround")
    boolean isInGround();
}
