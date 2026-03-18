package com.spiderman.entity;

import com.spiderman.world.gen.CityGridGenerator;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PedestrianEntity extends PathAwareEntity {

    private int wanderCooldown = 0;
    private int skinVariant;

    public PedestrianEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.skinVariant = world.random.nextInt(6); // 6 different pedestrian variants
    }

    public static DefaultAttributeContainer.Builder createPedestrianAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initGoals() {
        // Wander around on sidewalks
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new SidewalkWanderGoal(this, 0.8));
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(3, new LookAroundGoal(this));
    }

    public int getSkinVariant() {
        return skinVariant;
    }

    @Override
    public void tick() {
        super.tick();

        // Keep pedestrians on sidewalks
        if (!this.getWorld().isClient && this.age % 20 == 0) {
            BlockPos pos = this.getBlockPos();
            if (!isOnSidewalk(pos.getX(), pos.getZ())) {
                // Try to move to nearest sidewalk
                BlockPos sidewalkPos = findNearestSidewalk(pos);
                if (sidewalkPos != null) {
                    this.getNavigation().startMovingTo(
                            sidewalkPos.getX() + 0.5,
                            sidewalkPos.getY(),
                            sidewalkPos.getZ() + 0.5,
                            1.0
                    );
                }
            }
        }
    }

    private boolean isOnSidewalk(int x, int z) {
        int avenueOffset = Math.floorMod(x, CityGridGenerator.AVENUE_SPACING);
        int streetOffset = Math.floorMod(z, CityGridGenerator.STREET_SPACING);

        boolean onAvenue = avenueOffset < CityGridGenerator.TOTAL_STREET_WIDTH;
        boolean onStreet = streetOffset < CityGridGenerator.TOTAL_STREET_WIDTH;

        if (onAvenue) {
            // Check if on sidewalk portion of avenue
            boolean onSidewalk = avenueOffset < CityGridGenerator.SIDEWALK_WIDTH ||
                    avenueOffset >= CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH;
            if (onSidewalk) return true;
        }

        if (onStreet) {
            // Check if on sidewalk portion of street
            boolean onSidewalk = streetOffset < CityGridGenerator.SIDEWALK_WIDTH ||
                    streetOffset >= CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH;
            if (onSidewalk) return true;
        }

        return false;
    }

    private BlockPos findNearestSidewalk(BlockPos from) {
        // Search in expanding square
        for (int radius = 1; radius <= 10; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) == radius || Math.abs(dz) == radius) {
                        int x = from.getX() + dx;
                        int z = from.getZ() + dz;
                        if (isOnSidewalk(x, z)) {
                            return new BlockPos(x, CityGridGenerator.GROUND_Y + 1, z);
                        }
                    }
                }
            }
        }
        return null;
    }

    // Custom wandering goal that prefers sidewalks
    private static class SidewalkWanderGoal extends WanderAroundFarGoal {
        private final PedestrianEntity pedestrian;

        public SidewalkWanderGoal(PedestrianEntity entity, double speed) {
            super(entity, speed);
            this.pedestrian = entity;
        }

        @Override
        protected Vec3d getWanderTarget() {
            // Try to find a point on the sidewalk
            for (int i = 0; i < 10; i++) {
                Vec3d target = super.getWanderTarget();
                if (target != null) {
                    int x = (int) target.x;
                    int z = (int) target.z;
                    if (pedestrian.isOnSidewalk(x, z)) {
                        return target;
                    }
                }
            }
            return super.getWanderTarget();
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
