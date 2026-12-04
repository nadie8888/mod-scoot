package com.apexscooters.entity;

import com.apexscooters.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class HyperApexScooterEntity extends BaseScooterEntity {
    public HyperApexScooterEntity(EntityType<?> entityType, Level level) { super(entityType, level); }

    @Override public Item getDropItem() { return ModItems.HYPER_APEX_SCOOTER.get(); }
    @Override public float getMaxSpeed() { return 1.18F; }
    @Override public float getAcceleration() { return 0.115F; }
    @Override public float getTurnSpeed() { return 5.2F; }
    @Override public float getWheelieTorque() { return 4.60F; }
    @Override public float getBalancePointAngle() { return 57.0F; }
    @Override public float getLoopOutAngle() { return 84.0F; }
    @Override public boolean hasWheelieBar() { return false; }
    @Override public float getStepHeightValue() { return 1.30F; }
    @Override public double getDeckStandingHeight() { return 0.38; }
    @Override public float getHandlebarArmPitch() { return -1.02F; }
}
