package com.apexscooters.registry;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.item.ScooterSpawnItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ApexScootersMod.MODID);

    // Piezas de fabricacion
    public static final DeferredItem<Item> URBAN_WHEEL = ITEMS.registerSimpleItem("urban_wheel");
    public static final DeferredItem<Item> OFFROAD_WHEEL = ITEMS.registerSimpleItem("offroad_wheel",
            new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> SPRING_SUSPENSION = ITEMS.registerSimpleItem("spring_suspension");
    public static final DeferredItem<Item> HYDRAULIC_SUSPENSION = ITEMS.registerSimpleItem("hydraulic_suspension",
            new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> ALUMINUM_FRAME = ITEMS.registerSimpleItem("aluminum_frame");
    public static final DeferredItem<Item> BATTERY_36V = ITEMS.registerSimpleItem("battery_36v");
    public static final DeferredItem<Item> BATTERY_52V = ITEMS.registerSimpleItem("battery_52v",
            new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> BATTERY_72V = ITEMS.registerSimpleItem("battery_72v",
            new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> SINE_CONTROLLER = ITEMS.registerSimpleItem("sine_controller",
            new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> MOTOR_350W = ITEMS.registerSimpleItem("motor_350w");
    public static final DeferredItem<Item> MOTOR_800W = ITEMS.registerSimpleItem("motor_800w",
            new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> DUAL_MOTOR_2400W = ITEMS.registerSimpleItem("dual_motor_2400w",
            new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<Item> HYPER_CORE_6000W = ITEMS.registerSimpleItem("hyper_core_6000w",
            new Item.Properties().rarity(Rarity.EPIC));

    // 5 Patinetes electricos
    public static final DeferredItem<Item> URBAN_LITE_SCOOTER = ITEMS.register("urban_lite_scooter",
            () -> new ScooterSpawnItem(ModEntities.URBAN_LITE, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> STREET_PRO_SCOOTER = ITEMS.register("street_pro_scooter",
            () -> new ScooterSpawnItem(ModEntities.STREET_PRO, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> TRAIL_TITAN_SCOOTER = ITEMS.register("trail_titan_scooter",
            () -> new ScooterSpawnItem(ModEntities.TRAIL_TITAN, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> DRIFT_PHANTOM_SCOOTER = ITEMS.register("drift_phantom_scooter",
            () -> new ScooterSpawnItem(ModEntities.DRIFT_PHANTOM, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final DeferredItem<Item> HYPER_APEX_SCOOTER = ITEMS.register("hyper_apex_scooter",
            () -> new ScooterSpawnItem(ModEntities.HYPER_APEX, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
}
