package com.spiderman.network;

import com.spiderman.SpidermanMod;
import com.spiderman.web.WallClimbManager;
import com.spiderman.web.WebConnection;
import com.spiderman.web.WebManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public class ModNetworking {

    public static void registerServer() {
        // Register the payload type for S2C (server to client)
        PayloadTypeRegistry.playS2C().register(WebSyncPayload.ID, WebSyncPayload.CODEC);

        // Register the payload type for C2S (client to server) - web actions
        PayloadTypeRegistry.playC2S().register(WebActionPayload.ID, WebActionPayload.CODEC);

        // Register the payload type for C2S - movement input
        PayloadTypeRegistry.playC2S().register(WebMovementPayload.ID, WebMovementPayload.CODEC);

        // Register the payload type for C2S - climb movement input
        PayloadTypeRegistry.playC2S().register(ClimbMovementPayload.ID, ClimbMovementPayload.CODEC);

        // Handle web action requests from clients
        ServerPlayNetworking.registerGlobalReceiver(WebActionPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                switch (payload.action()) {
                    case "shoot" -> WebManager.getInstance().tryShootWeb(player);
                    case "release" -> WebManager.getInstance().disconnect(player);
                    case "grapple" -> WebManager.getInstance().tryGrapplePull(player);
                    case "zipgun" -> WebManager.getInstance().tryZipGun(player);
                    case "wallzip" -> WebManager.getInstance().tryWallZip(player);
                    case "reel" -> WebManager.getInstance().reelWeb(player);
                }
            });
        });

        // Handle movement input from clients
        ServerPlayNetworking.registerGlobalReceiver(WebMovementPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                WebManager.getInstance().applyMovementInput(player, payload.forward(), payload.strafe(), payload.yaw());
            });
        });

        // Handle climb movement input from clients
        ServerPlayNetworking.registerGlobalReceiver(ClimbMovementPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                WallClimbManager.getInstance().setClimbInput(player, payload.forward(), payload.strafe());
            });
        });

        SpidermanMod.LOGGER.info("Web sync networking registered!");
    }

    public static void syncWebToClients(ServerPlayerEntity player, boolean connected, Vec3d attachPoint) {
        ServerWorld world = player.getServerWorld();

        WebSyncPayload payload = new WebSyncPayload(player.getUuid(), connected, attachPoint);

        // Send to all players in the world (including the player themselves)
        for (ServerPlayerEntity otherPlayer : world.getPlayers()) {
            ServerPlayNetworking.send(otherPlayer, payload);
        }
    }
}
