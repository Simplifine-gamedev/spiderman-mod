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

public class PedestrianSpawner {
    private static final RegistryKey<World> NYC_DIMENSION = RegistryKey.of(
            RegistryKeys.WORLD,
            SpidermanMod.id("new_york_city")
    );

    private static final int MAX_PEDESTRIANS_PER_PLAYER = 10;
    private static final int SPAWN_CHECK_INTERVAL = 120; // Every 3 seconds
    private static final int SPAWN_RADIUS = 60;
    private static final int MIN_SPAWN_DISTANCE = 20;

    private static int tickCounter = 0;

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter < SPAWN_CHECK_INTERVAL) {
                return;
            }
            tickCounter = 0;

            ServerWorld nycWorld = server.getWorld(NYC_DIMENSION);
            if (nycWorld == null) {
                return;
            }

            for (ServerPlayerEntity player : nycWorld.getPlayers()) {
                trySpawnPedestriansNearPlayer(nycWorld, player);
            }
        });

        SpidermanMod.LOGGER.info("Pedestrian Spawner registered");
    }

    private static void trySpawnPedestriansNearPlayer(ServerWorld world, ServerPlayerEntity player) {
        Box searchBox = player.getBoundingBox().expand(SPAWN_RADIUS * 2);
        List<PedestrianEntity> existingPedestrians = world.getEntitiesByClass(
                PedestrianEntity.class,
                searchBox,
                ped -> true
        );

        if (existingPedestrians.size() >= MAX_PEDESTRIANS_PER_PLAYER) {
            return;
        }

        // Try to spawn multiple pedestrians at once
        int toSpawn = Math.min(3, MAX_PEDESTRIANS_PER_PLAYER - existingPedestrians.size());

        for (int s = 0; s < toSpawn; s++) {
            int attempts = 15;
            for (int i = 0; i < attempts; i++) {
                double angle = world.random.nextDouble() * Math.PI * 2;
                double distance = MIN_SPAWN_DISTANCE + world.random.nextDouble() * (SPAWN_RADIUS - MIN_SPAWN_DISTANCE);

                int x = (int) (player.getX() + Math.cos(angle) * distance);
                int z = (int) (player.getZ() + Math.sin(angle) * distance);

                // Check if on sidewalk
                int avenueOffset = Math.floorMod(x, CityGridGenerator.AVENUE_SPACING);
                int streetOffset = Math.floorMod(z, CityGridGenerator.STREET_SPACING);

                boolean onSidewalk = false;

                // Check avenue sidewalk
                if (avenueOffset < CityGridGenerator.TOTAL_STREET_WIDTH) {
                    if (avenueOffset < CityGridGenerator.SIDEWALK_WIDTH ||
                            avenueOffset >= CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH) {
                        onSidewalk = true;
                    }
                }

                // Check street sidewalk
                if (streetOffset < CityGridGenerator.TOTAL_STREET_WIDTH) {
                    if (streetOffset < CityGridGenerator.SIDEWALK_WIDTH ||
                            streetOffset >= CityGridGenerator.TOTAL_STREET_WIDTH - CityGridGenerator.SIDEWALK_WIDTH) {
                        onSidewalk = true;
                    }
                }

                if (onSidewalk) {
                    BlockPos spawnPos = new BlockPos(x, CityGridGenerator.GROUND_Y + 1, z);

                    PedestrianEntity pedestrian = new PedestrianEntity(ModEntities.PEDESTRIAN, world);
                    pedestrian.setPosition(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
                    pedestrian.setYaw(world.random.nextFloat() * 360);

                    world.spawnEntity(pedestrian);
                    break;
                }
            }
        }
    }
}
