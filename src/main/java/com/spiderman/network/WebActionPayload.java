package com.spiderman.network;

import com.spiderman.SpidermanMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record WebActionPayload(String action) implements CustomPayload {

    public static final Id<WebActionPayload> ID = new Id<>(SpidermanMod.id("web_action"));

    public static final PacketCodec<RegistryByteBuf, WebActionPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, WebActionPayload::action,
            WebActionPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
