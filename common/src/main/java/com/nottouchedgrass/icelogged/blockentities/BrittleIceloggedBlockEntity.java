package com.nottouchedgrass.icelogged.blockentities;

import com.nottouchedgrass.icelogged.CommonClass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class BrittleIceloggedBlockEntity extends IceloggedBlockEntity {

    public BrittleIceloggedBlockEntity(BlockPos pos, BlockState state) {
        super(CommonClass.BRITTLE_ICELOGGED_BLOCK_ENTITY.get(), pos, state);
    }
}
