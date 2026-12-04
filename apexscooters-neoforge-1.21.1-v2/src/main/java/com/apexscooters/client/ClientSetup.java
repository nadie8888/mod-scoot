package com.apexscooters.client;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.client.model.*;
import com.apexscooters.client.renderer.ScooterRenderer;
import com.apexscooters.registry.ModEntities;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = ApexScootersMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    public static final KeyMapping CYCLE_MODE_KEY = new KeyMapping(
            "key.apexscooters.cycle_mode",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "key.categories.apexscooters"
    );

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(CYCLE_MODE_KEY);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "scooter_hud"),
                ScooterHudOverlay::render
        );
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(UrbanLiteModel.LAYER_LOCATION, UrbanLiteModel::createBodyLayer);
        event.registerLayerDefinition(StreetProModel.LAYER_LOCATION, StreetProModel::createBodyLayer);
        event.registerLayerDefinition(TrailTitanModel.LAYER_LOCATION, TrailTitanModel::createBodyLayer);
        event.registerLayerDefinition(DriftPhantomModel.LAYER_LOCATION, DriftPhantomModel::createBodyLayer);
        event.registerLayerDefinition(HyperApexModel.LAYER_LOCATION, HyperApexModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.URBAN_LITE.get(),
                ctx -> new ScooterRenderer<>(ctx, new UrbanLiteModel(ctx.bakeLayer(UrbanLiteModel.LAYER_LOCATION)),
                        ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "textures/entity/urban_lite_scooter.png")));

        event.registerEntityRenderer(ModEntities.STREET_PRO.get(),
                ctx -> new ScooterRenderer<>(ctx, new StreetProModel(ctx.bakeLayer(StreetProModel.LAYER_LOCATION)),
                        ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "textures/entity/street_pro_scooter.png")));

        event.registerEntityRenderer(ModEntities.TRAIL_TITAN.get(),
                ctx -> new ScooterRenderer<>(ctx, new TrailTitanModel(ctx.bakeLayer(TrailTitanModel.LAYER_LOCATION)),
                        ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "textures/entity/trail_titan_scooter.png")));

        event.registerEntityRenderer(ModEntities.DRIFT_PHANTOM.get(),
                ctx -> new ScooterRenderer<>(ctx, new DriftPhantomModel(ctx.bakeLayer(DriftPhantomModel.LAYER_LOCATION)),
                        ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "textures/entity/drift_phantom_scooter.png")));

        event.registerEntityRenderer(ModEntities.HYPER_APEX.get(),
                ctx -> new ScooterRenderer<>(ctx, new HyperApexModel(ctx.bakeLayer(HyperApexModel.LAYER_LOCATION)),
                        ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "textures/entity/hyper_apex_scooter.png")));
    }
}
