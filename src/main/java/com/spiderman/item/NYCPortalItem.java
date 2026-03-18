package com.spiderman.item;

import com.spiderman.SpidermanMod;
import com.spiderman.dimension.NYCDimension;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

public class NYCPortalItem extends Item {
    public static final NYCPortalItem INSTANCE = new NYCPortalItem(
            new Item.Settings().maxCount(1)
    );

    public NYCPortalItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient && user instanceof ServerPlayerEntity serverPlayer) {
            MinecraftServer server = serverPlayer.getServer();
            if (server == null) return TypedActionResult.fail(stack);

            ServerWorld targetWorld;
            BlockPos targetPos;

            // Check if already in NYC dimension
            if (world.getRegistryKey().equals(NYCDimension.NYC_WORLD)) {
                // Go back to overworld
                targetWorld = server.getOverworld();
                targetPos = targetWorld.getSpawnPos();
                serverPlayer.sendMessage(Text.literal("§cLeaving New York City..."), true);
            } else {
                // Go to NYC
                targetWorld = server.getWorld(NYCDimension.NYC_WORLD);
                if (targetWorld == null) {
                    serverPlayer.sendMessage(Text.literal("§cNYC Dimension not loaded!"), true);
                    return TypedActionResult.fail(stack);
                }
                targetPos = new BlockPos(0, 65, 0);
                serverPlayer.sendMessage(Text.literal("§9Welcome to New York City!"), true);
            }

            // Teleport
            TeleportTarget target = new TeleportTarget(
                    targetWorld,
                    targetPos.toCenterPos(),
                    serverPlayer.getVelocity(),
                    serverPlayer.getYaw(),
                    serverPlayer.getPitch(),
                    TeleportTarget.NO_OP
            );
            serverPlayer.teleportTo(target);
        }

        return TypedActionResult.success(stack, world.isClient);
    }

    public static void register() {
        Registry.register(Registries.ITEM, SpidermanMod.id("nyc_portal"), INSTANCE);

        // Add to creative tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(INSTANCE);
        });

        SpidermanMod.LOGGER.info("Registered NYC Portal Item");
    }
}
