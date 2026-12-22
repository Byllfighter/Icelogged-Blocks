package com.nottouchedgrass.icelogged;

import com.nottouchedgrass.icelogged.blockentities.IceloggedBlockEntity;
import com.nottouchedgrass.icelogged.extensions.IceBlockExtension;
import com.nottouchedgrass.icelogged.payloads.S2CUpdateBlockEntity;
import com.nottouchedgrass.icelogged.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.storage.TagValueInput;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.Nullable;

public class IceloggedBlockUtils {

    public static boolean canContainWater(Block block) {
        return (block instanceof LiquidBlockContainer && !(block instanceof LiquidBlock));
    }

    public static void playerDestroy(Block block, ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack destroyedWith, BlockState meltsInto) {
        //super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        ((IceBlockExtension)block)._IceloggedBlocks$callBlockPlayerDestroy(level, player, pos, state, blockEntity, destroyedWith);
        if (!EnchantmentHelper.hasTag(destroyedWith, EnchantmentTags.PREVENTS_ICE_MELTING)) {
            if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
                level.removeBlock(pos, false);
                return;
            }

            BlockState belowState = level.getBlockState(pos.below());
            if (belowState.is(BlockTags.ICE_MELTS_WHEN_DESTROYED_ABOVE) || belowState.liquid()) {
                //level.setBlockAndUpdate(pos, meltsInto());
                //melt.accept(state, level, pos);
                IceloggedBlockUtils.melt(state, level, pos, blockEntity, meltsInto);
            } else {
                IceloggedBlockUtils.melt(state, level, pos, blockEntity, Blocks.AIR.defaultBlockState());
            }
        }
    }

    public static void melt(BlockState blockState, Level level, BlockPos blockPos, BlockEntity blockEntity, BlockState meltsInto) {
        if (blockEntity instanceof IceloggedBlockEntity iceloggedBlockEntity) {
            //BlockState below = level.getBlockState(blockPos.below());
            boolean hasWater = (!level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, blockPos)) /* && (below.is(BlockTags.ICE_MELTS_WHEN_DESTROYED_ABOVE) || below.liquid()) Remembered! */;
            if (iceloggedBlockEntity.innerState.isPresent()) {
                BlockState innerState = iceloggedBlockEntity.innerState.get();
                if (hasWater && meltsInto.is(Blocks.WATER)) {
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
                    level.setBlockAndUpdate(blockPos, meltsInto);
                    level.neighborChanged(blockPos, meltsInto.getBlock(), null);
                }
            }
        }
    }
}