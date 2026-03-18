package com.spiderman.client;

import com.spiderman.network.ClimbMovementPayload;
import com.spiderman.network.WebActionPayload;
import com.spiderman.network.WebMovementPayload;
import com.spiderman.web.WallClimbManager;
import com.spiderman.web.WebManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class WebKeybindings {

    private static KeyBinding webShootKey;
    private static KeyBinding webReelKey; // Changed from release to reel

    private static boolean wasShootPressed = false;
    private static boolean wasReelPressed = false;
    private static boolean wasLeftClickPressed = false;
    private static boolean wasRightClickPressed = false;

    // Double-tap detection for grapple pull
    private static long lastShootTime = 0;
    private static long lastLeftClickTime = 0;
    private static final long DOUBLE_TAP_WINDOW = 400; // 400ms window for double-tap (easier to trigger)
    private static final long DOUBLE_CLICK_WINDOW = 350; // 350ms for double left-click

    public static void register() {
        // K key to shoot web
        webShootKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spiderman.web_shoot",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "category.spiderman.controls"
        ));

        // Space to reel in web (shorten it)
        webReelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spiderman.web_reel",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_SPACE,
                "category.spiderman.controls"
        ));

        // Register tick handler for keybindings
        ClientTickEvents.END_CLIENT_TICK.register(WebKeybindings::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }

        // Check if connected to web
        boolean isConnected = WebManager.getInstance().isConnected(client.player);

        // Send movement input to server while connected (WASD steering)
        if (isConnected) {
            float forward = client.player.input.movementForward;
            float strafe = client.player.input.movementSideways;
            float yaw = client.player.getYaw();

            // Only send if there's actual input
            if (Math.abs(forward) > 0.01f || Math.abs(strafe) > 0.01f) {
                ClientPlayNetworking.send(new WebMovementPayload(forward, strafe, yaw));
            }
        }

        // Check for web shoot key (K) with double-tap detection
        boolean shootPressed = webShootKey.isPressed();
        if (shootPressed && !wasShootPressed) {
            long now = System.currentTimeMillis();
            if (now - lastShootTime < DOUBLE_TAP_WINDOW) {
                // Double-tap detected - grapple pull!
                ClientPlayNetworking.send(new WebActionPayload("grapple"));
            } else {
                // Single tap - normal web shoot
                ClientPlayNetworking.send(new WebActionPayload("shoot"));
            }
            lastShootTime = now;
        }
        wasShootPressed = shootPressed;

        // Check for reel key (Space) - shortens web while held
        boolean reelPressed = webReelKey.isPressed();
        if (reelPressed && isConnected) {
            // Send reel request to server (continuous while held)
            ClientPlayNetworking.send(new WebActionPayload("reel"));
        }
        wasReelPressed = reelPressed;

        // Check for double left-click (attack key) while holding web shooter for ZIP GUN
        boolean holdingWebShooter = isHoldingWebShooter(client);
        if (holdingWebShooter) {
            boolean leftClickPressed = client.options.attackKey.isPressed();
            if (leftClickPressed && !wasLeftClickPressed) {
                long now = System.currentTimeMillis();
                if (now - lastLeftClickTime < DOUBLE_CLICK_WINDOW) {
                    // Double-click detected - ZIP GUN!
                    ClientPlayNetworking.send(new WebActionPayload("zipgun"));
                    lastLeftClickTime = 0; // Reset to prevent triple-click
                } else {
                    lastLeftClickTime = now;
                }
            }
            wasLeftClickPressed = leftClickPressed;
        } else {
            wasLeftClickPressed = false;
        }

        // Check for climbing state and send WASD input
        boolean isClimbing = WallClimbManager.getInstance().isClimbing(client.player);
        if (isClimbing) {
            // Send WASD movement for climbing every tick
            float forward = client.player.input.movementForward;
            float strafe = client.player.input.movementSideways;
            ClientPlayNetworking.send(new ClimbMovementPayload(forward, strafe));

            // Right-click while climbing = WALL ZIP!
            if (holdingWebShooter) {
                boolean rightClickPressed = client.options.useKey.isPressed();
                if (rightClickPressed && !wasRightClickPressed) {
                    // Wall zip! Shoot web in look direction and pull fast
                    ClientPlayNetworking.send(new WebActionPayload("wallzip"));
                }
                wasRightClickPressed = rightClickPressed;
            }
        } else {
            wasRightClickPressed = false;
        }
    }

    private static boolean isHoldingWebShooter(MinecraftClient client) {
        if (client.player == null) return false;
        var mainHand = client.player.getMainHandStack();
        var offHand = client.player.getOffHandStack();
        return mainHand.getItem() instanceof com.spiderman.item.WebShooterItem ||
               offHand.getItem() instanceof com.spiderman.item.WebShooterItem;
    }
}
