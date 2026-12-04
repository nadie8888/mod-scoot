package com.apexscooters.client.renderer;

import com.apexscooters.client.model.BaseScooterModel;
import com.apexscooters.entity.BaseScooterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ScooterRenderer<T extends BaseScooterEntity> extends EntityRenderer<T> {
    private final BaseScooterModel<T> model;
    private final ResourceLocation texture;

    public ScooterRenderer(EntityRendererProvider.Context context, BaseScooterModel<T> model, ResourceLocation texture) {
        super(context);
        this.model = model;
        this.texture = texture;
        this.shadowRadius = 0.55F;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 1.5F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        // Inclinacion lateral suave en curvas
        float steer = entity.getInterpolatedSteerAngle(partialTick);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-steer * 0.25F));

        // Pivote del caballito exactamente sobre el eje de la rueda trasera (y=1.35, z=+0.55)
        float wheeliePitch = entity.getInterpolatedWheeliePitch(partialTick);
        if (wheeliePitch > 0.01F) {
            poseStack.translate(0.0F, 1.35F, 0.55F);
            poseStack.mulPose(Axis.XP.rotationDegrees(-wheeliePitch));
            poseStack.translate(0.0F, -1.35F, -0.55F);
        }

        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTick, 0.0F, 0.0F);
        VertexConsumer consumer = buffer.getBuffer(this.model.renderType(this.texture));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }
}
