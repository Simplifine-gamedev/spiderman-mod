package com.spiderman.world.gen;

import com.mojang.serialization.Codec;
import com.spiderman.SpidermanMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class LandmarkFeature extends Feature<DefaultFeatureConfig> {
    public static final LandmarkFeature STATUE_OF_LIBERTY = new LandmarkFeature(DefaultFeatureConfig.CODEC, "statue_of_liberty");
    public static final LandmarkFeature BROOKLYN_BRIDGE = new LandmarkFeature(DefaultFeatureConfig.CODEC, "brooklyn_bridge");

    private final String landmarkType;

    public LandmarkFeature(Codec<DefaultFeatureConfig> configCodec, String type) {
        super(configCodec);
        this.landmarkType = type;
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();

        switch (landmarkType) {
            case "statue_of_liberty" -> NYCChunkGenerator.generateStatueOfLiberty(world, origin);
            case "brooklyn_bridge" -> NYCChunkGenerator.generateBrooklynBridge(world, origin, 150);
        }

        return true;
    }

    public static void register() {
        Registry.register(
                Registries.FEATURE,
                SpidermanMod.id("statue_of_liberty"),
                STATUE_OF_LIBERTY
        );
        Registry.register(
                Registries.FEATURE,
                SpidermanMod.id("brooklyn_bridge"),
                BROOKLYN_BRIDGE
        );
        SpidermanMod.LOGGER.info("Registered Landmark Features");
    }
}
