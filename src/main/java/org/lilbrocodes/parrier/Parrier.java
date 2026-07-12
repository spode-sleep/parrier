package org.lilbrocodes.parrier;

import eu.midnightdust.lib.config.MidnightConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.networking.NetworkHandler;
import org.lilbrocodes.parrier.registries.ModItems;
import org.lilbrocodes.parrier.registries.Sounds;
import org.lilbrocodes.parrier.util.NetworkUtil;
import org.lilbrocodes.parrier.util.ParryVelocityHandler;
import org.lilbrocodes.parrier.util.ProjectilePredicate;

import java.util.*;

@Mod(Parrier.MOD_ID)
public class Parrier {
    public static final String MOD_ID = "parrier";
    public static final Map<UUID, Integer> parryTicksList = new HashMap<>();
    public static final Map<ParryVelocityHandler.ParryVelocityContext, Integer> queuedParries = new HashMap<>();

    public Parrier() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        Sounds.SOUNDS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        NetworkHandler.register();
        MidnightConfig.init(MOD_ID, ParrierConfig.class);
    }

    private void fixMap(Map<UUID, Integer> map, MinecraftServer server) {
        map.entrySet().removeIf(entry -> server.getPlayerList().getPlayer(entry.getKey()) == null && entry.getValue() == 0);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            map.putIfAbsent(player.getUUID(), 0);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        fixMap(parryTicksList, event.getServer());
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (!(event.level instanceof ServerLevel level)) return;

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
