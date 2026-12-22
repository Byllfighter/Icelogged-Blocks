package com.nottouchedgrass.icelogged.blocks;

import com.nottouchedgrass.icelogged.IceloggedBlockUtils;
import com.nottouchedgrass.icelogged.blockentities.FrostedIceloggedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FrostedIceloggedBlock extends FrostedIceBlock implements EntityBlock {

    public FrostedIceloggedBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new FrostedIceloggedBlockEntity(blockPos, blockState);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @org.jspecify.annotations.Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
        IceloggedBlockUtils.playerDestroy(this, level, player, pos, state, blockEntity, destroyedWith, this.meltsInto());
    }

    @Override
    public void melt(BlockState state, Level level, BlockPos pos) {
        IceloggedBlockUtils.melt(state, level, pos, level.getBlockEntity(pos), this.meltsInto());
    }
}