package com.spiderman.world.gen;

import com.mojang.serialization.Codec;
import com.spiderman.SpidermanMod;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class SkyscraperFeature extends Feature<DefaultFeatureConfig> {
    public static final SkyscraperFeature INSTANCE = new SkyscraperFeature(DefaultFeatureConfig.CODEC);

    public SkyscraperFeature(Codec<DefaultFeatureConfig> configCodec) {
        super(configCodec);
    }

    private boolean isWithinChunkBounds(BlockPos origin, BlockPos pos) {
        // Only place blocks within 8 blocks of origin to avoid far chunk errors
        int dx = Math.abs(pos.getX() - origin.getX());
        int dz = Math.abs(pos.getZ() - origin.getZ());
        return dx <= 8 && dz <= 8;
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        // Check if we're in a street - skip if so
        if (CityGridGenerator.isOnStreet(origin.getX(), origin.getZ())) {
            return false;
        }

        // Find which city block we're in
        int blockX = Math.floorDiv(origin.getX(), CityGridGenerator.AVENUE_SPACING);
        int blockZ = Math.floorDiv(origin.getZ(), CityGridGenerator.STREET_SPACING);

        // Calculate the usable space in the city block (excluding streets)
        int blockStartX = blockX * CityGridGenerator.AVENUE_SPACING + CityGridGenerator.TOTAL_STREET_WIDTH;
        int blockStartZ = blockZ * CityGridGenerator.STREET_SPACING + CityGridGenerator.TOTAL_STREET_WIDTH;
        int blockEndX = (blockX + 1) * CityGridGenerator.AVENUE_SPACING;
        int blockEndZ = (blockZ + 1) * CityGridGenerator.STREET_SPACING;
        int blockWidth = blockEndX - blockStartX;
        int blockDepth = blockEndZ - blockStartZ;

        // Fill the entire ground with plaza/foundation first AND clear above
        for (int x = blockStartX; x < blockEndX; x++) {
            for (int z = blockStartZ; z < blockEndZ; z++) {
                BlockPos pos = new BlockPos(x, CityGridGenerator.GROUND_Y, z);
                if (!CityGridGenerator.isOnStreet(x, z) && isWithinChunkBounds(origin, pos)) {
                    // Plaza floor at GROUND_Y
                    world.setBlockState(pos, Blocks.SMOOTH_STONE.getDefaultState(), 2);
                    // Foundation below
                    for (int y = CityGridGenerator.GROUND_Y - 1; y >= CityGridGenerator.GROUND_Y - 5; y--) {
                        BlockPos belowPos = new BlockPos(x, y, z);
                        if (isWithinChunkBounds(origin, belowPos)) {
                            world.setBlockState(belowPos, Blocks.STONE.getDefaultState(), 2);
                        }
                    }
                    // Clear any terrain above the plaza
                    for (int y = CityGridGenerator.GROUND_Y + 1; y <= CityGridGenerator.GROUND_Y + 10; y++) {
                        BlockPos abovePos = new BlockPos(x, y, z);
                        if (isWithinChunkBounds(origin, abovePos)) {
                            world.setBlockState(abovePos, Blocks.AIR.getDefaultState(), 2);
                        }
                    }
                }
            }
        }

        // Generate multiple buildings to COMPLETELY fill this city block
        // Use 4x4 grid with tight spacing to eliminate gaps
        int buildingsPerRow = 4;
        int buildingSpacing = 9; // Very tight spacing

        for (int bx = 0; bx < buildingsPerRow; bx++) {
            for (int bz = 0; bz < buildingsPerRow; bz++) {
                // Calculate building position within the city block
                int buildingX = blockStartX + 1 + (bx * buildingSpacing);
                int buildingZ = blockStartZ + 1 + (bz * buildingSpacing);

                // Make sure we're not going past the block boundary
                if (buildingX >= blockEndX - 3 || buildingZ >= blockEndZ - 3) {
                    continue;
                }

                BlockPos buildingPos = new BlockPos(buildingX, CityGridGenerator.GROUND_Y, buildingZ);

                // Skip if on a street (shouldn't happen but safety check)
                if (CityGridGenerator.isOnStreet(buildingX, buildingZ)) {
                    continue;
                }

                // Determine building type based on position hash for consistency
                int buildingType = Math.abs((buildingX / 15 + buildingZ / 15 * 13 + bx * 7 + bz * 11)) % 30;

                // Generate the building
                generateBuilding(world, buildingPos, random, buildingType);
            }
        }

        return true;
    }

    private void generateBuilding(StructureWorldAccess world, BlockPos pos, Random random, int type) {
        switch (type) {
            case 0, 1, 2, 3, 4 -> {
                // Regular skyscrapers (most common) - smaller to fit in dense grid
                int height = 25 + random.nextInt(50);
                int width = 6 + random.nextInt(6);
                int depth = 6 + random.nextInt(6);
                NYCChunkGenerator.generateSkyscraper(world, pos, random, height, width, depth);
            }
            case 5 -> {
                // Tall signature building occasionally
                int height = 40 + random.nextInt(60);
                int width = 8 + random.nextInt(4);
                int depth = 8 + random.nextInt(4);
                NYCChunkGenerator.generateSkyscraper(world, pos, random, height, width, depth);
            }
            case 6 -> NYCChunkGenerator.generateModernGlassTower(world, pos, random);
            case 7 -> NYCChunkGenerator.generateArtDecoBuilding(world, pos, random);
            case 8, 9 -> NYCChunkGenerator.generateResidentialHighrise(world, pos, random);
            case 10 -> NYCChunkGenerator.generateBrownstone(world, pos, random);
            case 11 -> NYCChunkGenerator.generateParkingGarage(world, pos, random);
            case 12 -> NYCChunkGenerator.generateDeli(world, pos);
            default -> {
                // More regular buildings - medium height
                int height = 30 + random.nextInt(40);
                int width = 7 + random.nextInt(5);
                int depth = 7 + random.nextInt(5);
                NYCChunkGenerator.generateSkyscraper(world, pos, random, height, width, depth);
            }
        }
    }

    public static void register() {
        Registry.register(
                Registries.FEATURE,
                SpidermanMod.id("skyscraper"),
                INSTANCE
        );
        SpidermanMod.LOGGER.info("Registered Skyscraper Feature");
    }
}
