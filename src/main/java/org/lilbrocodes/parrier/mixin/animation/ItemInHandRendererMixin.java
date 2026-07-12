package org.lilbrocodes.parrier.mixin.animation;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mojang name for Yarn's {@code HeldItemRenderer}. Method renames vs. Yarn:
 * renderFirstPersonItem -> renderArmWithItem, renderMapInBothHands -> renderTwoHandedMap,
 * renderMapInOneHand -> renderOneHandedMap. The {@code client} shadow field is named
 * {@code minecraft} here, and {@code Hand}/{@code Arm}/{@code MatrixStack}/{@code
 * VertexConsumerProvider}/{@code ModelTransformationMode} are {@code InteractionHand}/{@code
 * HumanoidArm}/{@code PoseStack}/{@code MultiBufferSource}/{@code ItemDisplayContext}.
 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow @Final private EntityRenderDispatcher entityRenderDispatcher;
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    public void renderOtherArm(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand, float swingProgress, ItemStack item, float equipProgress, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci) {
        if (!ParrierClient.screenFlashed) return;
        matrices.pushPose();
        matrices.translate(-0.9, -1.9, 0);
        matrices.scale(1.5f, 1.5f, 1.5f);
        matrices.mulPose(Axis.YP.rotationDegrees(-30));
        matrices.mulPose(Axis.ZP.rotationDegrees(-120));
        boolean bl = fromHand(hand) == HumanoidArm.LEFT;
        float f = bl ? 1.0F : -1.0F;
        float g = Mth.sqrt(0);
        float h = -0.3F * Mth.sin(g * (float) Math.PI);
        float i = 0.4F * Mth.sin(g * (float) (Math.PI * 2));
        float j = -0.4F * Mth.sin(0 * (float) Math.PI);
        matrices.translate(f * (h + 0.64000005F), i + -0.6F + 0 * -0.6F, j + -0.71999997F);
        matrices.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        float k = Mth.sin(0 * 0 * (float) Math.PI);
        float l = Mth.sin(g * (float) Math.PI);
        matrices.mulPose(Axis.YP.rotationDegrees(f * l * 70.0F));
        matrices.mulPose(Axis.ZP.rotationDegrees(f * k * -20.0F));
        AbstractClientPlayer abstractClientPlayer = this.minecraft.player;
        RenderSystem.setShaderTexture(0, abstractClientPlayer.getSkinTextureLocation());
        matrices.translate(f * -1.0F, 3.6F, 3.5F);
        matrices.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        matrices.mulPose(Axis.XP.rotationDegrees(200.0F));
        matrices.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        matrices.translate(f * 5.6F, 0.0F, 0.0F);
        PlayerRenderer playerRenderer = (PlayerRenderer) this.entityRenderDispatcher
                .<AbstractClientPlayer>getRenderer(abstractClientPlayer);
        if (bl) {
            playerRenderer.renderRightHand(matrices, vertexConsumers, light, abstractClientPlayer);
        } else {
            playerRenderer.renderLeftHand(matrices, vertexConsumers, light, abstractClientPlayer);
        }
        matrices.popPose();
    }

    @Inject(method = "renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    public void disableOffhandItem(LivingEntity entity, ItemStack stack, ItemDisplayContext renderMode, boolean leftHanded, PoseStack matrices, MultiBufferSource vertexConsumers, int light, CallbackInfo ci) {
        if (ParrierClient.screenFlashed && fromLeftHanded(leftHanded) == Minecraft.getInstance().options.mainHand().get().getOpposite()) ci.cancel();
    }

    @Inject(method = "renderTwoHandedMap", at = @At("HEAD"), cancellable = true)
    public void disableMapRenderingA(PoseStack matrices, MultiBufferSource vertexConsumers, int light, float pitch, float equipProgress, float swingProgress, CallbackInfo ci) {
        if (ParrierClient.screenFlashed) ci.cancel();
    }

    @Inject(method = "renderOneHandedMap", at = @At("HEAD"), cancellable = true)
    public void disableMapRenderingB(PoseStack matrices, MultiBufferSource vertexConsumers, int light, float equipProgress, HumanoidArm arm, float swingProgress, ItemStack stack, CallbackInfo ci) {
        if (ParrierClient.screenFlashed && arm == Minecraft.getInstance().options.mainHand().get().getOpposite()) ci.cancel();
    }

    @Unique
    private HumanoidArm fromHand(InteractionHand hand) {
        HumanoidArm dominantArm = Minecraft.getInstance().options.mainHand().get();
        return hand.equals(InteractionHand.MAIN_HAND) ? dominantArm : dominantArm.getOpposite();
    }

    @Unique HumanoidArm fromLeftHanded(boolean leftHanded) {
        return leftHanded ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }
}
