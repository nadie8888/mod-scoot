package com.apexscooters.event;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.BaseScooterEntity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

@EventBusSubscriber(modid = ApexScootersMod.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ScooterEvents {

    @SubscribeEvent
    public static void onEntityDismount(EntityMountEvent event) {
        if (event.isDismounting()
                && event.getEntityBeingMounted() instanceof BaseScooterEntity scooter
                && event.getEntityMounting() instanceof LivingEntity rider) {
            // Impide que pulsar Shift+W para empezar o mantener el caballito desmonte al jugador
            if (scooter.shouldBlockShiftDismount(rider)) {
                event.setCanceled(true);
            }
        }
    }
}
