package com.apexscooters.entity;

import com.apexscooters.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class TrailTitanScooterEntity extends BaseScooterEntity {
    public TrailTitanScooterEntity(EntityType<?> entityType, Level level) { super(entityType, level); }

    @Override public Item getDropItem() { return ModItems.TRAIL_TITAN_SCOOTER.get(); }
    @Override public float getMaxSpeed() { return 0.84F; }
    @Override public float getAcceleration() { return 0.082F; }
    @Override public float getTurnSpeed() { return 4.9F; }
    @Override public float getWheelieTorque() { return 3.85F; }
    @Override public float getBalancePointAngle() { return 60.0F; }
    @Override public float getLoopOutAngle() { return 86.0F; }
    @Override public boolean hasWheelieBar() { return false; }
    @Override public float getStepHeightValue() { return 1.25F; }
    @Override public double getDeckStandingHeight() { return 0.36; }
    @Override public float getHandlebarArmPitch() { return -1.04F; }
}
