package com.spiderman.entity;

import com.spiderman.SpidermanMod;
import com.spiderman.world.gen.CityGridGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

public class NYPDCarSpawner {
    private static final RegistryKey<World> NYC_DIMENSION = RegistryKey.of(
            RegistryKeys.WORLD,
            SpidermanMod.id("new_york_city")
    );

    private static final int MAX_CARS_PER_PLAYER = 5; // More cars!
    private static final int SPAWN_CHECK_INTERVAL = 100; // Every 2 seconds (40 ticks) - faster spawning
    private static final int SPAWN_RADIUS = 100; // Larger radius
    private static final int MIN_SPAWN_DISTANCE = 25; // Closer spawning

    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter < SPAWN_CHECK_INTERVAL) {
                return;
            }
            tickCounter = 0;

            // Get NYC dimension
            ServerWorld nycWorld = server.getWorld(NYC_DIMENSION);
            if (nycWorld == null) {
                return;
            }

            // Spawn cars near players in NYC
            for (ServerPlayerEntity player : nycWorld.getPlayers()) {
                trySpawnCarsNearPlayer(nycWorld, player);
            }
        });

        SpidermanMod.LOGGER.info("NYPD Car Spawner registered");
    }

    private static void trySpawnCarsNearPlayer(ServerWorld world, ServerPlayerEntity player) {
        // Count existing cars near player
        Box searchBox = player.getBoundingBox().expand(SPAWN_RADIUS * 2);
        List<NYPDCarEntity> existingCars = world.getEntitiesByClass(
                NYPDCarEntity.class,
                searchBox,
                car -> true
        );

        if (existingCars.size() >= MAX_CARS_PER_PLAYER) {
            return; // Enough cars already
        }

        // Spawn multiple cars at once (up to 3)
        int toSpawn = Math.min(3, MAX_CARS_PER_PLAYER - existingCars.size());

        for (int c = 0; c < toSpawn; c++) {
        // Try to spawn a new car on a nearby street
        int attempts = 15;
        for (int i = 0; i < attempts; i++) {
            // Pick random position within spawn radius
            double angle = world.random.nextDouble() * Math.PI * 2;
            double distance = MIN_SPAWN_DISTANCE + world.random.nextDouble() * (SPAWN_RADIUS - MIN_SPAWN_DISTANCE);

            int x = (int) (player.getX() + Math.cos(angle) * distance);
            int z = (int) (player.getZ() + Math.sin(angle) * distance);

            // Check if this position is on a street (not sidewalk)
            int avenueOffset = Math.floorMod(x, CityGridGenerator.AVENUE_SPACING);
            int streetOffset = Math.floorMod(z, CityGridGenerator.STREET_SPACING);

            boolean onAvenueRoad = avenueOffset >= CityGridGenerator.SIDEWALK_WIDTH + 1
                    && avenueOffset < CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH - 1;
            boolean onStreetRoad = streetOffset >= CityGridGenerator.SIDEWALK_WIDTH + 1
                    && streetOffset < CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH - 1;

            if (onAvenueRoad || onStreetRoad) {
                // Found a valid street position, spawn car
                BlockPos spawnPos = new BlockPos(x, CityGridGenerator.GROUND_Y + 1, z);

                NYPDCarEntity car = new NYPDCarEntity(ModEntities.NYPD_CAR, world);
                car.setPosition(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);

                // Set initial facing direction based on which street
                if (onAvenueRoad && !onStreetRoad) {
                    // On avenue, face north or south
                    car.setYaw(world.random.nextBoolean() ? 0 : 180);
                } else if (onStreetRoad && !onAvenueRoad) {
                    // On street, face east or west
                    car.setYaw(world.random.nextBoolean() ? 90 : -90);
                } else {
                    // At intersection, random direction
                    car.setYaw(world.random.nextInt(4) * 90);
                }

                world.spawnEntity(car);
                SpidermanMod.LOGGER.debug("Spawned NYPD car at {}", spawnPos);
                break;
            }
        }
        } // End of toSpawn loop
    }
}
