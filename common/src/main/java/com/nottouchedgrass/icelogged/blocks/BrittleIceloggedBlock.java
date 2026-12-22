package com.nottouchedgrass.icelogged.blocks;

import com.nottouchedgrass.icelogged.CommonClass;
import com.nottouchedgrass.icelogged.IceloggedBlockUtils;
import com.nottouchedgrass.icelogged.blockentities.BrittleIceloggedBlockEntity;
import com.nottouchedgrass.icelogged.blockentities.IceloggedBlockEntity;
import com.nottouchedgrass.icelogged.payloads.S2CUpdateBlockEntity;
import com.nottouchedgrass.icelogged.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class BrittleIceloggedBlock extends BrittleIceBlock implements EntityBlock {

    public BrittleIceloggedBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new BrittleIceloggedBlockEntity(blockPos, blockState);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @org.jspecify.annotations.Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
        IceloggedBlockUtils.playerDestroy(this, level, player, pos, state, blockEntity, destroyedWith, this.meltsInto());
    }

    @Override
    public void melt(BlockState state, Level level, BlockPos pos) {
        IceloggedBlockUtils.melt(state, level, pos, level.getBlockEntity(pos), this.meltsInto());
        state.getBlock().spawnDestroyParticles(level, pos, state);
    }


    public static void tryFreezeWaterlogged(BlockState waterState, Level level, BlockPos blockPos) {
        if (waterState.getValueOrElse(BlockStateProperties.WATERLOGGED, Boolean.FALSE)) {
            BlockState newState = CommonClass.BRITTLE_ICELOGGED_BLOCK.get().defaultBlockState();
            IceloggedBlockEntity blockEntity = new BrittleIceloggedBlockEntity(blockPos, newState);
            blockEntity.innerState = Optional.of(waterState.trySetValue(BlockStateProperties.WATERLOGGED, false));
            BlockEntity waterBlockEntity = level.getBlockEntity(blockPos);
            if (waterBlockEntity != null) {
                blockEntity.innerBlockEntity = Optional.of(waterBlockEntity.saveWithFullMetadata(level.registryAccess()));
            }

            level.removeBlockEntity(blockPos);
            if (level.setBlockAndUpdate(blockPos, newState)) {
                level.setBlockEntity(blockEntity);
                if (level instanceof ServerLevel) {
                    level.players().forEach(entityPlayer -> {
                        if (Mth.sqrt((float) entityPlayer.distanceToSqr(blockPos.getX(),blockPos.getY(),blockPos.getZ())) < 1024) {
                            //((ServerPlayer) entityPlayer).connection.send(newBlockEntity.getUpdatePacket());
                            //ServerPlayNetworking.send((ServerPlayer) entityPlayer, new S2CUpdateBlockEntity(blockPos, newBlockEntity.saveCustomOnly(level.registryAccess())));
                            Services.PLATFORM.sendPayloadToClient(new S2CUpdateBlockEntity(blockPos, blockEntity.saveCustomOnly(level.registryAccess())), (ServerPlayer) entityPlayer);
                        }
                    });
                }
            }
        }
    }
}