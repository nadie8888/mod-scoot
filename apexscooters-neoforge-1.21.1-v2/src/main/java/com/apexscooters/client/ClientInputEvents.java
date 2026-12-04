package com.apexscooters.client;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.BaseScooterEntity;
import com.apexscooters.network.CycleRideModePayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ApexScootersMod.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ClientInputEvents {

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getVehicle() instanceof BaseScooterEntity) {
            while (ClientSetup.CYCLE_MODE_KEY.consumeClick()) {
                PacketDistributor.sendToServer(new CycleRideModePayload());
            }
        }
    }
}
