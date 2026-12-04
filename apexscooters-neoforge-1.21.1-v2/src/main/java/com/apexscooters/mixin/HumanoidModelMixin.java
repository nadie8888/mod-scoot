package com.apexscooters.mixin;

import com.apexscooters.entity.BaseScooterEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Shadow public ModelPart head;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void apexscooters$animateRider(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (entity.getVehicle() instanceof BaseScooterEntity scooter) {
            float wheelieRatio = Mth.clamp(scooter.getWheeliePitch() / scooter.getBalancePointAngle(), 0.0F, 1.35F);
            float steerRad = scooter.getSteerAngle() * ((float) Math.PI / 180F);
            float speedRatio = Mth.clamp(Math.abs(scooter.getSyncedSpeed()) / scooter.getMaxSpeed(), 0.0F, 1.0F);
            float subtleBounce = Mth.sin(ageInTicks * 0.45F) * 0.03F * speedRatio;

            // 1. Torso de pie: ligeramente inclinado adelante al correr y atras en caballito
            this.body.xRot = (0.12F * speedRatio) - (0.28F * wheelieRatio);
            this.body.zRot = -steerRad * 0.25F;

            // 2. Brazos agarrando el manillar (se ajustan al giro A/D y al caballito)
            float baseArmPitch = scooter.getHandlebarArmPitch() - (0.35F * wheelieRatio) + subtleBounce;
            this.rightArm.xRot = baseArmPitch - (steerRad * 0.45F);
            this.leftArm.xRot = baseArmPitch + (steerRad * 0.45F);
            this.rightArm.yRot = -0.14F + (steerRad * 0.25F);
            this.leftArm.yRot = 0.14F + (steerRad * 0.25F);
            this.rightArm.zRot = 0.08F;
            this.leftArm.zRot = -0.08F;

            // 3. Piernas de pie sobre la plataforma:
            // En conduccion normal: postura deportiva (un pie delante y otro detras).
            // En caballito: pierna derecha atras cargando peso y pierna izquierda elevada para equilibrar!
            this.rightLeg.xRot = 0.16F + (0.38F * wheelieRatio);
            this.leftLeg.xRot = -0.18F - (0.72F * wheelieRatio);
            this.rightLeg.zRot = 0.05F;
            this.leftLeg.zRot = -0.08F - (0.14F * wheelieRatio);
            this.rightLeg.yRot = 0.08F;
            this.leftLeg.yRot = -0.10F;
        }
    }
}
