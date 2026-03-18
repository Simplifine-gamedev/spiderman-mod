package com.spiderman.dimension;

import com.spiderman.SpidermanMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

public class NYCDimension {
    // Dimension keys
    public static final RegistryKey<World> NYC_WORLD = RegistryKey.of(
            RegistryKeys.WORLD,
            SpidermanMod.id("new_york_city")
    );

    public static final RegistryKey<DimensionType> NYC_DIMENSION_TYPE = RegistryKey.of(
            RegistryKeys.DIMENSION_TYPE,
            SpidermanMod.id("new_york_city")
    );

    public static void register() {
        SpidermanMod.LOGGER.info("Registering NYC Dimension...");
        // Dimension is registered via JSON data files
    }
}
