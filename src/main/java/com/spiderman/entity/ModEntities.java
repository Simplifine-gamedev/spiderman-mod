package com.spiderman.entity;

import com.spiderman.SpidermanMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static final EntityType<NYPDCarEntity> NYPD_CAR = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "nypd_car"),
            EntityType.Builder.create(NYPDCarEntity::new, SpawnGroup.CREATURE)
                    .dimensions(2.5f, 1.5f)  // Bigger car
                    .maxTrackingRange(64)
                    .build()
    );

    public static final EntityType<SpiderlingEntity> SPIDERLING = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "spiderling"),
            EntityType.Builder.create(SpiderlingEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.5f, 0.4f) // Small spider size
                    .maxTrackingRange(32)
                    .build()
    );

    public static final EntityType<PedestrianEntity> PEDESTRIAN = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "pedestrian"),
            EntityType.Builder.create(PedestrianEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.8f) // Human size
                    .maxTrackingRange(48)
                    .build()
    );

    public static final EntityType<PoliceEntity> POLICE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "police"),
            EntityType.Builder.create(PoliceEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f) // Human size with hat
                    .maxTrackingRange(48)
                    .build()
    );

    public static final EntityType<CriminalEntity> CRIMINAL = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "criminal"),
            EntityType.Builder.create(CriminalEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.8f)
                    .maxTrackingRange(48)
                    .build()
    );

    public static final EntityType<VenomEntity> VENOM = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "venom"),
            EntityType.Builder.create(VenomEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.7f, 2.0f)  // Slightly larger than human
                    .maxTrackingRange(64)
                    .build()
    );

    public static final EntityType<SpiderGrenadeEntity> SPIDER_GRENADE_PROJECTILE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(SpidermanMod.MOD_ID, "spider_grenade_projectile"),
            EntityType.Builder.<SpiderGrenadeEntity>create(SpiderGrenadeEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
                    .maxTrackingRange(64)
                    .trackingTickInterval(10)
                    .build()
    );

    public static void register() {
        SpidermanMod.LOGGER.info("Registering mod entities");
        FabricDefaultAttributeRegistry.register(NYPD_CAR, NYPDCarEntity.createCarAttributes());
        FabricDefaultAttributeRegistry.register(SPIDERLING, SpiderlingEntity.createSpiderlingAttributes());
        FabricDefaultAttributeRegistry.register(PEDESTRIAN, PedestrianEntity.createPedestrianAttributes());
        FabricDefaultAttributeRegistry.register(POLICE, PoliceEntity.createPoliceAttributes());
        FabricDefaultAttributeRegistry.register(CRIMINAL, CriminalEntity.createCriminalAttributes());
        FabricDefaultAttributeRegistry.register(VENOM, VenomEntity.createVenomAttributes());
    }
}
