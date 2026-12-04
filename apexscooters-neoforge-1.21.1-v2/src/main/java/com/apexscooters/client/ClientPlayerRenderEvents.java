package com.apexscooters.client;

import com.apexscooters.ApexScootersMod;
import com.apexscooters.entity.BaseScooterEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

@EventBusSubscriber(modid = ApexScootersMod.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ClientPlayerRenderEvents {
    private static boolean pushedTransform = false;

    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (player.getVehicle() instanceof BaseScooterEntity scooter) {
            PoseStack poseStack = event.getPoseStack();
            float pt = event.getPartialTick();
            float wheeliePitch = scooter.getInterpolatedWheeliePitch(pt);
            float steerAngle = scooter.getInterpolatedSteerAngle(pt);
            float scooterYaw = Mth.rotLerp(pt, scooter.yRotO, scooter.getYRot());

            poseStack.pushPose();
            pushedTransform = true;

            // Rota el cuerpo del piloto siguiendo el caballito y la inclinacion en curvas
            poseStack.mulPose(Axis.YP.rotationDegrees(-scooterYaw));
            poseStack.mulPose(Axis.XP.rotationDegrees(-wheeliePitch * 0.65F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(steerAngle * 0.28F));
            poseStack.mulPose(Axis.YP.rotationDegrees(scooterYaw));
        }
    }

    @SubscribeEvent
    public static void onRenderPlayerPost(RenderPlayerEvent.Post event) {
        if (pushedTransform) {
            event.getPoseStack().popPose();
            pushedTransform = false;
        }
    }
}
