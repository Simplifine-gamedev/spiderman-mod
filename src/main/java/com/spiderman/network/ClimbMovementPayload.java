package com.spiderman.network;

import com.spiderman.SpidermanMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record ClimbMovementPayload(float forward, float strafe) implements CustomPayload {
    public static final Id<ClimbMovementPayload> ID = new Id<>(SpidermanMod.id("climb_movement"));

    public static final PacketCodec<RegistryByteBuf, ClimbMovementPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.FLOAT, ClimbMovementPayload::forward,
            PacketCodecs.FLOAT, ClimbMovementPayload::strafe,
            ClimbMovementPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
