package com.apexscooters.network;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.BaseScooterEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ApexScootersMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    @SubscribeEvent
    public static void registerPayloads(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                CycleRideModePayload.TYPE,
                CycleRideModePayload.STREAM_CODEC,
                ModNetworking::handleCycleRideMode
        );
    }

    public static void handleCycleRideMode(final CycleRideModePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof BaseScooterEntity scooter) {
                scooter.cycleRideMode();
            }
        });
    }
}
