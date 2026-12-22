package com.nottouchedgrass.icelogged.helper.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

public interface UniversalRegistryObject<R, T extends R> {

    Registry<R> registry();
    Supplier<T> supplier();
    Object loaderSpecific();
    Holder<T> holder();

    ResourceKey<T> key();
    Identifier id();

    default T get() {
        return this.supplier().get();
    }
}
