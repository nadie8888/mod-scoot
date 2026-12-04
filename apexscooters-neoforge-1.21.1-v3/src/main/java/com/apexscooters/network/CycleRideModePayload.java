package com.apexscooters.network;

import com.apexscooters.ApexScootersMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CycleRideModePayload() implements CustomPacketPayload {
    public static final Type<CycleRideModePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "cycle_ride_mode"));

    public static final StreamCodec<ByteBuf, CycleRideModePayload> STREAM_CODEC =
            StreamCodec.unit(new CycleRideModePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
