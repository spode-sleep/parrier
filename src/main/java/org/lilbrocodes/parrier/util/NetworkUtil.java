package org.lilbrocodes.parrier.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.networking.FreezeEffectPayload;
import org.lilbrocodes.parrier.networking.NetworkHandler;

import java.util.HashMap;
import java.util.Map;

public class NetworkUtil {

    public static void send(ServerPlayer player, boolean flashScreen, boolean freezeMovement, boolean freezeAnimations, boolean freezeAi, boolean freezeBlocks, boolean freezeParticles) {
        Map<String, Boolean> data = new HashMap<>();
        data.put("flashScreen", flashScreen);
        data.put("freezeMovement", freezeMovement);
        data.put("freezeAnimations", freezeAnimations);
        data.put("freezeAi", freezeAi);
        data.put("freezeBlocks", freezeBlocks);
        data.put("freezeParticles", freezeParticles);
        NetworkHandler.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new FreezeEffectPayload(data));
    }

    public static void handleParryEvent(ServerPlayer source) {
        send(source, ParrierConfig.flashScreen, ParrierConfig.freezeMovement, ParrierConfig.freezeAnimations, ParrierConfig.freezeAi, ParrierConfig.freezeBlocks, ParrierConfig.freezeParticles);
        for (ServerPlayer player : source.serverLevel().players()) {
            if (player.getUUID() != source.getUUID()) {
                send(player, false, ParrierConfig.freezeMovement, ParrierConfig.freezeAnimations, ParrierConfig.freezeAi, ParrierConfig.freezeBlocks, ParrierConfig.freezeParticles);
            }
        }
    }

    public static void unfreezeClients(ServerPlayer source) {
        for (ServerPlayer player : source.serverLevel().players()) {
            send(player, false, false, false, false, false, false);
        }
    }
}
