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

public class PoliceSpawner {
    private static final int SPAWN_RADIUS = 40;
    private static final int MIN_SPAWN_DISTANCE = 15;
    private static final int MAX_POLICE_PER_PLAYER = 6;
    private static final int SPAWN_CHECK_INTERVAL = 120; // ticks

    private static final Map<UUID, Integer> tickCounters = new HashMap<>();

    public static void register() {
        SpidermanMod.LOGGER.info("Registering Police spawner");

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey() != NYCDimension.NYC_WORLD) return;

            for (PlayerEntity player : world.getPlayers()) {
                UUID playerId = player.getUuid();
                int ticks = tickCounters.getOrDefault(playerId, 0) + 1;

                if (ticks >= SPAWN_CHECK_INTERVAL) {
                    ticks = 0;
                    trySpawnPolice(world, player);
                }

                tickCounters.put(playerId, ticks);
            }
        });
    }

    private static void trySpawnPolice(World world, PlayerEntity player) {
        if (!(world instanceof ServerWorld serverWorld)) return;

        // Count existing police near player
        Box searchBox = new Box(player.getBlockPos()).expand(SPAWN_RADIUS);
        long policeCount = serverWorld.getEntitiesByClass(PoliceEntity.class, searchBox, e -> true).size();

        if (policeCount >= MAX_POLICE_PER_PLAYER) return;

        // Try to spawn police
        int toSpawn = Math.min(2, MAX_POLICE_PER_PLAYER - (int) policeCount);

        for (int i = 0; i < toSpawn; i++) {
            BlockPos spawnPos = findSpawnPosition(serverWorld, player.getBlockPos());
            if (spawnPos != null) {
                PoliceEntity police = ModEntities.POLICE.create(serverWorld);
                if (police != null) {
                    police.refreshPositionAndAngles(
                        spawnPos.getX() + 0.5,
                        spawnPos.getY(),
                        spawnPos.getZ() + 0.5,
                        world.random.nextFloat() * 360,
                        0
                    );
                    serverWorld.spawnEntity(police);
                }
            }
        }
    }

    private static BlockPos findSpawnPosition(ServerWorld world, BlockPos center) {
        for (int attempt = 0; attempt < 10; attempt++) {
            int x = center.getX() + world.random.nextInt(SPAWN_RADIUS * 2) - SPAWN_RADIUS;
            int z = center.getZ() + world.random.nextInt(SPAWN_RADIUS * 2) - SPAWN_RADIUS;

            // Check minimum distance
            double dist = Math.sqrt(Math.pow(x - center.getX(), 2) + Math.pow(z - center.getZ(), 2));
            if (dist < MIN_SPAWN_DISTANCE) continue;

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
        return null;
    }
}
