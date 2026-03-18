package com.spiderman.client;

import com.spiderman.SpidermanMod;
import com.spiderman.entity.ModEntities;
import com.spiderman.network.ModNetworkingClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class SpidermanModClient implements ClientModInitializer {
    public static final EntityModelLayer POLICE_LAYER = new EntityModelLayer(Identifier.of(SpidermanMod.MOD_ID, "police"), "main");
    public static final EntityModelLayer CRIMINAL_LAYER = new EntityModelLayer(Identifier.of(SpidermanMod.MOD_ID, "criminal"), "main");
    public static final EntityModelLayer VENOM_LAYER = new EntityModelLayer(Identifier.of(SpidermanMod.MOD_ID, "venom"), "main");
    @Override
    public void onInitializeClient() {
        SpidermanMod.LOGGER.info("Spider-Man Mod Client initialized!");
        SpidermanMod.LOGGER.info("Your player now has the Spider-Man skin!");

        // Register web renderer
        WebRenderer.register();

        // Register client networking for web sync
        ModNetworkingClient.registerClient();

        // Register keybindings (K to shoot, Space to release)
        WebKeybindings.register();

        // Register NYPD car entity renderer
        EntityRendererRegistry.register(ModEntities.NYPD_CAR, NYPDCarRenderer::new);

        // Register spiderling renderer (uses vanilla spider model)
        EntityRendererRegistry.register(ModEntities.SPIDERLING, SpiderlingRenderer::new);

        // Register pedestrian renderer
        EntityRendererRegistry.register(ModEntities.PEDESTRIAN, PedestrianRenderer::new);

        // Register police renderer and model layer
        EntityModelLayerRegistry.registerModelLayer(POLICE_LAYER, PoliceModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.POLICE, PoliceRenderer::new);

        // Register criminal renderer and model layer
        EntityModelLayerRegistry.registerModelLayer(CRIMINAL_LAYER, CriminalModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.CRIMINAL, CriminalRenderer::new);

        // Register venom renderer and model layer
        EntityModelLayerRegistry.registerModelLayer(VENOM_LAYER, VenomModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.VENOM, VenomRenderer::new);

        // Register spider grenade projectile renderer
        EntityRendererRegistry.register(ModEntities.SPIDER_GRENADE_PROJECTILE, SpiderGrenadeRenderer::new);

        SpidermanMod.LOGGER.info("Web swinging system initialized!");
        SpidermanMod.LOGGER.info("Press K to shoot web, Space to release!");
    }
}
