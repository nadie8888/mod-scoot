package com.apexscooters.client.model;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.HyperApexScooterEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class HyperApexModel extends BaseScooterModel<HyperApexScooterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "hyper_apex_scooter"), "main");

    public HyperApexModel(ModelPart root) { super(root); }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Plataforma hyper-frame con nucleo de energia 6000W
        root.addOrReplaceChild("deck", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.8F, 16.0F, -10.0F, 9.6F, 3.5F, 20.0F), PartPose.ZERO);

        // Aleron trasero aerodinamico
        root.addOrReplaceChild("rear_wing", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-5.5F, 12.2F, 9.0F, 11.0F, 1.4F, 3.5F)
                .texOffs(0, 30).addBox(-4.0F, 13.5F, 9.5F, 1.2F, 3.0F, 2.0F)
                .texOffs(8, 30).addBox(2.8F, 13.5F, 9.5F, 1.2F, 3.0F, 2.0F), PartPose.ZERO);

        // Barras laterales exoesqueleto
        root.addOrReplaceChild("exo_rails", CubeListBuilder.create()
                .texOffs(16, 30).addBox(-5.4F, 15.0F, -8.5F, 1.0F, 1.5F, 16.0F)
                .texOffs(16, 30).addBox(4.4F, 15.0F, -8.5F, 1.0F, 1.5F, 16.0F), PartPose.ZERO);

        // Rueda trasera hyper racing
        root.addOrReplaceChild("rear_wheel", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-2.6F, -3.5F, -3.5F, 5.2F, 7.0F, 7.0F),
                PartPose.offset(0.0F, 20.5F, 11.2F));

        // Direccion invertida doble con cupula frontal laser
        PartDefinition steering = root.addOrReplaceChild("steering", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-2.8F, -17.5F, -1.5F, 1.8F, 20.5F, 2.4F)
                .texOffs(10, 36).addBox(1.0F, -17.5F, -1.5F, 1.8F, 20.5F, 2.4F)
                .texOffs(20, 36).addBox(-3.2F, -14.0F, -3.2F, 6.4F, 4.5F, 2.6F)  // carenado laser frontal
                .texOffs(0, 58).addBox(-8.0F, -18.0F, -1.2F, 16.0F, 1.8F, 1.8F), // manillar racing ancho
                PartPose.offsetAndRotation(0.0F, 17.5F, -10.8F, -0.25F, 0.0F, 0.0F));

        steering.addOrReplaceChild("front_wheel", CubeListBuilder.create()
                .texOffs(36, 16).addBox(-2.4F, -3.4F, -3.4F, 4.8F, 6.8F, 6.8F),
                PartPose.offset(0.0F, 3.0F, -0.6F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
