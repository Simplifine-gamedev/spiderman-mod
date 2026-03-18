package com.spiderman.world;

import com.spiderman.SpidermanMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.biome.Biome;

public class NYCBiomes {
    // Manhattan - dense skyscrapers
    public static final RegistryKey<Biome> MANHATTAN = RegistryKey.of(
            RegistryKeys.BIOME,
            SpidermanMod.id("manhattan")
    );

    // Central Park - green oasis in the city
    public static final RegistryKey<Biome> CENTRAL_PARK = RegistryKey.of(
            RegistryKeys.BIOME,
            SpidermanMod.id("central_park")
    );

    // Financial District - Wall Street area
    public static final RegistryKey<Biome> FINANCIAL_DISTRICT = RegistryKey.of(
            RegistryKeys.BIOME,
            SpidermanMod.id("financial_district")
    );

    // Times Square - bright and colorful
    public static final RegistryKey<Biome> TIMES_SQUARE = RegistryKey.of(
            RegistryKeys.BIOME,
            SpidermanMod.id("times_square")
    );

    // Theater District - Broadway and Opera
    public static final RegistryKey<Biome> THEATER_DISTRICT = RegistryKey.of(
            RegistryKeys.BIOME,
            SpidermanMod.id("theater_district")
    );

    public static void register() {
        SpidermanMod.LOGGER.info("Registering NYC Biomes...");
        // Biomes are registered via JSON data files
    }
}
