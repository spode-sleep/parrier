package org.lilbrocodes.parrier.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.mixin.AbstractArrowAccessor;

import java.util.UUID;

public class ProjectilePredicate {

    public static boolean test(Entity entity, UUID testerUuid) {
        boolean ret;
        if (entity instanceof Arrow arrowEntity) {
            ret = !((AbstractArrowAccessor) arrowEntity).isInGround();
        } else ret = entity instanceof Projectile projectile && !projectile.getDeltaMovement().equals(new Vec3(0, 0, 0));
        if (ParrierConfig.reParry) return ret;
        else return (!entity.getTags().contains(testerUuid.toString()) && ret);
    }
}
