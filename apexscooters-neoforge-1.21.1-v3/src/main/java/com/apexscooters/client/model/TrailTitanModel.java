package com.apexscooters.client.model;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.TrailTitanScooterEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class TrailTitanModel extends BaseScooterModel<TrailTitanScooterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "trail_titan_scooter"), "main");

    public TrailTitanModel(ModelPart root) { super(root); }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Chasis blindado alto off-road + kicktail trasero inclinado para caballitos
        root.addOrReplaceChild("deck", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, 16.5F, -9.0F, 9.0F, 3.2F, 18.0F), PartPose.ZERO);

        root.addOrReplaceChild("kicktail", CubeListBuilder.create()
                .texOffs(0, 22).addBox(-3.5F, 14.5F, 7.5F, 7.0F, 2.5F, 4.0F),
                PartPose.rotation(0.38F, 0.0F, 0.0F));

        // Basculante trasero y amortiguador
        root.addOrReplaceChild("rear_swingarm", CubeListBuilder.create()
                .texOffs(22, 22).addBox(-3.2F, 18.5F, 7.0F, 6.4F, 2.5F, 5.0F), PartPose.ZERO);

        // Rueda trasera ancha off-road de tacos
        root.addOrReplaceChild("rear_wheel", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-2.2F, -3.2F, -3.2F, 4.4F, 6.4F, 6.4F),
                PartPose.offset(0.0F, 20.8F, 10.5F));

        // Doble horquilla delantera estilo motocross + doble foco
        PartDefinition steering = root.addOrReplaceChild("steering", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-2.6F, -17.0F, -1.2F, 1.6F, 19.5F, 2.0F) // barra izquierda
                .texOffs(8, 30).addBox(1.0F, -17.0F, -1.2F, 1.6F, 19.5F, 2.0F)   // barra derecha
                .texOffs(16, 30).addBox(-3.0F, -6.0F, -1.6F, 6.0F, 2.0F, 2.8F)   // puente horquilla
                .texOffs(0, 52).addBox(-7.5F, -17.5F, -1.2F, 15.0F, 1.8F, 1.8F)  // manillar motocross
                .texOffs(18, 36).addBox(-3.0F, -12.0F, -3.0F, 2.2F, 2.2F, 2.2F)  // foco izq
                .texOffs(28, 36).addBox(0.8F, -12.0F, -3.0F, 2.2F, 2.2F, 2.2F),  // foco der
                PartPose.offsetAndRotation(0.0F, 18.0F, -10.0F, -0.22F, 0.0F, 0.0F));

        steering.addOrReplaceChild("front_wheel", CubeListBuilder.create()
                .texOffs(38, 14).addBox(-2.2F, -3.2F, -3.2F, 4.4F, 6.4F, 6.4F),
                PartPose.offset(0.0F, 2.8F, -0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
