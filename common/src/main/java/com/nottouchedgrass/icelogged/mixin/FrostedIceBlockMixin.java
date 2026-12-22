package com.nottouchedgrass.icelogged.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.nottouchedgrass.icelogged.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FrostedIceBlock.class)
public class FrostedIceBlockMixin {
    @WrapOperation(
            method = "neighborChanged",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"
            )
    )
    private boolean neighborChanged(BlockState instance, Object o, Operation<Boolean> original) {
        if (original.call(instance, o)) {
            return true;
        }
        return instance.is(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MODID, "frosted")));
    }

    @WrapOperation(
            method = "fewerNeigboursThan",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"
            )
    )
    private boolean fewerNeigboursThan(BlockState instance, Object o, Operation<Boolean> original) {
        if (original.call(instance, o)) {
            return true;
        }
        return instance.is(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MODID, "frosted")));
    }
}
