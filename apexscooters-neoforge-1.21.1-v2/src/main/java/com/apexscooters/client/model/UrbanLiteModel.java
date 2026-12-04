package com.apexscooters.client.model;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.UrbanLiteScooterEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class UrbanLiteModel extends BaseScooterModel<UrbanLiteScooterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "urban_lite_scooter"), "main");

    public UrbanLiteModel(ModelPart root) { super(root); }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Plataforma estrecha y ligera
        root.addOrReplaceChild("deck", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, 20.0F, -7.5F, 5.0F, 1.5F, 15.0F), PartPose.ZERO);

        // Guardabarros trasero fino
        root.addOrReplaceChild("rear_fender", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-1.5F, 19.0F, 6.0F, 3.0F, 1.0F, 4.0F), PartPose.ZERO);

        // Rueda trasera pequena (8.5")
        root.addOrReplaceChild("rear_wheel", CubeListBuilder.create()
                .texOffs(34, 0).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 22.0F, 8.0F));

        // Conjunto de direccion delantero
        PartDefinition steering = root.addOrReplaceChild("steering", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-0.8F, -15.5F, -0.8F, 1.6F, 15.5F, 1.6F) // mastil fino
                .texOffs(8, 24).addBox(-5.0F, -15.8F, -1.0F, 10.0F, 1.2F, 1.2F) // manillar estrecho
                .texOffs(8, 28).addBox(-1.0F, -14.2F, -1.6F, 2.0F, 1.2F, 1.2F), // faro mini
                PartPose.offsetAndRotation(0.0F, 20.5F, -8.0F, -0.14F, 0.0F, 0.0F));

        steering.addOrReplaceChild("front_wheel", CubeListBuilder.create()
                .texOffs(34, 10).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 1.5F, -0.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
