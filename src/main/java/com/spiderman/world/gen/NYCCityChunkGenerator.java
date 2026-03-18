package com.spiderman.world.gen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.FixedBiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

import com.spiderman.SpidermanMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * Custom chunk generator for NYC that generates buildings column-by-column
 * to avoid cross-chunk block placement errors.
 * Based on Batman's GothamChunkGenerator approach.
 */
public class NYCCityChunkGenerator extends ChunkGenerator {
    public static final MapCodec<NYCCityChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            RegistryOps.getEntryCodec(BiomeKeys.PLAINS)
        ).apply(instance, instance.stable(NYCCityChunkGenerator::new))
    );

    // Grid settings - NYC style
    private static final int STREET_WIDTH = 5;
    private static final int BLOCK_SIZE = 25;  // Larger city blocks for NYC
    private static final int CELL_SIZE = BLOCK_SIZE + STREET_WIDTH;
    private static final int BASE_Y = 64;

    // Block palette
    private static final BlockState ROAD = Blocks.BLACK_CONCRETE.getDefaultState();
    private static final BlockState YELLOW_LINE = Blocks.YELLOW_CONCRETE.getDefaultState();
    private static final BlockState SIDEWALK = Blocks.SMOOTH_STONE.getDefaultState();
    private static final BlockState CURB = Blocks.STONE_BRICKS.getDefaultState();

    public NYCCityChunkGenerator(RegistryEntry<Biome> biome) {
        super(new FixedBiomeSource(biome));
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> getCodec() {
        return CODEC;
    }

    @Override
    public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) {
    }

    @Override
    public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) {
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;

        Random random = new Random((long) chunkX * 341873128712L + (long) chunkZ * 132897987541L);

        // Generate each column in the chunk
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                generateColumn(chunk, worldX, worldZ, random);
            }
        }
    }

    private void generateColumn(Chunk chunk, int worldX, int worldZ, Random random) {
        int localX = worldX & 15;
        int localZ = worldZ & 15;

        // Bedrock and stone foundation
        for (int y = 0; y < BASE_Y - 10; y++) {
            if (y == 0) {
                chunk.setBlockState(new BlockPos(localX, y, localZ), Blocks.BEDROCK.getDefaultState(), false);
            } else {
                chunk.setBlockState(new BlockPos(localX, y, localZ), Blocks.STONE.getDefaultState(), false);
            }
        }

        // Special landmark: Empire State Building area at origin (40x40 centered at 0,0)
        int empireHalf = 20;
        boolean isInEmpireState = worldX >= -empireHalf && worldX < empireHalf &&
                                  worldZ >= -empireHalf && worldZ < empireHalf;

        if (isInEmpireState) {
            generateEmpireStateColumn(chunk, localX, localZ, worldX, worldZ);
            return;
        }

        // Determine what's at this position in the city grid
        int cellX = Math.floorDiv(worldX, CELL_SIZE);
        int cellZ = Math.floorDiv(worldZ, CELL_SIZE);
        int inCellX = Math.floorMod(worldX, CELL_SIZE);
        int inCellZ = Math.floorMod(worldZ, CELL_SIZE);

        boolean isStreetX = inCellX < STREET_WIDTH;
        boolean isStreetZ = inCellZ < STREET_WIDTH;
        boolean isStreet = isStreetX || isStreetZ;

        if (isStreet) {
            generateStreetColumn(chunk, localX, localZ, inCellX, inCellZ, isStreetX, isStreetZ);
        } else {
            // Building area
            int buildingHeight = getBuildingHeight(cellX, cellZ);
            int buildingType = getBuildingType(cellX, cellZ);
            generateBuildingColumn(chunk, localX, localZ, inCellX - STREET_WIDTH, inCellZ - STREET_WIDTH, buildingHeight, buildingType, cellX, cellZ);
        }
    }

    private int getBuildingHeight(int cellX, int cellZ) {
        Random r = new Random(cellX * 73856093L ^ cellZ * 19349663L);
        return 35 + r.nextInt(65); // 35-100 blocks tall
    }

    private int getBuildingType(int cellX, int cellZ) {
        Random r = new Random(cellX * 83492791L ^ cellZ * 47582917L);
        return r.nextInt(10); // 10 different building types
    }

    private void generateEmpireStateColumn(Chunk chunk, int localX, int localZ, int worldX, int worldZ) {
        int towerHeight = 200;
        int dx = worldX;
        int dz = worldZ;

        // Ground plaza
        for (int y = BASE_Y - 10; y < BASE_Y; y++) {
            chunk.setBlockState(new BlockPos(localX, y, localZ), Blocks.STONE.getDefaultState(), false);
        }
        chunk.setBlockState(new BlockPos(localX, BASE_Y - 1, localZ), Blocks.POLISHED_GRANITE.getDefaultState(), false);

        // Build tower with setbacks
        for (int y = 0; y < towerHeight; y++) {
            int currentSize;
            if (y < 40) currentSize = 40;
            else if (y < 80) currentSize = 32;
            else if (y < 120) currentSize = 24;
            else if (y < 160) currentSize = 16;
            else currentSize = 10;

            int halfSize = currentSize / 2;

            if (dx >= -halfSize && dx < halfSize && dz >= -halfSize && dz < halfSize) {
                boolean isNorthEdge = dz == -halfSize;
                boolean isSouthEdge = dz == halfSize - 1;
                boolean isWestEdge = dx == -halfSize;
                boolean isEastEdge = dx == halfSize - 1;
                boolean isEdge = isNorthEdge || isSouthEdge || isWestEdge || isEastEdge;
                boolean isCorner = (isWestEdge || isEastEdge) && (isNorthEdge || isSouthEdge);

                BlockState block;
                if (isCorner) {
                    block = Blocks.STONE_BRICKS.getDefaultState();
                } else if (isEdge) {
                    if (y % 4 == 1 || y % 4 == 2) {
                        block = Blocks.LIGHT_GRAY_STAINED_GLASS.getDefaultState();
                    } else {
                        block = Blocks.SMOOTH_QUARTZ.getDefaultState();
                    }
                } else {
                    block = Blocks.AIR.getDefaultState();
                }
                chunk.setBlockState(new BlockPos(localX, BASE_Y + y, localZ), block, false);

                // Roof at setback levels
                if (y == 39 || y == 79 || y == 119 || y == 159) {
                    int nextSize = (y == 39) ? 32 : (y == 79) ? 24 : (y == 119) ? 16 : 10;
                    int nextHalf = nextSize / 2;
                    if (dx < -nextHalf || dx >= nextHalf || dz < -nextHalf || dz >= nextHalf) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + y + 1, localZ), Blocks.STONE_BRICKS.getDefaultState(), false);
                    }
                }
            }
        }

        // Roof at top
        int topHalf = 5;
        if (dx >= -topHalf && dx < topHalf && dz >= -topHalf && dz < topHalf) {
            chunk.setBlockState(new BlockPos(localX, BASE_Y + towerHeight, localZ), Blocks.STONE_BRICKS.getDefaultState(), false);
        }

        // Spire
        if (dx >= -1 && dx <= 1 && dz >= -1 && dz <= 1) {
            for (int s = 0; s < 40; s++) {
                int spireSize = 2 - s / 15;
                if (spireSize < 1) spireSize = 1;
                if (Math.abs(dx) <= spireSize && Math.abs(dz) <= spireSize) {
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + towerHeight + 1 + s, localZ), Blocks.IRON_BLOCK.getDefaultState(), false);
                }
            }
            if (dx == 0 && dz == 0) {
                chunk.setBlockState(new BlockPos(localX, BASE_Y + towerHeight + 42, localZ), Blocks.SEA_LANTERN.getDefaultState(), false);
            }
        }
    }

    private void generateStreetColumn(Chunk chunk, int localX, int localZ, int inCellX, int inCellZ, boolean isStreetX, boolean isStreetZ) {
        // Foundation
        for (int y = BASE_Y - 10; y < BASE_Y - 1; y++) {
            chunk.setBlockState(new BlockPos(localX, y, localZ), Blocks.STONE.getDefaultState(), false);
        }

        boolean isSidewalk = (isStreetX && (inCellX <= 1 || inCellX >= STREET_WIDTH - 2)) ||
                            (isStreetZ && (inCellZ <= 1 || inCellZ >= STREET_WIDTH - 2));
        boolean isIntersection = isStreetX && isStreetZ;

        if (isSidewalk && !isIntersection) {
            chunk.setBlockState(new BlockPos(localX, BASE_Y - 1, localZ), CURB, false);
            chunk.setBlockState(new BlockPos(localX, BASE_Y, localZ), SIDEWALK, false);
        } else {
            // Road
            boolean isCenterLine = (isStreetX && inCellX == STREET_WIDTH / 2) || (isStreetZ && inCellZ == STREET_WIDTH / 2);
            if (isCenterLine) {
                chunk.setBlockState(new BlockPos(localX, BASE_Y - 1, localZ), YELLOW_LINE, false);
            } else {
                chunk.setBlockState(new BlockPos(localX, BASE_Y - 1, localZ), ROAD, false);
            }
        }

        // Street lights at corners
        if (inCellX == 1 && inCellZ == 1) {
            for (int h = 0; h < 5; h++) {
                chunk.setBlockState(new BlockPos(localX, BASE_Y + h, localZ), Blocks.IRON_BARS.getDefaultState(), false);
            }
            chunk.setBlockState(new BlockPos(localX, BASE_Y + 5, localZ), Blocks.LANTERN.getDefaultState(), false);
        }
    }

    private void generateBuildingColumn(Chunk chunk, int localX, int localZ, int bx, int bz, int height, int type, int cellX, int cellZ) {
        int buildingSize = BLOCK_SIZE - 2;

        // Foundation and plaza
        for (int y = BASE_Y - 10; y < BASE_Y - 1; y++) {
            chunk.setBlockState(new BlockPos(localX, y, localZ), Blocks.STONE.getDefaultState(), false);
        }
        chunk.setBlockState(new BlockPos(localX, BASE_Y - 1, localZ), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(), false);

        if (bx < 0 || bx >= buildingSize || bz < 0 || bz >= buildingSize) {
            return; // Outside building footprint - leave as plaza
        }

        boolean isNorthEdge = bz == 0;
        boolean isSouthEdge = bz == buildingSize - 1;
        boolean isWestEdge = bx == 0;
        boolean isEastEdge = bx == buildingSize - 1;
        boolean isEdge = isNorthEdge || isSouthEdge || isWestEdge || isEastEdge;
        boolean isCorner = (isWestEdge || isEastEdge) && (isNorthEdge || isSouthEdge);

        BlockState wallBlock = getWallBlock(type);
        BlockState windowBlock = getWindowBlock(type);
        BlockState cornerBlock = getCornerBlock(type);

        for (int y = 0; y < height; y++) {
            int floorLevel = y % 4;
            BlockState block;

            if (isCorner) {
                block = cornerBlock;
            } else if (isEdge) {
                if (floorLevel == 1 || floorLevel == 2) {
                    block = windowBlock;
                } else {
                    block = wallBlock;
                }
            } else {
                // Interior - floors every 4 blocks
                if (floorLevel == 0 && y > 0) {
                    block = Blocks.SMOOTH_STONE.getDefaultState(); // Floor
                } else {
                    block = Blocks.AIR.getDefaultState();
                }
            }
            chunk.setBlockState(new BlockPos(localX, BASE_Y + y, localZ), block, false);
        }

        // Ground floor entrance (door area on south side)
        if (isSouthEdge && bx >= buildingSize/3 && bx <= buildingSize*2/3) {
            if (height > 0) {
                chunk.setBlockState(new BlockPos(localX, BASE_Y, localZ), Blocks.AIR.getDefaultState(), false);
                chunk.setBlockState(new BlockPos(localX, BASE_Y + 1, localZ), Blocks.AIR.getDefaultState(), false);
                chunk.setBlockState(new BlockPos(localX, BASE_Y + 2, localZ), wallBlock, false);
            }
        }

        // Base roof
        chunk.setBlockState(new BlockPos(localX, BASE_Y + height, localZ), wallBlock, false);

        // Rooftop features based on type
        generateRooftop(chunk, localX, localZ, bx, bz, height, type, buildingSize, wallBlock);
    }

    private void generateRooftop(Chunk chunk, int localX, int localZ, int bx, int bz, int height, int type, int buildingSize, BlockState wallBlock) {
        int centerX = buildingSize / 2;
        int centerZ = buildingSize / 2;
        int distFromCenter = Math.max(Math.abs(bx - centerX), Math.abs(bz - centerZ));

        switch (type) {
            case 0 -> { // Flat with helipad
                if (distFromCenter <= 4) {
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + height, localZ), Blocks.YELLOW_CONCRETE.getDefaultState(), false);
                }
                if (bx == centerX && bz == centerZ) {
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + height, localZ), Blocks.WHITE_CONCRETE.getDefaultState(), false);
                }
            }
            case 1 -> { // Antenna tower
                if (bx == centerX && bz == centerZ) {
                    for (int h = 1; h <= 15; h++) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.IRON_BARS.getDefaultState(), false);
                    }
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + height + 16, localZ), Blocks.REDSTONE_LAMP.getDefaultState(), false);
                }
            }
            case 2 -> { // Water tower
                if (distFromCenter <= 3 && distFromCenter >= 2) {
                    for (int h = 1; h <= 6; h++) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.SPRUCE_PLANKS.getDefaultState(), false);
                    }
                }
                if (distFromCenter == 0) {
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + height + 1, localZ), Blocks.SPRUCE_FENCE.getDefaultState(), false);
                }
            }
            case 3 -> { // AC units
                if ((bx % 4 == 1 || bx % 4 == 2) && (bz % 4 == 1 || bz % 4 == 2)) {
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + height + 1, localZ), Blocks.IRON_BLOCK.getDefaultState(), false);
                }
            }
            case 4 -> { // Art deco crown
                if (distFromCenter <= 4) {
                    int crownHeight = 5 - distFromCenter;
                    if (crownHeight > 0) {
                        for (int h = 1; h <= crownHeight; h++) {
                            chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.GOLD_BLOCK.getDefaultState(), false);
                        }
                    }
                }
            }
            case 5 -> { // Gothic spires on corners
                boolean roofCorner = (bx <= 2 || bx >= buildingSize - 3) && (bz <= 2 || bz >= buildingSize - 3);
                if (roofCorner && distFromCenter >= buildingSize / 2 - 3) {
                    for (int h = 1; h <= 10; h++) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.DEEPSLATE_BRICK_WALL.getDefaultState(), false);
                    }
                }
            }
            case 6 -> { // Penthouse
                if (distFromCenter <= 5) {
                    for (int h = 1; h <= 5; h++) {
                        boolean pentEdge = distFromCenter == 5;
                        if (pentEdge) {
                            if (h == 2 || h == 3) {
                                chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.BLUE_STAINED_GLASS.getDefaultState(), false);
                            } else {
                                chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.WHITE_CONCRETE.getDefaultState(), false);
                            }
                        }
                    }
                    if (distFromCenter <= 5) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + height + 6, localZ), Blocks.WHITE_CONCRETE.getDefaultState(), false);
                    }
                }
            }
            case 7 -> { // Radio antenna
                if (bx == centerX && bz == centerZ) {
                    for (int h = 1; h <= 20; h++) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), Blocks.IRON_BARS.getDefaultState(), false);
                    }
                    chunk.setBlockState(new BlockPos(localX, BASE_Y + height + 21, localZ), Blocks.SEA_LANTERN.getDefaultState(), false);
                }
            }
            case 8 -> { // Sloped setback
                int roofHeight = (buildingSize / 2) - distFromCenter;
                if (roofHeight > 0 && roofHeight <= 3) {
                    for (int h = 1; h <= roofHeight; h++) {
                        chunk.setBlockState(new BlockPos(localX, BASE_Y + height + h, localZ), wallBlock, false);
                    }
                }
            }
            default -> {} // Flat roof
        }
    }

    private BlockState getWallBlock(int type) {
        return switch (type) {
            case 0 -> Blocks.SMOOTH_QUARTZ.getDefaultState();
            case 1 -> Blocks.POLISHED_ANDESITE.getDefaultState();
            case 2 -> Blocks.BRICKS.getDefaultState();
            case 3 -> Blocks.WHITE_CONCRETE.getDefaultState();
            case 4 -> Blocks.GRAY_CONCRETE.getDefaultState();
            case 5 -> Blocks.DARK_PRISMARINE.getDefaultState();
            case 6 -> Blocks.DEEPSLATE_BRICKS.getDefaultState();
            case 7 -> Blocks.CALCITE.getDefaultState();
            case 8 -> Blocks.SANDSTONE.getDefaultState();
            case 9 -> Blocks.TERRACOTTA.getDefaultState();
            default -> Blocks.LIGHT_GRAY_CONCRETE.getDefaultState();
        };
    }

    private BlockState getWindowBlock(int type) {
        return switch (type) {
            case 0 -> Blocks.LIGHT_GRAY_STAINED_GLASS.getDefaultState();
            case 1 -> Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
            case 2 -> Blocks.BROWN_STAINED_GLASS.getDefaultState();
            case 3 -> Blocks.CYAN_STAINED_GLASS.getDefaultState();
            case 4 -> Blocks.GRAY_STAINED_GLASS.getDefaultState();
            case 5 -> Blocks.ORANGE_STAINED_GLASS.getDefaultState();
            case 6 -> Blocks.PURPLE_STAINED_GLASS.getDefaultState();
            case 7 -> Blocks.LIME_STAINED_GLASS.getDefaultState();
            case 8 -> Blocks.YELLOW_STAINED_GLASS.getDefaultState();
            case 9 -> Blocks.RED_STAINED_GLASS.getDefaultState();
            default -> Blocks.BLACK_STAINED_GLASS.getDefaultState();
        };
    }

    private BlockState getCornerBlock(int type) {
        return switch (type) {
            case 0, 1 -> Blocks.POLISHED_DIORITE.getDefaultState();
            case 2 -> Blocks.BRICKS.getDefaultState();
            case 4 -> Blocks.GOLD_BLOCK.getDefaultState();
            case 5 -> Blocks.DEEPSLATE_BRICK_WALL.getDefaultState();
            case 6 -> Blocks.CALCITE.getDefaultState();
            case 7 -> Blocks.IRON_BLOCK.getDefaultState();
            case 8 -> Blocks.CUT_SANDSTONE.getDefaultState();
            case 9 -> Blocks.NETHER_BRICKS.getDefaultState();
            default -> Blocks.STONE_BRICKS.getDefaultState();
        };
    }

    @Override
    public void populateEntities(ChunkRegion region) {
        // Entity spawning handled by entity spawners
    }

    @Override
    public int getWorldHeight() {
        return 384;
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    @Override
    public int getMinimumY() {
        return 0;
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        return BASE_Y;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        BlockState[] states = new BlockState[world.getHeight()];
        for (int i = 0; i < states.length; i++) {
            if (i < BASE_Y) {
                states[i] = Blocks.STONE.getDefaultState();
            } else {
                states[i] = Blocks.AIR.getDefaultState();
            }
        }
        return new VerticalBlockSample(world.getBottomY(), states);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        text.add("New York City");
    }

    public static void register() {
        Registry.register(
            Registries.CHUNK_GENERATOR,
            SpidermanMod.id("nyc_city"),
            CODEC
        );
        SpidermanMod.LOGGER.info("Registered NYC City Chunk Generator");
    }
}
