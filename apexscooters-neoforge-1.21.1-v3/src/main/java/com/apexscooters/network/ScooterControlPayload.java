package com.apexscooters.network;

import com.apexscooters.ApexScootersMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ScooterControlPayload(
        int entityId,
        float wheeliePitch,
        float steerAngle,
        float speed,
        boolean holdingForward,
        boolean triggerLoopOut
) implements CustomPacketPayload {
    public static final Type<ScooterControlPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "scooter_control"));

    public static final StreamCodec<ByteBuf, ScooterControlPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ScooterControlPayload decode(ByteBuf buf) {
            return new ScooterControlPayload(
                    buf.readInt(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readFloat(),
                    buf.readBoolean(),
                    buf.readBoolean()
            );
        }

        @Override
        public void encode(ByteBuf buf, ScooterControlPayload value) {
            buf.writeInt(value.entityId());
            buf.writeFloat(value.wheeliePitch());
            buf.writeFloat(value.steerAngle());
            buf.writeFloat(value.speed());
            buf.writeBoolean(value.holdingForward());
            buf.writeBoolean(value.triggerLoopOut());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
