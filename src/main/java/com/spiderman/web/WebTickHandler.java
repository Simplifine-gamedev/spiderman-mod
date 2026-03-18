package com.spiderman.web;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public class WebTickHandler implements ServerTickEvents.EndTick {

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(new WebTickHandler());
    }

    @Override
    public void onEndTick(MinecraftServer server) {
        // Process web physics for all connected players
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            WebManager.getInstance().tick(player);
            // Process wall climbing
            WallClimbManager.getInstance().tickPlayer(player);
        }
    }
}
