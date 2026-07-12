package org.lilbrocodes.parrier.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

public class MixinUtils {
    public record UpdateNeighborsExceptCall(BlockPos pos, Block sourceBlock, Direction direction) {

    }

    public record UpdateNeighborACall(BlockPos pos, Block sourceBlock, BlockPos sourcePos) {

    }

    public record UpdateNeighborBCall(BlockState state, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean n) {

    }

    public record TickBlockCall(BlockPos pos, Block block) {

    }

    public record TickFluidCall(BlockPos pos, Fluid fluid) {

    }
}
