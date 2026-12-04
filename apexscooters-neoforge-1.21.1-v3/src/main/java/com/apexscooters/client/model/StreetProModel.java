package com.apexscooters.client.model;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.StreetProScooterEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class StreetProModel extends BaseScooterModel<StreetProScooterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "street_pro_scooter"), "main");

    public StreetProModel(ModelPart root) { super(root); }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Plataforma deportiva ancha con compartimento de bateria 52V y tiras LED
        root.addOrReplaceChild("deck", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5F, 18.5F, -8.5F, 7.0F, 2.5F, 17.0F), PartPose.ZERO);

        // Cuello reforzado y guardabarros trasero elevado
        root.addOrReplaceChild("neck_fender", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-2.0F, 16.5F, -9.5F, 4.0F, 3.0F, 3.0F)
                .texOffs(14, 20).addBox(-2.0F, 17.2F, 6.5F, 4.0F, 1.5F, 5.0F), PartPose.ZERO);

        // Rueda trasera 10"
        root.addOrReplaceChild("rear_wheel", CubeListBuilder.create()
                .texOffs(38, 0).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, 21.5F, 9.0F));

        // Direccion con horquilla de muelle, pantalla central y faro LED
        PartDefinition steering = root.addOrReplaceChild("steering", CubeListBuilder.create()
                .texOffs(0, 28).addBox(-1.1F, -16.0F, -1.1F, 2.2F, 14.0F, 2.2F) // mastil
                .texOffs(10, 28).addBox(-2.2F, -2.5F, -1.2F, 4.4F, 4.0F, 2.4F)  // horquilla suspension
                .texOffs(0, 46).addBox(-6.5F, -16.5F, -1.0F, 13.0F, 1.5F, 1.5F) // manillar ancho
                .texOffs(26, 28).addBox(-1.5F, -17.3F, -1.5F, 3.0F, 1.2F, 2.0F) // display
                .texOffs(26, 34).addBox(-1.5F, -12.0F, -2.6F, 3.0F, 2.0F, 2.0F), // faro LED
                PartPose.offsetAndRotation(0.0F, 19.5F, -9.0F, -0.18F, 0.0F, 0.0F));

        steering.addOrReplaceChild("front_wheel", CubeListBuilder.create()
                .texOffs(38, 12).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, 2.0F, -0.8F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
