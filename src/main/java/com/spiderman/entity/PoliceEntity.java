package com.spiderman.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class PoliceEntity extends PathAwareEntity {
    private NYPDCarEntity carEntity;

    public PoliceEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    public void setCarEntity(NYPDCarEntity car) {
        this.carEntity = car;
    }

    public NYPDCarEntity getCarEntity() {
        return carEntity;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.add(3, new ReturnToCarGoal(this));
        this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.8D));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(6, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, CriminalEntity.class, true));
    }

    static class ReturnToCarGoal extends Goal {
        private final PoliceEntity police;

        public ReturnToCarGoal(PoliceEntity police) {
            this.police = police;
        }

        @Override
        public boolean canStart() {
            // Return to car if: has a car, no target, and car is alive
            return police.carEntity != null &&
                   police.carEntity.isAlive() &&
                   police.getTarget() == null &&
                   police.squaredDistanceTo(police.carEntity) > 4.0;
        }

        @Override
        public void tick() {
            if (police.carEntity == null || !police.carEntity.isAlive()) {
                return;
            }

            double dist = police.squaredDistanceTo(police.carEntity);
            if (dist < 4.0) {
                // Close enough, despawn and get back in car
                police.discard();
            } else {
                // Move towards car
                police.getNavigation().startMovingTo(police.carEntity, 1.0);
            }
        }
    }

    public static DefaultAttributeContainer.Builder createPoliceAttributes() {
        return MobEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3D)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0D)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 35.0D);
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }
}
