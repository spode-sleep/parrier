package org.lilbrocodes.parrier.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.Vec3;
import org.lilbrocodes.parrier.config.ParrierConfig;

public class ParryVelocityHandler {
    public record ParryVelocityContext(ServerPlayer player, Projectile projectile) {
    }

    public static void createFireball(ParryVelocityContext context) {
        Vec3 position = context.player().position().add(0, 1, 0);
        Vec3 velocity = context.projectile().getDeltaMovement();

        if (ParrierConfig.backParry && context.projectile().getOwner() != null && context.projectile().getOwner() != context.player()) {
            Vec3 ownerPos = context.projectile().getOwner().getEyePosition();
            Vec3 directionToOwner = ownerPos.subtract(position).normalize();
            velocity = directionToOwner.scale(velocity.length());
        } else {
            velocity = context.player().getLookAngle().normalize().scale(velocity.length());
        }

        SmallFireball fireball = new SmallFireball(context.player().serverLevel(), position.x, position.y, position.z, velocity);
        fireball.setOwner(context.player());
        // Vanilla's SmallFireball constructor only keeps the *direction* of the velocity vector
        // we pass it - it always starts the entity at a small fixed speed (accelerationPower,
        // 0.1 by default) and ramps up over time. Force the real initial speed here so the
        // parried projectile is reflected at full speed immediately, matching the original
        // mod's behavior (and the BackParry fix: this direction is derived from the fireball's
        // actual spawn point above, and is not re-normalized after being scaled by speed).
        fireball.setDeltaMovement(velocity);

        multiplyPower(fireball, ParrierConfig.parryStrength);

        fireball.addTag(context.player().getUUID().toString());
        context.player().serverLevel().addFreshEntity(fireball);
    }

    public static void multiplyPower(SmallFireball fireball, float multiplier) {
        // Pre-1.21 vanilla exposed separate powerX/powerY/powerZ fields for the fireball's
        // continuous per-tick acceleration; that's been collapsed into a single scalar
        // (accelerationPower) applied along the current velocity direction. Multiplying it here
        // is the direct equivalent of the old per-axis multiply.
        fireball.accelerationPower *= multiplier;
    }
}
