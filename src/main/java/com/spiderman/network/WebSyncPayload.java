package com.spiderman.network;

import com.spiderman.SpidermanMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.Vec3d;

import java.util.UUID;

public record WebSyncPayload(
        UUID playerId,
        boolean connected,
        double attachX,
        double attachY,
        double attachZ
) implements CustomPayload {

    public static final Id<WebSyncPayload> ID = new Id<>(SpidermanMod.id("web_sync"));

    public static final PacketCodec<RegistryByteBuf, WebSyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING.xmap(UUID::fromString, UUID::toString), WebSyncPayload::playerId,
            PacketCodecs.BOOL, WebSyncPayload::connected,
            PacketCodecs.DOUBLE, WebSyncPayload::attachX,
            PacketCodecs.DOUBLE, WebSyncPayload::attachY,
            PacketCodecs.DOUBLE, WebSyncPayload::attachZ,
            WebSyncPayload::new
    );

    public WebSyncPayload(UUID playerId, boolean connected, Vec3d attachPoint) {
        this(playerId, connected,
                attachPoint != null ? attachPoint.x : 0,
                attachPoint != null ? attachPoint.y : 0,
                attachPoint != null ? attachPoint.z : 0);
    }

    public Vec3d getAttachPoint() {
        return new Vec3d(attachX, attachY, attachZ);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
