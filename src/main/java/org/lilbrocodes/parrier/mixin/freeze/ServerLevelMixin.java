package org.lilbrocodes.parrier.mixin.freeze;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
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
 * Between 1.20.1 and 1.21.1, vanilla moved block-neighbor/comparator propagation off of
 * World/Level and onto a dedicated NeighborUpdater (see net.minecraft.world.level.redstone.*),
 * with only ServerLevel (not the shared abstract Level, and not ClientLevel) providing a real
 * implementation - Level's own updateNeighborsAt/neighborChanged overloads are now empty stubs.
 * So, unlike the original Fabric mixin (which mixed into World for these), this mixin targets
 * ServerLevel directly, and folds in what used to be the separate WorldMixin. There is no longer
 * a standalone "updateComparators" method to intercept - comparator updates are now dispatched
 * through the same neighborChanged path, which is still covered below.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Shadow
    private void tickBlock(BlockPos pos, Block block) {
        throw new UnsupportedOperationException();
    }

    @Shadow
    private void tickFluid(BlockPos pos, Fluid fluid) {
        throw new UnsupportedOperationException();
    }

    @Shadow
    public abstract void updateNeighborsAt(BlockPos pos, Block block);

    @Shadow
    public abstract void updateNeighborsAtExceptFromFacing(BlockPos pos, Block block, Direction direction);

    @Shadow
    public abstract void neighborChanged(BlockPos pos, Block block, BlockPos fromPos);

    @Shadow
    public abstract void neighborChanged(BlockState state, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving);

    @Unique private final List<MixinUtils.TickBlockCall> tickBlockCalls = new ArrayList<>();
    @Unique private boolean fixingTickBlockCalls;
    @Unique private final List<MixinUtils.TickFluidCall> tickFluidCalls = new ArrayList<>();
    @Unique private boolean fixingTickFluidCalls;
    @Unique private final List<MixinUtils.TickBlockCall> updateNeighborsAtCalls = new ArrayList<>();
    @Unique private boolean fixingUpdateNeighborsAtCalls;
    @Unique private final List<MixinUtils.UpdateNeighborsExceptCall> updateNeighborsAtExceptCalls = new ArrayList<>();
    @Unique private boolean fixingUpdateNeighborsAtExceptCalls;
    @Unique private final List<MixinUtils.UpdateNeighborACall> neighborChangedACalls = new ArrayList<>();
    @Unique private boolean fixingNeighborChangedACalls;
    @Unique private final List<MixinUtils.UpdateNeighborBCall> neighborChangedBCalls = new ArrayList<>();
    @Unique private boolean fixingNeighborChangedBCalls;

    @Unique
    private static boolean shouldFreezeBlocks() {
        if (Environment.isClient()) {
            return ParrierClient.blocksFrozen;
        } else {
            return !Parrier.queuedParries.isEmpty() && ParrierConfig.freezeBlocks;
        }
    }

    @Inject(method = "tickBlock", at = @At("HEAD"), cancellable = true)
    public void pauseBlockTicks(BlockPos pos, Block block, CallbackInfo ci) {
        if (shouldFreezeBlocks()) ci.cancel();

        if (ci.isCancelled()) tickBlockCalls.add(new MixinUtils.TickBlockCall(pos, block));
        else if (!fixingTickBlockCalls) {
            fixingTickBlockCalls = true;
            tickBlockCalls.forEach(call -> tickBlock(call.pos(), call.block()));
            tickBlockCalls.clear();
            fixingTickBlockCalls = false;
        }
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    public void pauseFluidTicks(BlockPos pos, Fluid fluid, CallbackInfo ci) {
        if (shouldFreezeBlocks()) ci.cancel();

        if (ci.isCancelled()) tickFluidCalls.add(new MixinUtils.TickFluidCall(pos, fluid));
        else if (!fixingTickFluidCalls) {
            fixingTickFluidCalls = true;
            tickFluidCalls.forEach(call -> tickFluid(call.pos(), call.fluid()));
            tickFluidCalls.clear();
            fixingTickFluidCalls = false;
        }
    }

    @Inject(method = "updateNeighborsAt", at = @At("HEAD"), cancellable = true)
    public void pauseUpdateNeighborsAt(BlockPos pos, Block block, CallbackInfo ci) {
        if (shouldFreezeBlocks()) ci.cancel();

        if (ci.isCancelled()) updateNeighborsAtCalls.add(new MixinUtils.TickBlockCall(pos, block));
        else if (!fixingUpdateNeighborsAtCalls) {
            fixingUpdateNeighborsAtCalls = true;
            updateNeighborsAtCalls.forEach(call -> updateNeighborsAt(call.pos(), call.block()));
            updateNeighborsAtCalls.clear();
            fixingUpdateNeighborsAtCalls = false;
        }
    }

    @Inject(method = "updateNeighborsAtExceptFromFacing", at = @At("HEAD"), cancellable = true)
    public void pauseUpdateNeighborsAtExcept(BlockPos pos, Block sourceBlock, Direction direction, CallbackInfo ci) {
        if (shouldFreezeBlocks()) ci.cancel();

        if (ci.isCancelled()) updateNeighborsAtExceptCalls.add(new MixinUtils.UpdateNeighborsExceptCall(pos, sourceBlock, direction));
        else if (!fixingUpdateNeighborsAtExceptCalls) {
            fixingUpdateNeighborsAtExceptCalls = true;
            updateNeighborsAtExceptCalls.forEach(call -> updateNeighborsAtExceptFromFacing(call.pos(), call.sourceBlock(), call.direction()));
            updateNeighborsAtExceptCalls.clear();
            fixingUpdateNeighborsAtExceptCalls = false;
        }
    }

    @Inject(method = "neighborChanged(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"), cancellable = true)
    public void pauseNeighborChangedA(BlockPos pos, Block sourceBlock, BlockPos sourcePos, CallbackInfo ci) {
        if (shouldFreezeBlocks()) ci.cancel();

        if (ci.isCancelled()) neighborChangedACalls.add(new MixinUtils.UpdateNeighborACall(pos, sourceBlock, sourcePos));
        else if (!fixingNeighborChangedACalls) {
            fixingNeighborChangedACalls = true;
            neighborChangedACalls.forEach(call -> neighborChanged(call.pos(), call.sourceBlock(), call.sourcePos()));
            neighborChangedACalls.clear();
            fixingNeighborChangedACalls = false;
        }
    }

    @Inject(method = "neighborChanged(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos;Z)V", at = @At("HEAD"), cancellable = true)
    public void pauseNeighborChangedB(BlockState state, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify, CallbackInfo ci) {
        if (shouldFreezeBlocks()) ci.cancel();

        if (ci.isCancelled()) neighborChangedBCalls.add(new MixinUtils.UpdateNeighborBCall(state, pos, sourceBlock, sourcePos, notify));
        else if (!fixingNeighborChangedBCalls) {
            fixingNeighborChangedBCalls = true;
            neighborChangedBCalls.forEach(call -> neighborChanged(call.state(), call.pos(), call.sourceBlock(), call.sourcePos(), call.n()));
            neighborChangedBCalls.clear();
            fixingNeighborChangedBCalls = false;
        }
    }
}
