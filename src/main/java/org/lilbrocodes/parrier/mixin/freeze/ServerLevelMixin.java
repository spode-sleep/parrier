package org.lilbrocodes.parrier.mixin.freeze;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import org.lilbrocodes.parrier.Parrier;
import org.lilbrocodes.parrier.client.ParrierClient;
import org.lilbrocodes.parrier.config.ParrierConfig;
import org.lilbrocodes.parrier.util.Environment;
import org.lilbrocodes.parrier.util.MixinUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Mojang name for Yarn's {@code ServerWorld}. {@code tickBlock}/{@code tickFluid} keep their
 * Yarn names in Mojang mappings too; Yarn's {@code ServerWorld#updateNeighbors(BlockPos, Block)}
 * is Mojang's {@code ServerLevel#blockUpdated(BlockPos, Block)}.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Shadow protected abstract void tickBlock(BlockPos pos, Block block);

    @Shadow protected abstract void tickFluid(BlockPos pos, Fluid fluid);

    @Unique private List<MixinUtils.TickBlockCall> tickBlockCalls = new ArrayList<>();
    @Unique private boolean fixingTickBlockCalls;
    @Unique private List<MixinUtils.TickBlockCall> updateNeighborsCalls = new ArrayList<>();
    @Unique private boolean fixingUpdateNeighborsCalls;
    @Unique private List<MixinUtils.TickFluidCall> tickFluidCalls = new ArrayList<>();
    @Unique private boolean fixingTickFluidCalls;

    @Inject(method = "tickBlock", at = @At("HEAD"), cancellable = true)
    public void pauseBlockTicks(BlockPos pos, Block block, CallbackInfo ci) {
        if (Environment.isClient()) {
            if (ParrierClient.blocksFrozen) ci.cancel();
        } else {
            if (!Parrier.queuedParries.isEmpty() && ParrierConfig.freezeBlocks) ci.cancel();
        }

        if (ci.isCancelled()) tickBlockCalls.add(new MixinUtils.TickBlockCall(pos, block));
        else if(!fixingTickBlockCalls) {
            fixingTickBlockCalls = true;
            tickBlockCalls.forEach(call -> tickBlock(call.pos(), call.block()));
            tickBlockCalls.clear();
            fixingTickBlockCalls = false;
        }
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    public void pauseFluidTicks(BlockPos pos, Fluid fluid, CallbackInfo ci) {
        if (Environment.isClient()) {
            if (ParrierClient.blocksFrozen) ci.cancel();
        } else {
            if (!Parrier.queuedParries.isEmpty() && ParrierConfig.freezeBlocks) ci.cancel();
        }

        if (ci.isCancelled()) tickFluidCalls.add(new MixinUtils.TickFluidCall(pos, fluid));
        else if(!fixingTickFluidCalls) {
            fixingTickFluidCalls = true;
            tickFluidCalls.forEach(call -> tickFluid(call.pos(), call.fluid()));
            tickFluidCalls.clear();
            fixingTickFluidCalls = false;
        }
    }

    @Inject(method = "blockUpdated", at = @At("HEAD"), cancellable = true)
    public void pauseNeighborUpdates4(BlockPos pos, Block block, CallbackInfo ci) {
        if (Environment.isClient()) {
            if (ParrierClient.blocksFrozen) ci.cancel();
        } else {
            if (!Parrier.queuedParries.isEmpty() && ParrierConfig.freezeBlocks) ci.cancel();
        }

        if (ci.isCancelled()) updateNeighborsCalls.add(new MixinUtils.TickBlockCall(pos, block));
        else if(!fixingUpdateNeighborsCalls) {
            fixingUpdateNeighborsCalls = true;
            updateNeighborsCalls.forEach(call -> tickBlock(call.pos(), call.block()));
            updateNeighborsCalls.clear();
            fixingUpdateNeighborsCalls = false;
        }
    }
}
