package com.spiderman.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * Small spider spawned by spider grenade.
 * Short-lived but aggressive.
 */
public class SpiderlingEntity extends HostileEntity {
    private int lifeTicks = 0;
    private static final int MAX_LIFE_TICKS = 200; // 10 seconds max life

    public SpiderlingEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSpiderlingAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 6.0) // Low health
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.4) // Fast
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0) // Decent damage
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
    }

    @Override
    protected void initGoals() {
        // Attack any living entity except players (friendly to player who threw grenade)
        this.goalSelector.add(1, new MeleeAttackGoal(this, 1.2, false));
        this.goalSelector.add(2, new WanderAroundFarGoal(this, 1.0));
        this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(4, new LookAroundGoal(this));

        // Target hostile mobs, not players
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, HostileEntity.class, true,
            entity -> !(entity instanceof SpiderlingEntity)));
    }

    @Override
    public void tick() {
        super.tick();

        lifeTicks++;

        // Die after max life ticks
        if (lifeTicks >= MAX_LIFE_TICKS) {
            this.discard();
        }

        // Random chance to die early (weak creatures)
        if (lifeTicks > 100 && this.random.nextInt(100) < 2) {
            this.discard();
        }
    }

    @Override
    public boolean cannotDespawn() {
        return false; // Can despawn
    }

    @Override
    public boolean isPersistent() {
        return false;
    }
}
