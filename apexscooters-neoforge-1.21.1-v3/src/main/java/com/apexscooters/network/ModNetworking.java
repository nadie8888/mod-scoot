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
        registrar.playToServer(
                ScooterControlPayload.TYPE,
                ScooterControlPayload.STREAM_CODEC,
                ModNetworking::handleScooterControl
        );
        registrar.playToServer(
                DismountScooterPayload.TYPE,
                DismountScooterPayload.STREAM_CODEC,
                ModNetworking::handleDismountScooter
        );
    }

    public static void handleCycleRideMode(final CycleRideModePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof BaseScooterEntity scooter) {
                scooter.cycleRideMode();
            }
        });
    }

    public static void handleScooterControl(final ScooterControlPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof BaseScooterEntity scooter && scooter.getId() == payload.entityId()) {
                scooter.applyClientSync(
                        payload.wheeliePitch(),
                        payload.steerAngle(),
                        payload.speed(),
                        payload.holdingForward(),
                        payload.triggerLoopOut(),
                        context.player()
                );
            }
        });
    }

    public static void handleDismountScooter(final DismountScooterPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().getVehicle() instanceof BaseScooterEntity scooter) {
                scooter.forceDismount(context.player());
            }
        });
    }
}
