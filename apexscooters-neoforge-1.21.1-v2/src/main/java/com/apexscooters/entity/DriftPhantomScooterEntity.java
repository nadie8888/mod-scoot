package com.apexscooters.entity;

import com.apexscooters.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class DriftPhantomScooterEntity extends BaseScooterEntity {
    public DriftPhantomScooterEntity(EntityType<?> entityType, Level level) { super(entityType, level); }

    @Override public Item getDropItem() { return ModItems.DRIFT_PHANTOM_SCOOTER.get(); }
    @Override public float getMaxSpeed() { return 0.92F; }
    @Override public float getAcceleration() { return 0.088F; }
    @Override public float getTurnSpeed() { return 6.4F; }
    @Override public float getWheelieTorque() { return 3.60F; }
    @Override public float getBalancePointAngle() { return 63.0F; }
    @Override public float getLoopOutAngle() { return 90.0F; }
    @Override public boolean hasWheelieBar() { return true; }
    @Override public float getStepHeightValue() { return 1.05F; }
    @Override public double getDeckStandingHeight() { return 0.25; }
    @Override public float getHandlebarArmPitch() { return -1.08F; }
}
