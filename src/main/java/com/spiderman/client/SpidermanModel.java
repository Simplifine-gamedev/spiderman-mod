package com.spiderman.client;

import com.spiderman.web.WallClimbManager;
import com.spiderman.web.WebConnection;
import com.spiderman.web.WebManager;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class SpidermanModel extends EntityModel<AbstractClientPlayerEntity> {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    private int tick = 0;
    private boolean wasSwinging = false;
    private int swingCooldown = 0;
    private float webArmAngle = 0; // For smooth arm animation toward web
    private int airTicks = 0; // Track time in air for backflip
    private float flipRotation = 0; // Current flip rotation (0 to 2π for one flip)
    private boolean flipCompleted = false; // Track if we've done one flip
    private float currentFlipRotation = 0; // For render method - rotates entire model

    public SpidermanModel(ModelPart root) {
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Head - UV at (0, 0)
        root.addChild("head", ModelPartBuilder.create()
            .uv(0, 0).cuboid(-4, -8, -4, 8, 8, 8),
            ModelTransform.pivot(0, 0, 0));

        // Body - UV at (0, 16)
        root.addChild("body", ModelPartBuilder.create()
            .uv(0, 16).cuboid(-4, 0, -2, 8, 12, 4),
            ModelTransform.pivot(0, 0, 0));

        // Right arm - UV at (24, 16)
        root.addChild("right_arm", ModelPartBuilder.create()
            .uv(24, 16).cuboid(-3, -2, -2, 4, 12, 4),
            ModelTransform.pivot(-5, 2, 0));

        // Left arm - UV at (0, 32) - separate texture area
        root.addChild("left_arm", ModelPartBuilder.create()
            .uv(0, 32).cuboid(-1, -2, -2, 4, 12, 4),
            ModelTransform.pivot(5, 2, 0));

        // Right leg - UV at (32, 0) - separate texture area
        root.addChild("right_leg", ModelPartBuilder.create()
            .uv(32, 0).cuboid(-2, 0, -2, 4, 12, 4),
            ModelTransform.pivot(-2, 12, 0));

        // Left leg - UV at (16, 32) - separate texture area
        root.addChild("left_leg", ModelPartBuilder.create()
            .uv(16, 32).cuboid(-2, 0, -2, 4, 12, 4),
            ModelTransform.pivot(2, 12, 0));

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(AbstractClientPlayerEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Check if player is climbing a wall
        boolean isClimbing = WallClimbManager.getInstance().isClimbing(entity);

        if (isClimbing) {
            // Wall climbing animation - Spider-Man pose on wall
            float climbCycle = animationProgress * 0.15f; // Slower cycle for climbing

            // Body faces wall (pitch forward)
            body.pitch = 0.1f;

            // Head looks up slightly
            head.pitch = -0.3f;
            head.yaw = headYaw * 0.017453292F * 0.3f; // Limited head turn

            // Arms reaching up alternately (climbing motion)
            rightArm.pitch = -2.5f + (float)Math.sin(climbCycle) * 0.4f;
            leftArm.pitch = -2.5f + (float)Math.sin(climbCycle + Math.PI) * 0.4f;
            rightArm.roll = 0.3f;
            leftArm.roll = -0.3f;
            rightArm.yaw = 0.2f;
            leftArm.yaw = -0.2f;

            // Legs spread and moving (climbing motion)
            rightLeg.pitch = -0.5f + (float)Math.sin(climbCycle + Math.PI) * 0.3f;
            leftLeg.pitch = -0.5f + (float)Math.sin(climbCycle) * 0.3f;
            rightLeg.roll = 0.2f;
            leftLeg.roll = -0.2f;

            // Reset pivots
            leftLeg.pivotY = 12;
            rightLeg.pivotY = 12;
            leftLeg.pivotZ = 0;
            rightLeg.pivotZ = 0;

            currentFlipRotation = 0;
            tick++;
            return; // Skip rest of animation logic
        }

        // Check if player is connected to a web
        WebConnection connection = WebManager.getInstance().getConnection(entity);
        boolean isWebConnected = connection != null;

        // Also check velocity for swinging detection
        double velocitySquared = entity.getVelocity().lengthSquared();
        boolean inAir = !entity.isOnGround();
        boolean movingFast = velocitySquared > 0.3;

        // Track air time for backflip
        if (inAir && movingFast && !isWebConnected) {
            airTicks++;
        } else if (!inAir) {
            airTicks = 0;
            flipRotation = 0;
            flipCompleted = false; // Reset for next flip
        }

        // Trigger backflip after being airborne for a bit without web
        // Only do ONE flip per air time
        boolean doBackflip = airTicks > 25 && !isWebConnected && velocitySquared > 0.8 && !flipCompleted;
        if (doBackflip) {
            flipRotation += 0.09f; // Much slower rotation (~5 degrees per tick) for smooth flip
            // Stop after one full rotation (2π ≈ 6.28)
            if (flipRotation >= 6.28f) {
                flipRotation = 0;
                flipCompleted = true; // Done flipping for this air time
            }
        }

        // Hysteresis to prevent flickering
        if ((inAir && movingFast) || isWebConnected) {
            wasSwinging = true;
            swingCooldown = 10;
        } else if (swingCooldown > 0) {
            swingCooldown--;
        } else {
            wasSwinging = false;
        }

        boolean isSwinging = wasSwinging || isWebConnected;
        float swingIntensity = isSwinging ? (float) Math.min(1.0, Math.sqrt(velocitySquared) + 0.3) : 0;

        // Head rotation
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;

        if (isSwinging) {
            float flyAngle = swingIntensity * 0.8f;

            // Calculate arm angle toward web attachment point
            float targetArmPitch = -2.5f;
            float targetArmYaw = 0;

            if (isWebConnected && connection != null) {
                Vec3d attachPoint = connection.getAttachmentPoint();
                Vec3d playerPos = entity.getPos().add(0, entity.getHeight() * 0.7, 0);
                Vec3d toAttach = attachPoint.subtract(playerPos).normalize();

                // Calculate pitch (up/down angle)
                targetArmPitch = -(float) Math.asin(toAttach.y) - 1.5f;

                // Calculate yaw offset for arm
                double horizontalDist = Math.sqrt(toAttach.x * toAttach.x + toAttach.z * toAttach.z);
                float playerYaw = entity.getYaw() * 0.017453292F;
                float webYaw = (float) Math.atan2(toAttach.x, toAttach.z);
                targetArmYaw = webYaw - playerYaw;

                // Smooth transition
                webArmAngle = webArmAngle + (targetArmPitch - webArmAngle) * 0.3f;
            } else {
                webArmAngle = webArmAngle + (targetArmPitch - webArmAngle) * 0.2f;
            }

            // Body tilts based on velocity
            float verticalTilt = (float) Math.atan2(entity.getVelocity().y,
                Math.sqrt(entity.getVelocity().x * entity.getVelocity().x + entity.getVelocity().z * entity.getVelocity().z));
            float bodyTilt = -verticalTilt * 0.5f;

            // Apply backflip rotation when doing flips
            if (doBackflip) {
                // Store flip rotation for render method - entire model rotates via matrix
                currentFlipRotation = flipRotation;
                body.pitch = 0; // Reset - matrix handles rotation
                head.pitch = -0.4f; // Slight tuck
                head.yaw = 0; // Face forward during flip
            } else {
                currentFlipRotation = 0;
                body.pitch = bodyTilt;
            }

            // Right arm reaches toward web attachment
            rightArm.pitch = webArmAngle - flyAngle * 0.3f;
            rightArm.yaw = targetArmYaw * 0.5f;
            rightArm.roll = 0.3f + Math.abs(targetArmYaw) * 0.2f;

            // Left arm trails dynamically
            leftArm.pitch = flyAngle * 0.5f + 0.3f;
            leftArm.roll = -0.3f;
            leftArm.yaw = -targetArmYaw * 0.3f;

            // During backflip, tuck limbs - proper tucked ball position
            if (doBackflip) {
                // Arms wrap around knees
                leftArm.pitch = -1.8f;  // Arms forward/down toward knees
                rightArm.pitch = -1.8f;
                leftArm.roll = 0.3f;    // Arms slightly inward
                rightArm.roll = -0.3f;
                leftArm.yaw = 0.2f;     // Angled toward center
                rightArm.yaw = -0.2f;

                // Legs tucked up to stomach (knees to chest)
                leftLeg.pitch = -2.2f;  // Knees pulled up high
                rightLeg.pitch = -2.2f;
                leftLeg.roll = 0.1f;    // Slight inward angle
                rightLeg.roll = -0.1f;

                // Move leg pivots for tuck effect
                leftLeg.pivotY = 12;
                rightLeg.pivotY = 12;
                leftLeg.pivotZ = 2;     // Legs forward
                rightLeg.pivotZ = 2;
            } else {
                // Legs trail behind with dynamic spread
                leftLeg.pitch = flyAngle * 0.6f + bodyTilt + 0.2f;
                rightLeg.pitch = flyAngle * 0.4f + bodyTilt;
                leftLeg.roll = -0.15f;
                rightLeg.roll = 0.15f;

                // Adjust leg pivot to follow body
                leftLeg.pivotY = 12 - (float)(Math.sin(bodyTilt) * 6);
                rightLeg.pivotY = 12 - (float)(Math.sin(bodyTilt) * 6);
                leftLeg.pivotZ = (float)(Math.sin(bodyTilt) * 2);
                rightLeg.pivotZ = (float)(Math.sin(bodyTilt) * 2);
            }
        } else {
            // Normal walking/standing animation
            body.pitch = 0;
            webArmAngle = 0;
            currentFlipRotation = 0;

            // Reset leg pivots and rolls
            leftLeg.pivotY = 12;
            rightLeg.pivotY = 12;
            leftLeg.pivotZ = 0;
            rightLeg.pivotZ = 0;
            leftLeg.roll = 0;
            rightLeg.roll = 0;

            // Arm swing
            leftArm.pitch = (float) Math.cos(limbAngle * 0.6662F) * 1.4F * limbDistance;
            rightArm.pitch = (float) Math.cos(limbAngle * 0.6662F + Math.PI) * 1.4F * limbDistance;
            leftArm.roll = 0;
            rightArm.roll = 0;
            leftArm.yaw = 0;
            rightArm.yaw = 0;

            // Leg swing
            leftLeg.pitch = (float) Math.cos(limbAngle * 0.6662F + Math.PI) * 1.4F * limbDistance;
            rightLeg.pitch = (float) Math.cos(limbAngle * 0.6662F) * 1.4F * limbDistance;
        }

        tick++;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        matrices.push();

        // Apply full-body rotation for backflip - rotates entire model as one unit
        if (currentFlipRotation != 0) {
            // Rotate around the body center (approximately waist height)
            // Player model center is at Y=12 (waist), convert to render units (1/16 scale)
            matrices.translate(0, 0.75, 0); // Move pivot to body center
            matrices.multiply(RotationAxis.POSITIVE_X.rotation(currentFlipRotation));
            matrices.translate(0, -0.75, 0); // Move back
        }

        head.render(matrices, vertices, light, overlay, color);
        body.render(matrices, vertices, light, overlay, color);
        leftArm.render(matrices, vertices, light, overlay, color);
        rightArm.render(matrices, vertices, light, overlay, color);
        leftLeg.render(matrices, vertices, light, overlay, color);
        rightLeg.render(matrices, vertices, light, overlay, color);

        matrices.pop();
    }
}
