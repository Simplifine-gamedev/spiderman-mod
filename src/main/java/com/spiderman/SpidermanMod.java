package com.spiderman;

import com.spiderman.command.NYCCommands;
import com.spiderman.dimension.NYCDimension;
import com.spiderman.entity.ModEntities;
import com.spiderman.entity.NYPDCarSpawner;
import com.spiderman.entity.PedestrianSpawner;
import com.spiderman.entity.PoliceSpawner;
import com.spiderman.entity.CriminalSpawner;
import com.spiderman.entity.VenomSpawner;
import com.spiderman.item.ModItems;
import com.spiderman.item.NYCPortalItem;
import com.spiderman.network.ModNetworking;
import com.spiderman.web.WebTickHandler;
import com.spiderman.world.NYCBiomes;
import com.spiderman.world.gen.LandmarkFeature;
import com.spiderman.world.gen.NYCCityChunkGenerator;
import com.spiderman.world.gen.SkyscraperFeature;
import com.spiderman.world.gen.StreetFeature;
import com.spiderman.world.structure.NYCStructures;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SpidermanMod implements ModInitializer {
    public static final String MOD_ID = "spiderman";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Spider-Man Mod initializing... Welcome to New York City!");

        // Register dimension
        NYCDimension.register();

        // Register custom chunk generator
        NYCCityChunkGenerator.register();

        // Register biomes
        NYCBiomes.register();

        // Register structures
        NYCStructures.register();

        // Register features (building generators)
        SkyscraperFeature.register();
        LandmarkFeature.register();
        StreetFeature.register();

        // Register entities
        ModEntities.register();
        NYPDCarSpawner.register();
        PedestrianSpawner.register();
        PoliceSpawner.register();
        CriminalSpawner.register();
        VenomSpawner.register();

        // Register items
        NYCPortalItem.register();
        ModItems.register();

        // Register networking
        ModNetworking.registerServer();

        // Register web physics tick handler
        WebTickHandler.register();

        // Register commands
        NYCCommands.register();

        LOGGER.info("Spider-Man Mod loaded! Time to swing through the city!");
        LOGGER.info("Use /nyc to teleport to New York City!");
        LOGGER.info("Use the Web Shooter to swing like Spider-Man!");
    }
}
