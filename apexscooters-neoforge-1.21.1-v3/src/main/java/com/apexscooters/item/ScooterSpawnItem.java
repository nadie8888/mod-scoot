package com.apexscooters.item;

import com.apexscooters.entity.BaseScooterEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ScooterSpawnItem extends Item {
    private final DeferredHolder<EntityType<?>, ? extends EntityType<? extends BaseScooterEntity>> entityType;

    public ScooterSpawnItem(DeferredHolder<EntityType<?>, ? extends EntityType<? extends BaseScooterEntity>> entityType, Properties properties) {
        super(properties);
        this.entityType = entityType;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            BaseScooterEntity scooter = entityType.get().create(level);
            if (scooter != null) {
                float yaw = context.getPlayer() != null ? context.getPlayer().getYRot() : 0.0F;
                scooter.moveTo(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, yaw, 0.0F);
                level.addFreshEntity(scooter);
                if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
