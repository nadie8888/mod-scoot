package com.apexscooters.entity;

import com.apexscooters.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class UrbanLiteScooterEntity extends BaseScooterEntity {
    public UrbanLiteScooterEntity(EntityType<?> entityType, Level level) { super(entityType, level); }

    @Override public Item getDropItem() { return ModItems.URBAN_LITE_SCOOTER.get(); }
    @Override public float getMaxSpeed() { return 0.42F; }
    @Override public float getAcceleration() { return 0.040F; }
    @Override public float getTurnSpeed() { return 6.2F; }
    @Override public float getWheelieTorque() { return 2.45F; }
    @Override public float getBalancePointAngle() { return 54.0F; }
    @Override public float getLoopOutAngle() { return 82.0F; }
    @Override public boolean hasWheelieBar() { return false; }
    @Override public float getStepHeightValue() { return 0.65F; }
    @Override public double getDeckStandingHeight() { return 0.22; }
    @Override public float getHandlebarArmPitch() { return -0.92F; }
}
