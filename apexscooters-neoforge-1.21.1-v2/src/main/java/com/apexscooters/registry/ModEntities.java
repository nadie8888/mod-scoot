package com.apexscooters.registry;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ApexScootersMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<UrbanLiteScooterEntity>> URBAN_LITE =
            ENTITY_TYPES.register("urban_lite_scooter",
                    () -> EntityType.Builder.of(UrbanLiteScooterEntity::new, MobCategory.MISC)
                            .sized(0.7F, 1.1F)
                            .clientTrackingRange(10)
                            .build("urban_lite_scooter"));

    public static final DeferredHolder<EntityType<?>, EntityType<StreetProScooterEntity>> STREET_PRO =
            ENTITY_TYPES.register("street_pro_scooter",
                    () -> EntityType.Builder.of(StreetProScooterEntity::new, MobCategory.MISC)
                            .sized(0.8F, 1.2F)
                            .clientTrackingRange(10)
                            .build("street_pro_scooter"));

    public static final DeferredHolder<EntityType<?>, EntityType<TrailTitanScooterEntity>> TRAIL_TITAN =
            ENTITY_TYPES.register("trail_titan_scooter",
                    () -> EntityType.Builder.of(TrailTitanScooterEntity::new, MobCategory.MISC)
                            .sized(0.95F, 1.35F)
                            .clientTrackingRange(10)
                            .build("trail_titan_scooter"));

    public static final DeferredHolder<EntityType<?>, EntityType<DriftPhantomScooterEntity>> DRIFT_PHANTOM =
            ENTITY_TYPES.register("drift_phantom_scooter",
                    () -> EntityType.Builder.of(DriftPhantomScooterEntity::new, MobCategory.MISC)
                            .sized(0.9F, 1.25F)
                            .clientTrackingRange(10)
                            .build("drift_phantom_scooter"));

    public static final DeferredHolder<EntityType<?>, EntityType<HyperApexScooterEntity>> HYPER_APEX =
            ENTITY_TYPES.register("hyper_apex_scooter",
                    () -> EntityType.Builder.of(HyperApexScooterEntity::new, MobCategory.MISC)
                            .sized(1.0F, 1.4F)
                            .clientTrackingRange(12)
                            .build("hyper_apex_scooter"));
}
