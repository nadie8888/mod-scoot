package com.apexscooters.network;

import com.apexscooters.ApexScootersMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DismountScooterPayload() implements CustomPacketPayload {
    public static final Type<DismountScooterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "dismount_scooter"));

    public static final StreamCodec<ByteBuf, DismountScooterPayload> STREAM_CODEC =
            StreamCodec.unit(new DismountScooterPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
