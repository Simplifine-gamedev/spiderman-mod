package com.spiderman.world.gen;

import com.mojang.serialization.Codec;
import com.spiderman.SpidermanMod;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * Generates NYC-style grid streets using CityGridGenerator
 */
public class StreetFeature extends Feature<DefaultFeatureConfig> {
    public static final StreetFeature INSTANCE = new StreetFeature(DefaultFeatureConfig.CODEC);

    public StreetFeature(Codec<DefaultFeatureConfig> configCodec) {
        super(configCodec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;
        int startX = chunkX * 16;
        int startZ = chunkZ * 16;

        // Generate street grid for this chunk
        for (int x = startX; x < startX + 16; x++) {
            for (int z = startZ; z < startZ + 16; z++) {
                if (CityGridGenerator.isOnStreet(x, z)) {
                    CityGridGenerator.generateStreetBlock(world, x, z, random);
                }
            }
        }

        // Add street furniture (lamp posts, traffic lights)
        CityGridGenerator.generateStreetFurniture(world, chunkX, chunkZ, random);

        return true;
    }

    public static void register() {
        Registry.register(
                Registries.FEATURE,
                SpidermanMod.id("street"),
                INSTANCE
        );
        SpidermanMod.LOGGER.info("Registered Street Feature");
    }
}
