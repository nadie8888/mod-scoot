package com.apexscooters.client.model;

import com.apexscooters.entity.BaseScooterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

public abstract class BaseScooterModel<T extends BaseScooterEntity> extends EntityModel<T> {
    protected final ModelPart root;
    protected final ModelPart steering;
    protected final ModelPart frontWheel;
    protected final ModelPart rearWheel;

    public BaseScooterModel(ModelPart root) {
        this.root = root;
        this.steering = root.getChild("steering");
        this.frontWheel = this.steering.getChild("front_wheel");
        this.rearWheel = root.getChild("rear_wheel");
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        // Giramos el manillar + horquilla + rueda delantera juntos
        this.steering.yRot = -entity.getSteerAngle() * ((float) Math.PI / 180F);
        // Rotacion de ruedas al rodar
        float spin = entity.getInterpolatedWheelSpin(0.0F);
        this.frontWheel.xRot = spin;
        this.rearWheel.xRot = spin;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, consumer, packedLight, packedOverlay, color);
    }
}
