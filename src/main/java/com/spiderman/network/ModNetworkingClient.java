package com.spiderman.network;

import com.spiderman.SpidermanMod;
import com.spiderman.web.WebManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ModNetworkingClient {

    public static void registerClient() {
        // Handle incoming web sync packets
        ClientPlayNetworking.registerGlobalReceiver(WebSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                WebManager.getInstance().setConnectionFromSync(
                        payload.playerId(),
                        payload.connected(),
                        payload.connected() ? payload.getAttachPoint() : null
                );
            });
        });

        SpidermanMod.LOGGER.info("Client web sync networking registered!");
    }
}
