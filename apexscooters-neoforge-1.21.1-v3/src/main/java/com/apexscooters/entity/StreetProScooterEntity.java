package com.apexscooters.entity;

import com.apexscooters.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class StreetProScooterEntity extends BaseScooterEntity {
    public StreetProScooterEntity(EntityType<?> entityType, Level level) { super(entityType, level); }

    @Override public Item getDropItem() { return ModItems.STREET_PRO_SCOOTER.get(); }
    @Override public float getMaxSpeed() { return 0.62F; }
    @Override public float getAcceleration() { return 0.058F; }
    @Override public float getTurnSpeed() { return 5.6F; }
    @Override public float getWheelieTorque() { return 3.05F; }
    @Override public float getBalancePointAngle() { return 58.0F; }
    @Override public float getLoopOutAngle() { return 85.0F; }
    @Override public boolean hasWheelieBar() { return false; }
    @Override public float getStepHeightValue() { return 1.05F; }
    @Override public double getDeckStandingHeight() { return 0.28; }
    @Override public float getHandlebarArmPitch() { return -0.98F; }
}
