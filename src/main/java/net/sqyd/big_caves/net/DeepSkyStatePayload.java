package net.sqyd.big_caves.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.sqyd.big_caves.Big_caves;

public record DeepSkyStatePayload(boolean deep) implements CustomPacketPayload {
    public static final Type<DeepSkyStatePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Big_caves.MODID, "deep_sky"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DeepSkyStatePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, DeepSkyStatePayload::deep, DeepSkyStatePayload::new);

    @Override
    public Type<DeepSkyStatePayload> type() {
        return TYPE;
    }
}
