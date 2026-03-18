package com.spiderman.entity;

import com.spiderman.world.gen.CityGridGenerator;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class NYPDCarEntity extends PathAwareEntity {
    private int sirenTick = 0;
    private boolean sirenRed = true; // Alternates for flashing effect
    private Vec3d targetPos;
    private int stuckTicks = 0;
    private Vec3d lastPos;
    private boolean isWrecked = false;
    private int wreckTicks = 0;
    private boolean isDeploying = false;
    private int deploymentCooldown = 0;
    private boolean sirenActive = true;  // Siren on by default

    public NYPDCarEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setNoGravity(false);
    }

    public boolean isWrecked() {
        return isWrecked;
    }

    public static DefaultAttributeContainer.Builder createCarAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.4)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new RespondToCrimeGoal(this));
        this.goalSelector.add(1, new DriveOnStreetGoal(this));
    }

    public boolean isSirenRed() {
        return sirenRed;
    }

    private void pickNewTarget() {
        // Find a point on the nearest street
        int x = this.getBlockX();
        int z = this.getBlockZ();

        // Check which direction the street goes
        int avenueOffset = Math.floorMod(x, CityGridGenerator.AVENUE_SPACING);
        int streetOffset = Math.floorMod(z, CityGridGenerator.STREET_SPACING);

        boolean onAvenue = avenueOffset < CityGridGenerator.TOTAL_STREET_WIDTH;
        boolean onStreet = streetOffset < CityGridGenerator.TOTAL_STREET_WIDTH;

        if (onAvenue) {
            // Drive north or south
            int dir = this.random.nextBoolean() ? 1 : -1;
            targetPos = new Vec3d(x, CityGridGenerator.GROUND_Y + 1, z + dir * 50);
        } else if (onStreet) {
            // Drive east or west
            int dir = this.random.nextBoolean() ? 1 : -1;
            targetPos = new Vec3d(x + dir * 50, CityGridGenerator.GROUND_Y + 1, z);
        } else {
            // Not on a street, find nearest one
            int nearestAvenueX = (x / CityGridGenerator.AVENUE_SPACING) * CityGridGenerator.AVENUE_SPACING
                                 + CityGridGenerator.TOTAL_STREET_WIDTH / 2;
            targetPos = new Vec3d(nearestAvenueX, CityGridGenerator.GROUND_Y + 1, z);
        }
    }

    // Goal for responding to criminals
    static class RespondToCrimeGoal extends Goal {
        private final NYPDCarEntity car;
        private CriminalEntity targetCriminal;

        public RespondToCrimeGoal(NYPDCarEntity car) {
            this.car = car;
        }

        @Override
        public boolean canStart() {
            if (car.isWrecked || car.isDeploying || car.deploymentCooldown > 0) {
                return false;
            }

            // Look for criminals within 30 blocks
            targetCriminal = car.getWorld().getClosestEntity(
                CriminalEntity.class,
                net.minecraft.entity.ai.TargetPredicate.createAttackable().setBaseMaxDistance(30.0),
                car,
                car.getX(), car.getY(), car.getZ(),
                car.getBoundingBox().expand(30.0)
            );

            return targetCriminal != null && targetCriminal.isAlive();
        }

        @Override
        public boolean shouldContinue() {
            return canStart() && !car.isDeploying;
        }

        @Override
        public void tick() {
            if (targetCriminal == null || !targetCriminal.isAlive()) {
                return;
            }

            // Move towards criminal
            Vec3d criminalPos = targetCriminal.getPos();
            Vec3d diff = criminalPos.subtract(car.getPos());
            double dist = diff.horizontalLength();

            if (dist < 8.0) {
                // Stop and deploy police
                car.setVelocity(Vec3d.ZERO);
                car.isDeploying = true;
                deployPolice();
            } else {
                // Drive towards criminal
                Vec3d direction = diff.normalize();
                double speed = 0.35;
                car.setVelocity(direction.x * speed, car.getVelocity().y, direction.z * speed);

                float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
                car.setYaw(yaw);
                car.setBodyYaw(yaw);
            }
        }

        private void deployPolice() {
            if (car.getWorld() instanceof ServerWorld serverWorld) {
                // Turn off siren when deploying
                car.sirenActive = false;

                // Spawn 2 police officers
                for (int i = 0; i < 2; i++) {
                    PoliceEntity police = ModEntities.POLICE.create(serverWorld);
                    if (police != null) {
                        double offsetX = (car.random.nextDouble() - 0.5) * 3;
                        double offsetZ = (car.random.nextDouble() - 0.5) * 3;
                        police.refreshPositionAndAngles(
                            car.getX() + offsetX,
                            car.getY(),
                            car.getZ() + offsetZ,
                            car.random.nextFloat() * 360,
                            0
                        );
                        police.setCarEntity(car);  // Link police to car
                        serverWorld.spawnEntity(police);
                    }
                }

                // Set cooldown so car doesn't immediately deploy again
                car.deploymentCooldown = 600; // 30 seconds
                car.isDeploying = false;
            }
        }
    }

    // Goal for driving on streets
    static class DriveOnStreetGoal extends Goal {
        private final NYPDCarEntity car;
        private Vec3d target;
        private int ticksOnCurrentTarget = 0;

        public DriveOnStreetGoal(NYPDCarEntity car) {
            this.car = car;
        }

        @Override
        public boolean canStart() {
            return true;
        }

        @Override
        public void start() {
            pickNewStreetTarget();
        }

        @Override
        public void tick() {
            if (target == null) {
                pickNewStreetTarget();
                return;
            }

            ticksOnCurrentTarget++;

            // Move towards target
            Vec3d diff = target.subtract(car.getPos());
            double dist = diff.horizontalLength();

            if (dist < 3.0 || ticksOnCurrentTarget > 200) {
                // Reached target or taking too long, pick new one
                pickNewStreetTarget();
                ticksOnCurrentTarget = 0;
            } else {
                // Drive towards target
                Vec3d direction = diff.normalize();
                double speed = 0.3;

                // Set velocity
                car.setVelocity(direction.x * speed, car.getVelocity().y, direction.z * speed);

                // Face direction of travel
                float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
                car.setYaw(yaw);
                car.setBodyYaw(yaw);
            }
        }

        private void pickNewStreetTarget() {
            int x = car.getBlockX();
            int z = car.getBlockZ();

            // Determine if on avenue or street
            int avenueOffset = Math.floorMod(x, CityGridGenerator.AVENUE_SPACING);
            int streetOffset = Math.floorMod(z, CityGridGenerator.STREET_SPACING);

            boolean onAvenue = avenueOffset >= CityGridGenerator.SIDEWALK_WIDTH
                            && avenueOffset < CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH;
            boolean onStreet = streetOffset >= CityGridGenerator.SIDEWALK_WIDTH
                            && streetOffset < CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH;

            // At intersection, randomly choose to turn or go straight
            if (onAvenue && onStreet) {
                if (car.random.nextBoolean()) {
                    // Continue on avenue (north/south)
                    int dir = car.random.nextBoolean() ? 1 : -1;
                    target = new Vec3d(x, CityGridGenerator.GROUND_Y + 1, z + dir * 40);
                } else {
                    // Turn onto street (east/west)
                    int dir = car.random.nextBoolean() ? 1 : -1;
                    target = new Vec3d(x + dir * 40, CityGridGenerator.GROUND_Y + 1, z);
                }
            } else if (onAvenue) {
                // Drive north or south on avenue
                int dir = car.random.nextBoolean() ? 1 : -1;
                target = new Vec3d(x, CityGridGenerator.GROUND_Y + 1, z + dir * 40);
            } else if (onStreet) {
                // Drive east or west on street
                int dir = car.random.nextBoolean() ? 1 : -1;
                target = new Vec3d(x + dir * 40, CityGridGenerator.GROUND_Y + 1, z);
            } else {
                // Not on road, find nearest avenue
                int nearestAvenueX = Math.round((float) x / CityGridGenerator.AVENUE_SPACING)
                                    * CityGridGenerator.AVENUE_SPACING
                                    + CityGridGenerator.SIDEWALK_WIDTH + 2;
                target = new Vec3d(nearestAvenueX, CityGridGenerator.GROUND_Y + 1, z);
            }

            car.targetPos = target;
        }
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        if (!this.getWorld().isClient) {
            // Don't call super - we want the car to become a wreck, not disappear
            isWrecked = true;
            this.setAiDisabled(true);
            this.setVelocity(Vec3d.ZERO);

            // Spawn fire at the location
            BlockPos pos = this.getBlockPos();
            ServerWorld serverWorld = (ServerWorld) this.getWorld();

            // Place fire blocks around the car
            serverWorld.setBlockState(pos, Blocks.FIRE.getDefaultState());
            serverWorld.setBlockState(pos.north(), Blocks.FIRE.getDefaultState());

            // Spawn smoke particles
            for (int i = 0; i < 20; i++) {
                serverWorld.spawnParticles(
                        ParticleTypes.LARGE_SMOKE,
                        this.getX() + random.nextDouble() - 0.5,
                        this.getY() + random.nextDouble() + 0.5,
                        this.getZ() + random.nextDouble() - 0.5,
                        1, 0, 0.1, 0, 0.02
                );
            }
        }
    }

    @Override
    protected void tickCramming() {
        // Don't do cramming when wrecked
        if (!isWrecked) {
            super.tickCramming();
        }
    }

    @Override
    public void tick() {
        // Handle wrecked state
        if (isWrecked) {
            wreckTicks++;

            // Spawn fire/smoke particles while wrecked
            if (wreckTicks % 10 == 0 && this.getWorld() instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(
                        ParticleTypes.SMOKE,
                        this.getX(),
                        this.getY() + 0.5,
                        this.getZ(),
                        3, 0.3, 0.2, 0.3, 0.01
                );
                if (wreckTicks % 20 == 0) {
                    serverWorld.spawnParticles(
                            ParticleTypes.FLAME,
                            this.getX(),
                            this.getY() + 0.3,
                            this.getZ(),
                            2, 0.2, 0.1, 0.2, 0.01
                    );
                }
            }

            // Remove after 10 seconds (200 ticks)
            if (wreckTicks > 200) {
                this.discard();
            }
            return;
        }

        super.tick();

        // Handle deployment cooldown
        if (deploymentCooldown > 0) {
            deploymentCooldown--;
        }

        // Siren flashing logic - alternate every 5 ticks (only when active)
        if (sirenActive) {
            sirenTick++;
            if (sirenTick >= 5) {
                sirenTick = 0;
                sirenRed = !sirenRed;
            }
        }

        // Turn siren back on after cooldown expires
        if (!sirenActive && deploymentCooldown == 0) {
            sirenActive = true;
        }

        // Check if stuck
        if (lastPos != null && this.getPos().squaredDistanceTo(lastPos) < 0.001) {
            stuckTicks++;
            if (stuckTicks > 40) {
                // Pick a new direction
                pickNewTarget();
                stuckTicks = 0;
            }
        } else {
            stuckTicks = 0;
        }
        lastPos = this.getPos();
    }
}
