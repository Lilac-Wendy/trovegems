package net.wendy.trovegems.network;

import net.wendy.trovegems.TroveGemsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;


public record OpenLoadoutPayload() implements CustomPacketPayload {

    public static final Type<OpenLoadoutPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(TroveGemsMod.MODID, "open_loadout"));

    public static final StreamCodec<ByteBuf, OpenLoadoutPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenLoadoutPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
