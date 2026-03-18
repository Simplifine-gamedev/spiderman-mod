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

public class VenomSpawner {
    private static final int SPAWN_RADIUS = 80;
    private static final int MIN_SPAWN_DISTANCE = 40;
    private static final int MAX_VENOMS_PER_PLAYER = 2;  // Very rare
    private static final int SPAWN_CHECK_INTERVAL = 600; // ticks - every 30 seconds

    private static final Map<UUID, Integer> tickCounters = new HashMap<>();

    public static void register() {
        SpidermanMod.LOGGER.info("Registering Venom spawner");

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey() != NYCDimension.NYC_WORLD) return;

            for (PlayerEntity player : world.getPlayers()) {
                UUID playerId = player.getUuid();
                int ticks = tickCounters.getOrDefault(playerId, 0) + 1;

                if (ticks >= SPAWN_CHECK_INTERVAL) {
                    ticks = 0;
                    trySpawnVenom(world, player);
                }

                tickCounters.put(playerId, ticks);
            }
        });
    }

    private static void trySpawnVenom(World world, PlayerEntity player) {
        if (!(world instanceof ServerWorld serverWorld)) return;

        // Count existing venoms near player
        Box searchBox = new Box(player.getBlockPos()).expand(SPAWN_RADIUS);
        long venomCount = serverWorld.getEntitiesByClass(VenomEntity.class, searchBox, e -> true).size();

        if (venomCount >= MAX_VENOMS_PER_PLAYER) return;

        // 30% chance to spawn when conditions are met
        if (world.random.nextFloat() > 0.3f) return;

        // Try to find a rooftop or high position
        BlockPos spawnPos = findRooftopPosition(serverWorld, player.getBlockPos());
        if (spawnPos != null) {
            VenomEntity venom = ModEntities.VENOM.create(serverWorld);
            if (venom != null) {
                venom.refreshPositionAndAngles(
                    spawnPos.getX() + 0.5,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5,
                    world.random.nextFloat() * 360,
                    0
                );
                serverWorld.spawnEntity(venom);
                SpidermanMod.LOGGER.info("Venom spawned at " + spawnPos);
            }
        }
    }

    private static BlockPos findRooftopPosition(ServerWorld world, BlockPos center) {
        for (int attempt = 0; attempt < 15; attempt++) {
            int x = center.getX() + world.random.nextInt(SPAWN_RADIUS * 2) - SPAWN_RADIUS;
            int z = center.getZ() + world.random.nextInt(SPAWN_RADIUS * 2) - SPAWN_RADIUS;

            // Check minimum distance
            double dist = Math.sqrt(Math.pow(x - center.getX(), 2) + Math.pow(z - center.getZ(), 2));
            if (dist < MIN_SPAWN_DISTANCE) continue;

            // Look for high positions (rooftops) - search from high to low
            for (int y = center.getY() + 50; y > center.getY() + 10; y--) {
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
