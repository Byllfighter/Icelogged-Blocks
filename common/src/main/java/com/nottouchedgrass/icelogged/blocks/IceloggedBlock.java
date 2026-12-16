package com.nottouchedgrass.icelogged.blocks;

import com.mojang.serialization.MapCodec;
import com.nottouchedgrass.icelogged.blockentities.IceloggedBlockEntity;
import com.nottouchedgrass.icelogged.payloads.S2CUpdateBlockEntity;
import com.nottouchedgrass.icelogged.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.TagValueInput;
import org.jetbrains.annotations.Nullable;

public class IceloggedBlock extends HalfTransparentBlock implements EntityBlock {
    //public static final MapCodec<IceloggedBlock> CODEC = simpleCodec(IceloggedBlock::new);

    //public MapCodec<? extends IceloggedBlock> codec() {
    //    return CODEC;
    //}

    public IceloggedBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new IceloggedBlockEntity(blockPos, blockState);
    }

    @Override
    protected boolean skipRendering(
            BlockState state,
            BlockState neighborState,
            Direction direction
    ) {
        if (neighborState.is(Blocks.ICE) || neighborState.is(this)) {
            return true;
        }

        return super.skipRendering(state, neighborState, direction);
    }

    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith) {
        super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        if (!EnchantmentHelper.hasTag(destroyedWith, EnchantmentTags.PREVENTS_ICE_MELTING)) {
            if ((Boolean)level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
                level.removeBlock(pos, false);
                return;
            }

            BlockState belowState = level.getBlockState(pos.below());
            if (belowState.is(BlockTags.ICE_MELTS_WHEN_DESTROYED_ABOVE) || belowState.liquid()) {
                //level.setBlockAndUpdate(pos, meltsInto());
                this.melt(state, level, pos, blockEntity);
            }
        }
    }


    protected void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        if (serverLevel.getBrightness(LightLayer.BLOCK, blockPos) > 11 - blockState.getLightDampening()) {
            this.melt(blockState, serverLevel, blockPos, serverLevel.getBlockEntity(blockPos));
        }
    }

    protected void melt(BlockState blockState, Level level, BlockPos blockPos, BlockEntity blockEntity) {
        if (blockEntity instanceof IceloggedBlockEntity iceloggedBlockEntity) {
            BlockState below = level.getBlockState(blockPos.below());
            boolean hasWater = (!level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, blockPos)) /*&& (below.blocksMotion() || below.liquid()) Don't remember what was that... */;
            if (iceloggedBlockEntity.innerState.isPresent()) {
                BlockState innerState = iceloggedBlockEntity.innerState.get();
                if (hasWater) {
                    innerState = innerState.trySetValue(BlockStateProperties.WATERLOGGED, true);
                }
                level.removeBlockEntity(blockPos);
                level.setBlockAndUpdate(blockPos, innerState);
                if (!innerState.getFluidState().isEmpty()) {
                    level.scheduleTick(
                            blockPos,
                            innerState.getFluidState().getType(),
                            innerState.getFluidState().getType().getTickDelay(level)
                    );
                }
                BlockEntity newBlockEntity = level.getBlockEntity(blockPos);
                if (newBlockEntity != null && iceloggedBlockEntity.innerBlockEntity.isPresent()) {;
                    newBlockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), iceloggedBlockEntity.innerBlockEntity.get()));
                    newBlockEntity.setChanged();
                    level.blockEntityChanged(blockPos);
                    level.players().forEach(entityPlayer -> {
                        if (Mth.sqrt((float) entityPlayer.distanceToSqr(blockPos.getX(),blockPos.getY(),blockPos.getZ())) < 1024) {
                            //((ServerPlayer) entityPlayer).connection.send(newBlockEntity.getUpdatePacket());
                            //ServerPlayNetworking.send((ServerPlayer) entityPlayer, new S2CUpdateBlockEntity(blockPos, newBlockEntity.saveCustomOnly(level.registryAccess())));
                            Services.PLATFORM.sendPayloadToClient(new S2CUpdateBlockEntity(blockPos, newBlockEntity.saveCustomOnly(level.registryAccess())), (ServerPlayer) entityPlayer);
                        }
                    });
                }
                level.sendBlockUpdated(
                        blockPos,
                        innerState,
                        innerState,
                        3
                );
                /*
                iceloggedBlockEntity.innerBlockEntity.ifPresent(compoundTag -> {
                    BlockEntity innerBlockEntity = BlockEntity.loadStatic(blockPos, iceloggedBlockEntity.innerState.get(), compoundTag, level.registryAccess());
                    if (innerBlockEntity != null) {
                        level.setBlockEntity(innerBlockEntity);
                    }
                });
                 */
            } else {
                if (hasWater) {
                    level.setBlockAndUpdate(blockPos, Blocks.WATER.defaultBlockState());
                }
            }
        }
    }
}