package com.apexscooters.client.model;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.DriftPhantomScooterEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;

public class DriftPhantomModel extends BaseScooterModel<DriftPhantomScooterEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(ApexScootersMod.MODID, "drift_phantom_scooter"), "main");

    public DriftPhantomModel(ModelPart root) { super(root); }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Plataforma stunt baja y larga con luces neon
        root.addOrReplaceChild("deck", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, 19.2F, -10.5F, 8.0F, 2.2F, 20.0F), PartPose.ZERO);

        // Barra Wheelie Bar / Stunt Scrape trasera
        root.addOrReplaceChild("wheelie_bar", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-3.2F, 18.8F, 9.5F, 1.2F, 1.2F, 5.5F)
                .texOffs(14, 24).addBox(2.0F, 18.8F, 9.5F, 1.2F, 1.2F, 5.5F)
                .texOffs(0, 32).addBox(-3.5F, 18.5F, 14.2F, 7.0F, 1.8F, 1.5F), PartPose.ZERO);

        // Rueda trasera Fat Tire extra ancha
        root.addOrReplaceChild("rear_wheel", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-3.0F, -2.8F, -2.8F, 6.0F, 5.6F, 5.6F),
                PartPose.offset(0.0F, 21.2F, 10.5F));

        // Manillar BMX reforzado con barra transversal
        PartDefinition steering = root.addOrReplaceChild("steering", CubeListBuilder.create()
                .texOffs(0, 36).addBox(-1.2F, -15.0F, -1.2F, 2.4F, 15.0F, 2.4F)
                .texOffs(0, 54).addBox(-7.5F, -18.5F, -1.0F, 15.0F, 1.5F, 1.5F) // barra superior BMX
                .texOffs(12, 36).addBox(-5.0F, -15.8F, -1.0F, 10.0F, 1.2F, 1.2F) // barra media BMX
                .texOffs(12, 40).addBox(-5.2F, -18.2F, -1.0F, 1.2F, 3.2F, 1.2F)
                .texOffs(18, 40).addBox(4.0F, -18.2F, -1.0F, 1.2F, 3.2F, 1.2F),
                PartPose.offsetAndRotation(0.0F, 20.0F, -10.5F, -0.24F, 0.0F, 0.0F));

        steering.addOrReplaceChild("front_wheel", CubeListBuilder.create()
                .texOffs(36, 14).addBox(-2.0F, -2.6F, -2.6F, 4.0F, 5.2F, 5.2F),
                PartPose.offset(0.0F, 1.5F, -0.6F));

        return LayerDefinition.create(mesh, 64, 64);
    }
}
