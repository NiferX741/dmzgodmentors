package com.niferx.dmzgodmentors.entity;

import com.dragonminez.common.init.entities.MastersEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.object.PlayState;

public class MasterGotenKidEntity extends MastersEntity {
    public MasterGotenKidEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.masterName = "goten";
        this.setInvulnerable(true);
        this.setPersistenceRequired();
        this.setCustomName(null);
        this.setCustomNameVisible(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.getPersistentData().getBoolean("dmzgodmentors_clone")) {
            return;
        }
        if (this.hasCustomName() || this.isCustomNameVisible()) {
            this.setCustomName(null);
            this.setCustomNameVisible(false);
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", 0, state -> PlayState.STOP));
    }
}
