package net.wendy.wendylapidary.network;

import net.wendy.wendylapidary.WendyLapidaryMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;


public record OpenLoadoutPayload() implements CustomPacketPayload {

    public static final Type<OpenLoadoutPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(WendyLapidaryMod.MODID, "open_loadout"));

    public static final StreamCodec<ByteBuf, OpenLoadoutPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenLoadoutPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
