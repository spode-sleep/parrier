package org.lilbrocodes.parrier;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.networking.FreezeEffectPayload;
import org.lilbrocodes.parrier.networking.ParryPayload;
import org.lilbrocodes.parrier.registries.ModItems;
import org.lilbrocodes.parrier.registries.Sounds;
import org.lilbrocodes.parrier.util.NetworkUtil;
import org.lilbrocodes.parrier.util.ParryVelocityHandler;
import org.lilbrocodes.parrier.util.ProjectilePredicate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod(Parrier.MOD_ID)
public class Parrier {
    public static final String MOD_ID = "parrier";
    public static final ResourceLocation PARRY_C2S_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "parry_c2s");
    public static final ResourceLocation FREEZE_S2C_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "freeze_s2c");
    public static final Map<UUID, Integer> parryTicksList = new HashMap<>();
    public static final Map<ParryVelocityHandler.ParryVelocityContext, Integer> queuedParries = new HashMap<>();

    public Parrier(IEventBus modEventBus, ModContainer modContainer) {
        Sounds.SOUNDS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        MidnightConfig.init(MOD_ID, ParrierConfig.class);

        modEventBus.addListener(this::registerPayloadHandlers);

        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onLevelTick);

        if (FMLEnvironment.dist.isClient()) {
            ParrierClient.init(modEventBus);
        }
    }

    private void registerPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(ParryPayload.TYPE, ParryPayload.STREAM_CODEC, ParryPayload::handle);
        registrar.playToClient(FreezeEffectPayload.TYPE, FreezeEffectPayload.STREAM_CODEC, ParrierClient::handleFreezePacket);
    }

    private void fixMap(Map<UUID, Integer> map, MinecraftServer server) {
        map.entrySet().removeIf(entry -> server.getPlayerList().getPlayer(entry.getKey()) == null && entry.getValue() == 0);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            map.putIfAbsent(player.getUUID(), 0);
        }
    }

    private void onServerTick(ServerTickEvent.Pre event) {
        fixMap(parryTicksList, event.getServer());
    }

    private void onLevelTick(LevelTickEvent.Pre event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        for (ServerPlayer player : level.players()) {
            if (parryTicksList.get(player.getUUID()) > 0) {
                AABB box = player.getBoundingBox().inflate(ParrierConfig.parryRange);
                List<Entity> projectiles = level.getEntities(player, box, entity -> ProjectilePredicate.test(entity, player.getUUID()));

                if (!projectiles.isEmpty()) {
                    level.playSound(null, player, Sounds.PARRY.get(), SoundSource.PLAYERS, 2.0f, 1.0f);
                    NetworkUtil.handleParryEvent(player);
                    parryTicksList.put(player.getUUID(), 0);
                } else {
                    parryTicksList.put(player.getUUID(), parryTicksList.get(player.getUUID()) - 1);
                }

                for (Entity entity : projectiles) {
                    Projectile projectile = (Projectile) entity;
                    queuedParries.put(new ParryVelocityHandler.ParryVelocityContext(player, projectile), ParrierConfig.gameFreezeTicks);
                    projectile.discard();
                }
            }
        }

        List<ParryVelocityHandler.ParryVelocityContext> lazyRemove = new ArrayList<>();
        for (Map.Entry<ParryVelocityHandler.ParryVelocityContext, Integer> entry : queuedParries.entrySet()) {
            if (entry.getValue() == 0) {
                ParryVelocityHandler.createFireball(entry.getKey());
                lazyRemove.add(entry.getKey());
                NetworkUtil.unfreezeClients(entry.getKey().player());
            } else {
                queuedParries.put(entry.getKey(), entry.getValue() - 1);
            }
        }
        lazyRemove.forEach(queuedParries::remove);
    }
}
