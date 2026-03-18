package com.spiderman.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.spiderman.SpidermanMod;
import com.spiderman.dimension.NYCDimension;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.TeleportTarget;

public class NYCCommands {

    public static void register() {
        CommandRegistrationCallback.EVENT.register(NYCCommands::registerCommands);
        SpidermanMod.LOGGER.info("Registered NYC Commands");
    }

    private static void registerCommands(
            CommandDispatcher<ServerCommandSource> dispatcher,
            CommandRegistryAccess registryAccess,
            CommandManager.RegistrationEnvironment environment
    ) {
        // /nyc - Teleport to NYC
        dispatcher.register(
                CommandManager.literal("nyc")
                        .executes(NYCCommands::teleportToNYC)
        );

        // /leave_nyc - Return to overworld
        dispatcher.register(
                CommandManager.literal("leave_nyc")
                        .executes(NYCCommands::leaveNYC)
        );

        // /spiderman - Info command
        dispatcher.register(
                CommandManager.literal("spiderman")
                        .executes(NYCCommands::showInfo)
        );
    }

    private static int teleportToNYC(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cThis command can only be used by players!"), false);
            return 0;
        }

        ServerWorld nycWorld = source.getServer().getWorld(NYCDimension.NYC_WORLD);
        if (nycWorld == null) {
            source.sendFeedback(() -> Text.literal("§cNYC Dimension is not loaded!"), false);
            return 0;
        }

        BlockPos spawnPos = new BlockPos(0, 65, 0);
        TeleportTarget target = new TeleportTarget(
                nycWorld,
                spawnPos.toCenterPos(),
                player.getVelocity(),
                player.getYaw(),
                player.getPitch(),
                TeleportTarget.NO_OP
        );
        player.teleportTo(target);

        source.sendFeedback(() -> Text.literal("§9✦ Welcome to New York City! ✦"), false);
        source.sendFeedback(() -> Text.literal("§7Time to swing through the skyscrapers!"), false);

        return 1;
    }

    private static int leaveNYC(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerPlayerEntity player = source.getPlayer();

        if (player == null) {
            source.sendFeedback(() -> Text.literal("§cThis command can only be used by players!"), false);
            return 0;
        }

        ServerWorld overworld = source.getServer().getOverworld();
        BlockPos spawnPos = overworld.getSpawnPos();

        TeleportTarget target = new TeleportTarget(
                overworld,
                spawnPos.toCenterPos(),
                player.getVelocity(),
                player.getYaw(),
                player.getPitch(),
                TeleportTarget.NO_OP
        );
        player.teleportTo(target);

        source.sendFeedback(() -> Text.literal("§aYou have left New York City."), false);

        return 1;
    }

    private static int showInfo(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();

        source.sendFeedback(() -> Text.literal("§c§l━━━ Spider-Man Mod ━━━"), false);
        source.sendFeedback(() -> Text.literal("§9/nyc §7- Teleport to New York City"), false);
        source.sendFeedback(() -> Text.literal("§9/leave_nyc §7- Return to Overworld"), false);
        source.sendFeedback(() -> Text.literal(""), false);
        source.sendFeedback(() -> Text.literal("§cNYC Features:"), false);
        source.sendFeedback(() -> Text.literal("§7• Manhattan skyscrapers"), false);
        source.sendFeedback(() -> Text.literal("§7• Empire State Building"), false);
        source.sendFeedback(() -> Text.literal("§7• Flat Iron Building"), false);
        source.sendFeedback(() -> Text.literal("§7• Chrysler Building"), false);
        source.sendFeedback(() -> Text.literal("§7• One World Trade Center"), false);
        source.sendFeedback(() -> Text.literal("§7• Central Park"), false);
        source.sendFeedback(() -> Text.literal("§7• Statue of Liberty"), false);
        source.sendFeedback(() -> Text.literal("§7• Brooklyn Bridge"), false);
        source.sendFeedback(() -> Text.literal("§7• Metropolitan Opera"), false);
        source.sendFeedback(() -> Text.literal("§7• Wall Street & Stock Exchange"), false);

        return 1;
    }
}
