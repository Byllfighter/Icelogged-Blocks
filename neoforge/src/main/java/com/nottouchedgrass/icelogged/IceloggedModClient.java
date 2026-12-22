package com.nottouchedgrass.icelogged;

import com.nottouchedgrass.icelogged.client.CommonClassClient;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public class IceloggedModClient {
    public static void init(IEventBus eventBus) {
        NeoForge.EVENT_BUS.addListener(IceloggedModClient::onTick);
    }

    private static void onTick(ClientTickEvent.Post event) {
        CommonClassClient.onTick(Minecraft.getInstance());
    }
}
