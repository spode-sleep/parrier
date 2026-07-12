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
        Vec3 position = context.player.position().add(0, 1, 0);
        Vec3 velocity = context.projectile.getDeltaMovement();

        if (ParrierConfig.backParry && context.projectile.getOwner() != null && context.projectile.getOwner() != context.player) {
            Vec3 ownerPos = context.projectile.getOwner().getEyePosition();
            Vec3 directionToOwner = ownerPos.subtract(position).normalize();
            velocity = directionToOwner.scale(velocity.length());
        } else {
            velocity = context.player.getLookAngle().normalize().scale(velocity.length());
        }

        SmallFireball fireball = new SmallFireball(context.player.serverLevel(), position.x, position.y, position.z, velocity.x, velocity.y, velocity.z);
        fireball.setOwner(context.player);

        multiplyPower(fireball, ParrierConfig.parryStrength);

        fireball.addTag(context.player.getUUID().toString());
        context.player.serverLevel().addFreshEntity(fireball);
    }

    public static void multiplyPower(SmallFireball fireball, float multiplier) {
        fireball.xPower *= multiplier;
        fireball.yPower *= multiplier;
        fireball.zPower *= multiplier;
    }
}
