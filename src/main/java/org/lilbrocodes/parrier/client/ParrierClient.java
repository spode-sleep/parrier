package org.lilbrocodes.parrier.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.networking.FreezeEffectPayload;
import org.lilbrocodes.parrier.networking.NetworkHandler;
import org.lilbrocodes.parrier.networking.ParryPayload;
import org.lilbrocodes.parrier.registries.Textures;
import org.lwjgl.glfw.GLFW;

import java.util.Map;

public class ParrierClient {
    public static final KeyMapping PARRY_KEYBIND = new KeyMapping(
            "key.parrier.parry",
            GLFW.GLFW_KEY_R,
            "category.parrier.parrier"
    );

    // Length of the parry animation (arm pose + screen flash) that "OneParryAtATime" locks
    // attacking/re-parrying for. This is intentionally independent of the configurable
    // gameFreezeTicks duration (which can be disabled/changed), so the lock always covers
    // the animation regardless of freeze settings. Not currently config-exposed.
    public static final int PARRY_ANIMATION_TICKS = 20;

    public static int parryTicks = 0;
    public static int parryAnimationTicks = 0;

    public static boolean screenFlashed = false;
    public static boolean aiFrozen = false;
    public static boolean movementFrozen = false;
    public static boolean animationsFrozen = false;
    public static boolean blocksFrozen = false;
    public static boolean particlesFrozen = false;

    public static void onHudRender(GuiGraphics graphics, int width, int height) {
        if (screenFlashed) {
            graphics.blit(
                    Textures.PARRY_OVERLAY,
                    0, 0,
                    0f, 0f,
                    width,
                    height,
                    width,
                    height
            );
        }
    }

    public static void handleFreezePacket(FreezeEffectPayload payload) {
        Map<String, Boolean> freezeState = payload.state();
        screenFlashed = freezeState.get("flashScreen");
        aiFrozen = freezeState.get("freezeAi");
        movementFrozen = freezeState.get("freezeMovement");
        animationsFrozen = freezeState.get("freezeAnimations");
        blocksFrozen = freezeState.get("freezeBlocks");
        particlesFrozen = freezeState.get("freezeParticles");
        if (screenFlashed) {
            parryAnimationTicks = PARRY_ANIMATION_TICKS;
        }
    }

    @Mod.EventBusSubscriber(modid = Parrier.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(PARRY_KEYBIND);
        }

        @SubscribeEvent
        public static void registerOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("parry_overlay", (gui, graphics, partialTick, width, height) -> onHudRender(graphics, width, height));
        }
    }

    @Mod.EventBusSubscriber(modid = Parrier.MOD_ID, value = Dist.CLIENT)
    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;

            Minecraft client = Minecraft.getInstance();
            boolean bl = false;
            while (PARRY_KEYBIND.consumeClick()) {
                if (client.player == null || screenFlashed || aiFrozen || movementFrozen || animationsFrozen
                        || (ParrierConfig.oneParryAtATime && parryAnimationTicks > 0)) break;
                NetworkHandler.INSTANCE.sendToServer(new ParryPayload(true));
                parryTicks = 4;
                bl = true;
            }
            if (!bl && parryTicks > 0) {
                parryTicks--;
            }
            if (parryAnimationTicks > 0) {
                parryAnimationTicks--;
            }
        }
    }
}
