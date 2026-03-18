package com.spiderman.item;

import com.spiderman.SpidermanMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {

    public static final Item WEB_SHOOTER = registerItem("web_shooter",
            new WebShooterItem(new Item.Settings()
                    .maxCount(1)
                    .rarity(Rarity.EPIC)
            ));

    public static final Item SPIDER_GRENADE = registerItem("spider_grenade",
            new SpiderGrenadeItem(new Item.Settings()
                    .maxCount(16)
                    .rarity(Rarity.UNCOMMON)
            ));

    private static Item registerItem(String name, Item item) {
        Identifier id = SpidermanMod.id(name);
        return Registry.register(Registries.ITEM, id, item);
    }

    public static void register() {
        SpidermanMod.LOGGER.info("Registering Spider-Man items...");

        // Add to creative tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(WEB_SHOOTER);
            entries.add(SPIDER_GRENADE);
        });

        SpidermanMod.LOGGER.info("Web Shooter registered! Use it to swing through the city!");
        SpidermanMod.LOGGER.info("Spider Grenade registered! Throw to spawn attack spiders!");
    }
}
