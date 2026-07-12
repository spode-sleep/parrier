package org.lilbrocodes.parrier.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.networking.FreezeEffectPayload;
import org.lilbrocodes.parrier.networking.ParryPayload;
import org.lilbrocodes.parrier.registries.Textures;

import java.util.Map;

public class ParrierClient implements ClientModInitializer {
    public static final KeyBinding PARRY_KEYBIND = new KeyBinding(
            "key.parrier.parry",
            InputUtil.Type.KEYSYM,
            InputUtil.GLFW_KEY_R,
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

    @Override
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(PARRY_KEYBIND);
        FreezeEffectPayload.registerReceiver();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean bl = false;
            while (PARRY_KEYBIND.wasPressed()) {
                if (client.player == null || screenFlashed || aiFrozen || movementFrozen || animationsFrozen
                        || (ParrierConfig.oneParryAtATime && parryAnimationTicks > 0)) break;
                ClientPlayNetworking.send(new ParryPayload(true));
                parryTicks = 4;
                bl = true;
            }
            if (!bl && parryTicks > 0) {
                parryTicks --;
            }
            if (parryAnimationTicks > 0) {
                parryAnimationTicks --;
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> onHudRender(drawContext));

    }

    public static void onHudRender(DrawContext context) {
        if (screenFlashed) {
            context.drawTexture(
                Textures.PARRY_OVERLAY,
                0, 0,
                0f, 0f,
                context.getScaledWindowWidth(),
                context.getScaledWindowHeight(),
                context.getScaledWindowWidth(),
                context.getScaledWindowHeight()
            );
        }
    }



    public static void handleFreezePacket(MinecraftClient client, ClientPlayNetworkHandler playNetworkHandler, PacketByteBuf packetByteBuf, PacketSender packetSender) {
        Map<String, Boolean> freezeState = FreezeEffectPayload.read(packetByteBuf).state();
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
}
