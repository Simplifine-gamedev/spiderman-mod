package com.spiderman.world.structure;

import com.spiderman.SpidermanMod;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.structure.Structure;

public class NYCStructures {
    // Iconic NYC Buildings
    public static final RegistryKey<Structure> EMPIRE_STATE_BUILDING = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("empire_state_building")
    );

    public static final RegistryKey<Structure> FLAT_IRON_BUILDING = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("flat_iron_building")
    );

    public static final RegistryKey<Structure> CHRYSLER_BUILDING = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("chrysler_building")
    );

    public static final RegistryKey<Structure> ONE_WORLD_TRADE = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("one_world_trade")
    );

    public static final RegistryKey<Structure> METROPOLITAN_OPERA = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("metropolitan_opera")
    );

    public static final RegistryKey<Structure> STATUE_OF_LIBERTY = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("statue_of_liberty")
    );

    public static final RegistryKey<Structure> BROOKLYN_BRIDGE = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("brooklyn_bridge")
    );

    public static final RegistryKey<Structure> STOCK_EXCHANGE = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("stock_exchange")
    );

    public static final RegistryKey<Structure> SKYSCRAPER_SMALL = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("skyscraper_small")
    );

    public static final RegistryKey<Structure> SKYSCRAPER_MEDIUM = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("skyscraper_medium")
    );

    public static final RegistryKey<Structure> SKYSCRAPER_LARGE = RegistryKey.of(
            RegistryKeys.STRUCTURE,
            SpidermanMod.id("skyscraper_large")
    );

    public static void register() {
        SpidermanMod.LOGGER.info("Registering NYC Structures...");
        // Structures are registered via JSON data files
    }
}
