package com.apexscooters;

import com.apexscooters.registry.ModEntities;
import com.apexscooters.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(ApexScootersMod.MODID)
public class ApexScootersMod {
    public static final String MODID = "apexscooters";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SCOOTERS_TAB = CREATIVE_MODE_TABS.register("scooters_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.apexscooters"))
                    .icon(() -> new ItemStack(ModItems.STREET_PRO_SCOOTER.get()))
                    .displayItems((parameters, output) -> {
                        // Piezas
                        output.accept(ModItems.URBAN_WHEEL.get());
                        output.accept(ModItems.OFFROAD_WHEEL.get());
                        output.accept(ModItems.SPRING_SUSPENSION.get());
                        output.accept(ModItems.HYDRAULIC_SUSPENSION.get());
                        output.accept(ModItems.ALUMINUM_FRAME.get());
                        output.accept(ModItems.BATTERY_36V.get());
                        output.accept(ModItems.BATTERY_52V.get());
                        output.accept(ModItems.BATTERY_72V.get());
                        output.accept(ModItems.SINE_CONTROLLER.get());
                        output.accept(ModItems.MOTOR_350W.get());
                        output.accept(ModItems.MOTOR_800W.get());
                        output.accept(ModItems.DUAL_MOTOR_2400W.get());
                        output.accept(ModItems.HYPER_CORE_6000W.get());
                        // Patinetes
                        output.accept(ModItems.URBAN_LITE_SCOOTER.get());
                        output.accept(ModItems.STREET_PRO_SCOOTER.get());
                        output.accept(ModItems.TRAIL_TITAN_SCOOTER.get());
                        output.accept(ModItems.DRIFT_PHANTOM_SCOOTER.get());
                        output.accept(ModItems.HYPER_APEX_SCOOTER.get());
                    }).build());

    public ApexScootersMod(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
