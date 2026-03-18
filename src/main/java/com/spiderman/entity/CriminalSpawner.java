package com.spiderman.entity;

import com.spiderman.SpidermanMod;
import com.spiderman.dimension.NYCDimension;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CriminalSpawner {
    private static final int SPAWN_RADIUS = 50;
    private static final int MIN_SPAWN_DISTANCE = 20;
    private static final int MAX_CRIMINALS_PER_PLAYER = 10;  // Reduced for performance
    private static final int SPAWN_CHECK_INTERVAL = 100; // ticks - slower spawning

    private static final Map<UUID, Integer> tickCounters = new HashMap<>();

    public static void register() {
        SpidermanMod.LOGGER.info("Registering Criminal spawner");

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey() != NYCDimension.NYC_WORLD) return;

            for (PlayerEntity player : world.getPlayers()) {
                UUID playerId = player.getUuid();
                int ticks = tickCounters.getOrDefault(playerId, 0) + 1;

                if (ticks >= SPAWN_CHECK_INTERVAL) {
                    ticks = 0;
                    trySpawnCriminal(world, player);
                }

                tickCounters.put(playerId, ticks);
            }
        });
    }

    private static void trySpawnCriminal(World world, PlayerEntity player) {
        if (!(world instanceof ServerWorld serverWorld)) return;

        // Count existing criminals near player
        Box searchBox = new Box(player.getBlockPos()).expand(SPAWN_RADIUS);
        long criminalCount = serverWorld.getEntitiesByClass(CriminalEntity.class, searchBox, e -> true).size();

        if (criminalCount >= MAX_CRIMINALS_PER_PLAYER) return;

        // Try to spawn criminals
        int toSpawn = Math.min(2, MAX_CRIMINALS_PER_PLAYER - (int) criminalCount);

        for (int i = 0; i < toSpawn; i++) {
            BlockPos spawnPos = findSpawnPosition(serverWorld, player.getBlockPos());
            if (spawnPos != null) {
                CriminalEntity criminal = ModEntities.CRIMINAL.create(serverWorld);
                if (criminal != null) {
                    criminal.refreshPositionAndAngles(
                        spawnPos.getX() + 0.5,
                        spawnPos.getY(),
                        spawnPos.getZ() + 0.5,
                        world.random.nextFloat() * 360,
                        0
                    );
                    serverWorld.spawnEntity(criminal);
                }
            }
        }
    }

    private static BlockPos findSpawnPosition(ServerWorld world, BlockPos center) {
        // 50% chance to spawn on rooftop, 50% on ground
        boolean spawnOnRoof = world.random.nextBoolean();

        for (int attempt = 0; attempt < 10; attempt++) {
            int x = center.getX() + world.random.nextInt(SPAWN_RADIUS * 2) - SPAWN_RADIUS;
            int z = center.getZ() + world.random.nextInt(SPAWN_RADIUS * 2) - SPAWN_RADIUS;

            // Check minimum distance
            double dist = Math.sqrt(Math.pow(x - center.getX(), 2) + Math.pow(z - center.getZ(), 2));
            if (dist < MIN_SPAWN_DISTANCE) continue;

            if (spawnOnRoof) {
                // Search from high to low for rooftops
                for (int y = center.getY() + 50; y > center.getY() + 10; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockPos below = pos.down();

                    if (world.getBlockState(below).isSolidBlock(world, below) &&
                        world.getBlockState(pos).isAir() &&
                        world.getBlockState(pos.up()).isAir()) {
                        return pos;
                    }
                }
            } else {
                // Find ground level
                for (int y = center.getY() + 10; y > center.getY() - 20; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    BlockPos below = pos.down();

                    if (world.getBlockState(below).isSolidBlock(world, below) &&
                        world.getBlockState(pos).isAir() &&
                        world.getBlockState(pos.up()).isAir()) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }
}
