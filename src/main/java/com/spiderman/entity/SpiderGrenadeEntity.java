package com.spiderman.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public class SpiderGrenadeEntity extends ThrownItemEntity {
    private static final int SPIDER_COUNT = 5;

    public SpiderGrenadeEntity(EntityType<? extends ThrownItemEntity> entityType, World world) {
        super(entityType, world);
    }

    public SpiderGrenadeEntity(World world, LivingEntity owner) {
        super(ModEntities.SPIDER_GRENADE_PROJECTILE, owner, world);
    }

    @Override
    protected Item getDefaultItem() {
        return com.spiderman.item.ModItems.SPIDER_GRENADE;
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);

        if (!this.getWorld().isClient) {
            ServerWorld serverWorld = (ServerWorld) this.getWorld();

            // Spawn explosion particles
            for (int i = 0; i < 20; i++) {
                serverWorld.spawnParticles(
                    ParticleTypes.POOF,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    1,
                    0.5, 0.5, 0.5,
                    0.1
                );
            }

            // Play sound
            this.getWorld().playSound(
                null,
                this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_SPIDER_AMBIENT,
                SoundCategory.NEUTRAL,
                1.0f, 1.2f
            );

            // Spawn 5 spiderlings
            for (int i = 0; i < SPIDER_COUNT; i++) {
                SpiderlingEntity spider = new SpiderlingEntity(ModEntities.SPIDERLING, this.getWorld());

                // Spread them out slightly
                double offsetX = (this.getWorld().random.nextDouble() - 0.5) * 2;
                double offsetZ = (this.getWorld().random.nextDouble() - 0.5) * 2;

                spider.setPosition(
                    this.getX() + offsetX,
                    this.getY(),
                    this.getZ() + offsetZ
                );

                serverWorld.spawnEntity(spider);
            }

            // Remove the grenade projectile
            this.discard();
        }
    }
}
