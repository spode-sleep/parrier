package org.lilbrocodes.parrier.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.networking.FreezeEffectPayload;
import org.lilbrocodes.parrier.networking.ParryPayload;
import org.lilbrocodes.parrier.registries.Textures;

import java.util.Map;

public class ParrierClient {
    public static final KeyMapping PARRY_KEYBIND = new KeyMapping(
            "key.parrier.parry",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_R,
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

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ParrierClient::registerKeyMappings);
        NeoForge.EVENT_BUS.addListener(ParrierClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(ParrierClient::onRenderGui);
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(PARRY_KEYBIND);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        boolean bl = false;
        while (PARRY_KEYBIND.consumeClick()) {
            if (client.player == null || screenFlashed || aiFrozen || movementFrozen || animationsFrozen
                    || (ParrierConfig.oneParryAtATime && parryAnimationTicks > 0)) break;
            PacketDistributor.sendToServer(new ParryPayload(true));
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

    private static void onRenderGui(RenderGuiEvent.Post event) {
        if (screenFlashed) {
            GuiGraphics context = event.getGuiGraphics();
            context.blit(
                    Textures.PARRY_OVERLAY,
                    0, 0,
                    0f, 0f,
                    context.guiWidth(),
                    context.guiHeight(),
                    context.guiWidth(),
                    context.guiHeight()
            );
        }
    }

    public static void handleFreezePacket(FreezeEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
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
        });
    }
}
