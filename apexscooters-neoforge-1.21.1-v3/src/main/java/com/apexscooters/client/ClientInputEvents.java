package com.apexscooters.client;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.BaseScooterEntity;
import com.apexscooters.network.CycleRideModePayload;
import com.apexscooters.network.DismountScooterPayload;
import com.apexscooters.network.ScooterControlPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ApexScootersMod.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ClientInputEvents {
    private static int shiftAloneTicks = 0;
    private static boolean shiftStartedClean = false;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof BaseScooterEntity scooter) {
            boolean inMenu = mc.screen != null;
            boolean forward = !inMenu && mc.options.keyUp.isDown();
            boolean brake = !inMenu && mc.options.keyDown.isDown();
            boolean left = !inMenu && mc.options.keyLeft.isDown();
            boolean right = !inMenu && mc.options.keyRight.isDown();
            boolean shift = !inMenu && mc.options.keyShift.isDown();

            scooter.setClientInputs(forward, brake, left, right, shift);

            // Logica inteligente para Shift:
            // - Shift + W: hace caballito (NO te baja).
            // - Shift solo (toque rapido o mantener 0.2s sin W): te baja SIEMPRE al instante.
            if (shift && !forward) {
                if (shiftAloneTicks == 0) {
                    shiftStartedClean = true;
                }
                shiftAloneTicks++;
                if (shiftAloneTicks >= 4) {
                    requestDismount(scooter);
                    return;
                }
            } else if (!shift && shiftStartedClean) {
                requestDismount(scooter);
                return;
            } else {
                shiftAloneTicks = 0;
                shiftStartedClean = false;
            }

            while (ClientSetup.CYCLE_MODE_KEY.consumeClick()) {
                PacketDistributor.sendToServer(new CycleRideModePayload());
            }

            boolean loopOut = scooter.consumePendingLoopOut();
            PacketDistributor.sendToServer(new ScooterControlPayload(
                    scooter.getId(),
                    scooter.getWheeliePitch(),
                    scooter.getSteerAngle(),
                    scooter.getSyncedSpeed(),
                    forward,
                    loopOut
            ));
        } else {
            shiftAloneTicks = 0;
            shiftStartedClean = false;
        }
    }

    private static void requestDismount(BaseScooterEntity scooter) {
        shiftAloneTicks = 0;
        shiftStartedClean = false;
        scooter.clearClientInputs();
        PacketDistributor.sendToServer(new DismountScooterPayload());
    }
}
