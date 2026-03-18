package com.spiderman.web;

import com.spiderman.SpidermanMod;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WallClimbManager {
    private static WallClimbManager INSTANCE;

    private final Map<UUID, ClimbState> climbingPlayers = new HashMap<>();
    private final Map<UUID, ClimbInput> climbInputs = new HashMap<>();

    public static WallClimbManager getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new WallClimbManager();
        }
        return INSTANCE;
    }

    public static class ClimbState {
        public Direction wallDirection;
        public int climbTicks;
        public boolean isClimbing;

        public ClimbState(Direction dir) {
            this.wallDirection = dir;
            this.climbTicks = 0;
            this.isClimbing = true;
        }
    }

    public static class ClimbInput {
        public float forward;
        public float strafe;

        public ClimbInput(float forward, float strafe) {
            this.forward = forward;
            this.strafe = strafe;
        }
    }

    public void setClimbInput(PlayerEntity player, float forward, float strafe) {
        climbInputs.put(player.getUuid(), new ClimbInput(forward, strafe));
    }

    public boolean isClimbing(PlayerEntity player) {
        ClimbState state = climbingPlayers.get(player.getUuid());
        return state != null && state.isClimbing;
    }

    public ClimbState getClimbState(PlayerEntity player) {
        return climbingPlayers.get(player.getUuid());
    }

    public Direction getClimbDirection(PlayerEntity player) {
        ClimbState state = climbingPlayers.get(player.getUuid());
        return state != null ? state.wallDirection : null;
    }

    public void tickPlayer(PlayerEntity player) {
        World world = player.getWorld();

        // Check if player is against a wall
        Direction wallDir = findAdjacentWall(player, world);

        ClimbState state = climbingPlayers.get(player.getUuid());

        if (wallDir != null && !player.isOnGround()) {
            // Player is against a wall and not on ground
            if (state == null) {
                state = new ClimbState(wallDir);
                climbingPlayers.put(player.getUuid(), state);
            } else {
                state.wallDirection = wallDir;
                state.isClimbing = true;
            }
            state.climbTicks++;

            // Apply climbing physics with WASD control
            Vec3d velocity = player.getVelocity();

            // Get WASD input
            ClimbInput input = climbInputs.get(player.getUuid());
            float forward = input != null ? input.forward : 0;
            float strafe = input != null ? input.strafe : 0;

            // Base climb speed, faster when sprinting
            double climbSpeed = player.isSprinting() ? 0.35 : 0.2;

            // W/S controls up/down
            double verticalMove = 0;
            if (forward > 0.1) {
                verticalMove = climbSpeed; // W = climb up
            } else if (forward < -0.1) {
                verticalMove = -climbSpeed * 0.7; // S = climb down (slower)
            } else {
                // No input = cling to wall (very slow fall)
                verticalMove = velocity.y < -0.02 ? -0.02 : velocity.y * 0.5;
            }

            // A/D controls sideways movement along wall
            Vec3d sideMove = Vec3d.ZERO;
            if (Math.abs(strafe) > 0.1) {
                Vec3d sideDir = getSideDirection(wallDir, strafe > 0);
                sideMove = sideDir.multiply(climbSpeed * 0.8);
            }

            // Apply velocity
            player.setVelocity(sideMove.x, verticalMove, sideMove.z);
            player.velocityModified = true;

        } else {
            // Not against wall or on ground
            if (state != null) {
                state.isClimbing = false;
                state.climbTicks = 0;
            }
        }
    }

    private Direction findAdjacentWall(PlayerEntity player, World world) {
        BlockPos playerPos = player.getBlockPos();

        // Check all horizontal directions for solid blocks
        for (Direction dir : Direction.Type.HORIZONTAL) {
            BlockPos checkPos = playerPos.offset(dir);
            BlockState state = world.getBlockState(checkPos);

            // Also check block above player's head
            BlockPos checkPosUp = playerPos.up().offset(dir);
            BlockState stateUp = world.getBlockState(checkPosUp);

            if (state.isSolidBlock(world, checkPos) || stateUp.isSolidBlock(world, checkPosUp)) {
                // Make sure player is close to the wall
                double dist = getDistanceToWall(player, dir);
                if (dist < 0.5) {
                    return dir;
                }
            }
        }
        return null;
    }

    private double getDistanceToWall(PlayerEntity player, Direction dir) {
        Vec3d pos = player.getPos();
        BlockPos blockPos = player.getBlockPos().offset(dir);

        // Calculate distance to the wall face
        switch (dir) {
            case NORTH:
                return pos.z - blockPos.getZ() - 1;
            case SOUTH:
                return blockPos.getZ() - pos.z;
            case WEST:
                return pos.x - blockPos.getX() - 1;
            case EAST:
                return blockPos.getX() - pos.x;
            default:
                return 1.0;
        }
    }

    private Vec3d getSideDirection(Direction wallDir, boolean right) {
        // Get direction parallel to the wall
        switch (wallDir) {
            case NORTH:
            case SOUTH:
                return right ? new Vec3d(1, 0, 0) : new Vec3d(-1, 0, 0);
            case EAST:
            case WEST:
                return right ? new Vec3d(0, 0, 1) : new Vec3d(0, 0, -1);
            default:
                return Vec3d.ZERO;
        }
    }

    public void stopClimbing(PlayerEntity player) {
        climbingPlayers.remove(player.getUuid());
    }
}
