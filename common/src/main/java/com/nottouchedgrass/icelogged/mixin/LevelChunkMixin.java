package com.nottouchedgrass.icelogged.mixin;

import com.nottouchedgrass.icelogged.IceloggedBlockUtils;
import com.nottouchedgrass.icelogged.blocks.BrittleIceloggedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class LevelChunkMixin {
    @Shadow
    @Final
    private Level level;

    @Inject(
            method = "setBlockState",
            at = @At(value = "TAIL")
    )
    private void setBlockMixin(BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> cir) {
        if (this.level instanceof ServerLevel serverLevel) {
            Direction[] directions = new Direction[]{Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.WEST};
            if (IceloggedBlockUtils.canContainWater(state.getBlock())) {
                for (Direction direction : directions) {
                    if (serverLevel.getBlockState(pos.relative(direction)).is(Blocks.BLUE_ICE)) {
                        BrittleIceloggedBlock.tryFreezeWaterlogged(state, serverLevel, pos);
                    }
                }
            } else if (state.is(Blocks.BLUE_ICE)) {
                for (Direction direction : directions) {
                    BlockPos relativePos = pos.relative(direction);
                    BlockState relativeState = serverLevel.getBlockState(relativePos);
                    if (IceloggedBlockUtils.canContainWater(relativeState.getBlock())) {
                        BrittleIceloggedBlock.tryFreezeWaterlogged(relativeState, serverLevel, relativePos);
                    }
                }
            }
        }
    }
}
