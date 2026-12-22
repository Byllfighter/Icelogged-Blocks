package com.nottouchedgrass.icelogged;

import com.nottouchedgrass.icelogged.client.CommonClassClient;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class IceloggedModClient {
    public static void init(FMLJavaModLoadingContext context) {
        TickEvent.ClientTickEvent.Post.BUS.addListener(IceloggedModClient::onTick);
    }


    private static void onTick(TickEvent.ClientTickEvent.Post event) {
        CommonClassClient.onTick(Minecraft.getInstance());
    }
}
