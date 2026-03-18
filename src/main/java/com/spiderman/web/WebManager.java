package com.spiderman.web;

import com.spiderman.network.ModNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WebManager {
    private static WebManager INSTANCE;

    // Store web connections per player
    private final Map<UUID, WebConnection> connections = new HashMap<>();

    // Physics constants - tuned for fun swinging
    private static final double GRAVITY = 0.05;           // Lighter gravity for floatier feel
    private static final double AIR_RESISTANCE = 0.998;   // Very low drag for momentum preservation
    private static final double SWING_ACCELERATION = 0.06; // Extra push during swing
    private static final double MAX_WEB_DISTANCE = 60.0;
    private static final double MIN_WEB_DISTANCE = 3.0;
    private static final double RELEASE_BOOST = 1.5;      // Momentum boost on release
    private static final double WEB_SHORTEN_RATE = 0.15;  // How fast web shortens per tick
    private static final double GRAPPLE_PULL_SPEED = 1.8; // Speed when grapple pulling
    private static final double ZIPGUN_SPEED = 2.8; // Faster speed for zip gun
    private static final double ZIPGUN_LAUNCH_BOOST = 1.2; // High jump boost at end
    private static final double WALL_ZIP_SPEED = 3.2; // Even faster for wall zip
    private static final double WALL_ZIP_LAUNCH_BOOST = 1.5; // Bigger jump from wall

    public static WebManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new WebManager();
        }
        return INSTANCE;
    }

    public void tryShootWeb(PlayerEntity player) {
        World world = player.getWorld();

        // If already connected, disconnect
        if (connections.containsKey(player.getUuid())) {
            disconnect(player);
            return;
        }

        // Raycast to find attachment point
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d endPos = eyePos.add(lookVec.multiply(MAX_WEB_DISTANCE));

        BlockHitResult hitResult = world.raycast(new RaycastContext(
                eyePos,
                endPos,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player
        ));

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            Vec3d hitPos = hitResult.getPos();
            double distance = eyePos.distanceTo(hitPos);

            // Only attach if within valid range
            if (distance >= MIN_WEB_DISTANCE && distance <= MAX_WEB_DISTANCE) {
                WebConnection connection = new WebConnection(hitPos, player.getPos());
                connection.setVelocity(player.getVelocity());
                connections.put(player.getUuid(), connection);

                // Sync to all clients
                if (player instanceof ServerPlayerEntity serverPlayer) {
                    ModNetworking.syncWebToClients(serverPlayer, true, hitPos);
                }
            }
        }
    }

    public void tryGrapplePull(PlayerEntity player) {
        World world = player.getWorld();

        // Disconnect existing web first
        connections.remove(player.getUuid());

        // Raycast to find attachment point
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d endPos = eyePos.add(lookVec.multiply(MAX_WEB_DISTANCE));

        BlockHitResult hitResult = world.raycast(new RaycastContext(
                eyePos,
                endPos,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player
        ));

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            Vec3d hitPos = hitResult.getPos();

            // Create connection in grapple mode
            WebConnection connection = new WebConnection(hitPos, player.getPos());
            connection.setGrapplePull(true);
            connection.setVelocity(player.getVelocity());
            connections.put(player.getUuid(), connection);

            // Sync to clients
            if (player instanceof ServerPlayerEntity serverPlayer) {
                ModNetworking.syncWebToClients(serverPlayer, true, hitPos);
            }
        }
    }

    public void tryZipGun(PlayerEntity player) {
        World world = player.getWorld();

        // Disconnect existing web first
        connections.remove(player.getUuid());

        // Raycast to find attachment point
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d endPos = eyePos.add(lookVec.multiply(MAX_WEB_DISTANCE));

        BlockHitResult hitResult = world.raycast(new RaycastContext(
                eyePos,
                endPos,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player
        ));

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            Vec3d hitPos = hitResult.getPos();

            // Create connection in zip gun mode
            WebConnection connection = new WebConnection(hitPos, player.getPos());
            connection.setZipGun(true);
            connection.setVelocity(player.getVelocity());
            connections.put(player.getUuid(), connection);

            // Sync to clients
            if (player instanceof ServerPlayerEntity serverPlayer) {
                ModNetworking.syncWebToClients(serverPlayer, true, hitPos);
            }
        }
    }

    public void tryWallZip(PlayerEntity player) {
        // Wall zip - shoot web while climbing, pull fast with big jump at end
        World world = player.getWorld();

        // Check if player is climbing
        if (!WallClimbManager.getInstance().isClimbing(player)) {
            return;
        }

        // Disconnect existing web first
        connections.remove(player.getUuid());

        // Stop climbing state
        WallClimbManager.getInstance().stopClimbing(player);

        // Raycast to find attachment point in look direction
        Vec3d eyePos = player.getEyePos();
        Vec3d lookVec = player.getRotationVec(1.0f);
        Vec3d endPos = eyePos.add(lookVec.multiply(MAX_WEB_DISTANCE));

        BlockHitResult hitResult = world.raycast(new RaycastContext(
                eyePos,
                endPos,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player
        ));

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            Vec3d hitPos = hitResult.getPos();

            // Create connection in wall-zip mode
            WebConnection connection = new WebConnection(hitPos, player.getPos());
            connection.setWallZip(true);
            connection.setVelocity(player.getVelocity());
            connections.put(player.getUuid(), connection);

            // Sync to clients
            if (player instanceof ServerPlayerEntity serverPlayer) {
                ModNetworking.syncWebToClients(serverPlayer, true, hitPos);
            }
        }
    }

    public void disconnect(PlayerEntity player) {
        WebConnection connection = connections.remove(player.getUuid());
        if (connection != null) {
            // Give a BIG momentum boost when releasing - preserves swing momentum
            Vec3d velocity = connection.getVelocity();
            if (player instanceof ServerPlayerEntity serverPlayer) {
                // Boost significantly to preserve the swing feeling
                Vec3d boostedVel = velocity.multiply(RELEASE_BOOST);

                // Add upward boost based on horizontal speed (more speed = more lift)
                double horizSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
                double upBoost = Math.min(0.6, horizSpeed * 0.4);
                if (velocity.y < 0.3) {
                    boostedVel = boostedVel.add(0, upBoost, 0);
                }

                serverPlayer.setVelocity(boostedVel);
                serverPlayer.velocityModified = true;

                // Sync disconnection to clients
                ModNetworking.syncWebToClients(serverPlayer, false, null);
            }
        }
    }

    public void reelWeb(PlayerEntity player) {
        WebConnection connection = connections.get(player.getUuid());
        if (connection != null && !connection.isGrapplePull()) {
            // Shorten the web significantly
            connection.shortenWeb(0.8);

            // Also give a small pull toward attachment point
            if (player instanceof ServerPlayerEntity serverPlayer) {
                Vec3d attachPoint = connection.getAttachmentPoint();
                Vec3d playerPos = player.getPos();
                Vec3d pullDir = attachPoint.subtract(playerPos).normalize();

                Vec3d velocity = player.getVelocity();
                velocity = velocity.add(pullDir.multiply(0.15));
                serverPlayer.setVelocity(velocity);
                serverPlayer.velocityModified = true;
                connection.setVelocity(velocity);
            }
        }
    }

    public void applyMovementInput(PlayerEntity player, float forward, float strafe, float yaw) {
        WebConnection connection = connections.get(player.getUuid());
        if (connection == null || connection.isGrapplePull() || connection.isZipGun()) {
            return;
        }

        if (player instanceof ServerPlayerEntity serverPlayer) {
            // Convert yaw to radians
            float yawRad = yaw * 0.017453292F;

            // Calculate forward and right vectors (horizontal only)
            Vec3d forwardVec = new Vec3d(-Math.sin(yawRad), 0, Math.cos(yawRad));
            Vec3d rightVec = new Vec3d(Math.cos(yawRad), 0, Math.sin(yawRad));

            // Apply strong movement force
            double moveStrength = 0.18; // Strong steering
            Vec3d moveForce = forwardVec.multiply(forward * moveStrength)
                    .add(rightVec.multiply(strafe * moveStrength));

            Vec3d velocity = player.getVelocity().add(moveForce);
            serverPlayer.setVelocity(velocity);
            serverPlayer.velocityModified = true;
            connection.setVelocity(velocity);
        }
    }

    public void tick(PlayerEntity player) {
        WebConnection connection = connections.get(player.getUuid());
        if (connection == null) {
            return;
        }

        // Check if player is still holding right click (check for web shooter in hand)
        boolean holdingWebShooter = isHoldingWebShooter(player);
        if (!holdingWebShooter) {
            disconnect(player);
            return;
        }

        // Apply pendulum physics
        applySwingPhysics(player, connection);
    }

    private boolean isHoldingWebShooter(PlayerEntity player) {
        // Check if player is holding the web shooter item
        var mainHand = player.getMainHandStack();
        var offHand = player.getOffHandStack();
        return mainHand.getItem() instanceof com.spiderman.item.WebShooterItem ||
               offHand.getItem() instanceof com.spiderman.item.WebShooterItem;
    }

    private void applySwingPhysics(PlayerEntity player, WebConnection connection) {
        if (!(player instanceof ServerPlayerEntity serverPlayer)) {
            return;
        }

        connection.tick();

        Vec3d attachPoint = connection.getAttachmentPoint();
        Vec3d playerCenter = player.getPos().add(0, player.getHeight() / 2, 0);
        double webLength = connection.getWebLength();

        // Get current velocity from player
        Vec3d velocity = player.getVelocity();

        // Sanity check - prevent NaN/Infinity propagation
        if (!Double.isFinite(velocity.x) || !Double.isFinite(velocity.y) || !Double.isFinite(velocity.z)) {
            velocity = Vec3d.ZERO;
        }

        // Vector from attachment point to player
        Vec3d ropeVec = playerCenter.subtract(attachPoint);
        double currentLength = ropeVec.length();

        // Prevent division by zero
        if (currentLength < 0.1) {
            currentLength = 0.1;
        }

        Vec3d ropeDir = ropeVec.multiply(1.0 / currentLength);

        // === ZIP GUN MODE (faster, high jump at end) ===
        if (connection.isZipGun()) {
            Vec3d pullDir = attachPoint.subtract(playerCenter);
            double pullDist = pullDir.length();

            if (pullDist < 2.5) {
                // Reached destination - BIG upward launch!
                Vec3d launchDir = pullDir.normalize();
                velocity = new Vec3d(
                    launchDir.x * 0.5,
                    ZIPGUN_LAUNCH_BOOST, // High jump!
                    launchDir.z * 0.5
                );
                serverPlayer.setVelocity(velocity);
                serverPlayer.velocityModified = true;
                disconnect(player);
                return;
            }

            // Zip toward target at high speed
            velocity = pullDir.normalize().multiply(ZIPGUN_SPEED);
            serverPlayer.setVelocity(velocity);
            serverPlayer.velocityModified = true;
            serverPlayer.fallDistance = 0;
            connection.setVelocity(velocity);
            return;
        }

        // === WALL ZIP MODE (from wall climbing, even faster + bigger boost) ===
        if (connection.isWallZip()) {
            Vec3d pullDir = attachPoint.subtract(playerCenter);
            double pullDist = pullDir.length();

            if (pullDist < 2.5) {
                // Reached destination - BIG upward launch from wall!
                Vec3d launchDir = pullDir.normalize();
                velocity = new Vec3d(
                    launchDir.x * 0.8,
                    WALL_ZIP_LAUNCH_BOOST, // Bigger jump from wall!
                    launchDir.z * 0.8
                );
                serverPlayer.setVelocity(velocity);
                serverPlayer.velocityModified = true;
                disconnect(player);
                return;
            }

            // Zip toward target at very high speed
            velocity = pullDir.normalize().multiply(WALL_ZIP_SPEED);
            serverPlayer.setVelocity(velocity);
            serverPlayer.velocityModified = true;
            serverPlayer.fallDistance = 0;
            connection.setVelocity(velocity);
            return;
        }

        // === GRAPPLE PULL MODE ===
        if (connection.isGrapplePull()) {
            // Pull player toward attachment point rapidly
            Vec3d pullDir = attachPoint.subtract(playerCenter);
            double pullDist = pullDir.length();

            if (pullDist < 2.0) {
                // Reached destination - disconnect with upward boost
                velocity = pullDir.normalize().multiply(0.5).add(0, 0.6, 0);
                serverPlayer.setVelocity(velocity);
                serverPlayer.velocityModified = true;
                disconnect(player);
                return;
            }

            // Set velocity toward attachment point
            velocity = pullDir.normalize().multiply(GRAPPLE_PULL_SPEED);
            serverPlayer.setVelocity(velocity);
            serverPlayer.velocityModified = true;
            serverPlayer.fallDistance = 0;
            connection.setVelocity(velocity);
            return;
        }

        // === GROUND DETECTION + AUTO-JUMP ===
        if (player.isOnGround()) {
            double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);

            if (horizontalSpeed > 0.3) {
                // Running on ground with momentum - auto jump!
                Vec3d horizontalDir = new Vec3d(velocity.x, 0, velocity.z).normalize();
                velocity = horizontalDir.multiply(horizontalSpeed * 1.1).add(0, 0.5, 0);

                serverPlayer.setVelocity(velocity);
                serverPlayer.velocityModified = true;
                connection.setVelocity(velocity);

                // Don't disconnect - let them keep swinging
                serverPlayer.fallDistance = 0;
                return;
            }
        }

        // === WEB SHORTENING OVER TIME ===
        // Gradually shorten web to pull player up/toward attachment
        if (connection.getTicksExisted() > 10) {
            connection.shortenWeb(WEB_SHORTEN_RATE);
        }

        // Apply gravity
        velocity = velocity.add(0, -GRAVITY, 0);

        // WASD movement is now handled via network packets in applyMovementInput()

        // Apply minimal air resistance
        velocity = velocity.multiply(AIR_RESISTANCE);

        // === 3D PENDULUM PHYSICS ===
        if (currentLength >= webLength * 0.9) {
            double radialSpeed = velocity.dotProduct(ropeDir);

            if (radialSpeed > 0) {
                velocity = velocity.subtract(ropeDir.multiply(radialSpeed));
            }

            // Position constraint
            if (currentLength > webLength) {
                Vec3d targetPos = attachPoint.add(ropeDir.multiply(webLength));
                Vec3d correction = targetPos.subtract(playerCenter).multiply(0.5);

                serverPlayer.setPosition(
                    player.getX() + correction.x,
                    player.getY() + correction.y,
                    player.getZ() + correction.z
                );
            }
        }

        // Swing boost
        Vec3d tangentialVel = velocity.subtract(ropeDir.multiply(velocity.dotProduct(ropeDir)));
        double tangentSpeed = tangentialVel.length();
        if (tangentSpeed > 0.05 && tangentSpeed < 2.5) {
            Vec3d tangentDir = tangentialVel.multiply(1.0 / tangentSpeed);
            velocity = velocity.add(tangentDir.multiply(SWING_ACCELERATION));
        }

        // Clamp velocity
        double maxSpeed = 3.5;
        double speed = velocity.length();
        if (speed > maxSpeed) {
            velocity = velocity.multiply(maxSpeed / speed);
        }

        // Update stored velocity
        connection.setVelocity(velocity);
        connection.setSwinging(true);

        // Apply velocity to player
        serverPlayer.setVelocity(velocity);
        serverPlayer.velocityModified = true;

        // Prevent fall damage
        serverPlayer.fallDistance = 0;
    }

    public boolean isConnected(PlayerEntity player) {
        return connections.containsKey(player.getUuid());
    }

    public WebConnection getConnection(PlayerEntity player) {
        return connections.get(player.getUuid());
    }

    public WebConnection getConnection(UUID playerId) {
        return connections.get(playerId);
    }

    public void clearConnection(UUID playerId) {
        connections.remove(playerId);
    }

    // Client-side method to set connection from network sync
    public void setConnectionFromSync(UUID playerId, boolean connected, Vec3d attachPoint) {
        if (connected && attachPoint != null) {
            WebConnection connection = new WebConnection(attachPoint, attachPoint); // Approximate
            connections.put(playerId, connection);
        } else {
            connections.remove(playerId);
        }
    }
}
