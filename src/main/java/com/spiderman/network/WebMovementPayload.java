package com.spiderman.network;

import com.spiderman.SpidermanMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record WebMovementPayload(float forward, float strafe, float yaw) implements CustomPayload {

    public static final Id<WebMovementPayload> ID = new Id<>(SpidermanMod.id("web_movement"));

    public static final PacketCodec<RegistryByteBuf, WebMovementPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, WebMovementPayload::forward,
            PacketCodecs.FLOAT, WebMovementPayload::strafe,
            PacketCodecs.FLOAT, WebMovementPayload::yaw,
            WebMovementPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
