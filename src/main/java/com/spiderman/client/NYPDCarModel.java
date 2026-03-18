package com.spiderman.client;

import com.spiderman.entity.NYPDCarEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class NYPDCarModel extends EntityModel<NYPDCarEntity> {
    private final ModelPart chassis;
    private final ModelPart cabin;
    private final ModelPart hood;
    private final ModelPart trunk;
    private final ModelPart frontLeftWheel;
    private final ModelPart frontRightWheel;
    private final ModelPart backLeftWheel;
    private final ModelPart backRightWheel;
    private final ModelPart redSiren;
    private final ModelPart blueSiren;

    private boolean sirenRed = true;
    private float wheelRotation = 0;

    public NYPDCarModel(ModelPart root) {
        this.chassis = root.getChild("chassis");
        this.cabin = root.getChild("cabin");
        this.hood = root.getChild("hood");
        this.trunk = root.getChild("trunk");
        this.frontLeftWheel = root.getChild("front_left_wheel");
        this.frontRightWheel = root.getChild("front_right_wheel");
        this.backLeftWheel = root.getChild("back_left_wheel");
        this.backRightWheel = root.getChild("back_right_wheel");
        this.redSiren = root.getChild("red_siren");
        this.blueSiren = root.getChild("blue_siren");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Chassis - main body
        root.addChild("chassis", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-10, 3, -18, 20, 5, 36),
                ModelTransform.NONE);

        // Cabin with windows
        root.addChild("cabin", ModelPartBuilder.create()
                .uv(0, 41).cuboid(-9, 8, -8, 18, 6, 18),
                ModelTransform.NONE);

        // Hood
        root.addChild("hood", ModelPartBuilder.create()
                .uv(0, 65).cuboid(-9, 8, 10, 18, 2, 7),
                ModelTransform.NONE);

        // Trunk
        root.addChild("trunk", ModelPartBuilder.create()
                .uv(0, 74).cuboid(-9, 8, -16, 18, 2, 8),
                ModelTransform.NONE);

        // Wheels
        root.addChild("front_left_wheel", ModelPartBuilder.create()
                .uv(76, 0).cuboid(-2, -3, -3, 4, 6, 6),
                ModelTransform.pivot(10, 3, 14));

        root.addChild("front_right_wheel", ModelPartBuilder.create()
                .uv(76, 0).cuboid(-2, -3, -3, 4, 6, 6),
                ModelTransform.pivot(-10, 3, 14));

        root.addChild("back_left_wheel", ModelPartBuilder.create()
                .uv(76, 0).cuboid(-2, -3, -3, 4, 6, 6),
                ModelTransform.pivot(10, 3, -14));

        root.addChild("back_right_wheel", ModelPartBuilder.create()
                .uv(76, 0).cuboid(-2, -3, -3, 4, 6, 6),
                ModelTransform.pivot(-10, 3, -14));

        // Sirens
        root.addChild("red_siren", ModelPartBuilder.create()
                .uv(96, 0).cuboid(-3, 0, -2, 6, 2, 4),
                ModelTransform.pivot(3, 14, 1));

        root.addChild("blue_siren", ModelPartBuilder.create()
                .uv(96, 6).cuboid(-3, 0, -2, 6, 2, 4),
                ModelTransform.pivot(-3, 14, 1));

        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(NYPDCarEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        // Update siren state
        this.sirenRed = entity.isSirenRed();

        // Rotate wheels based on movement
        float speed = (float) entity.getVelocity().horizontalLength();
        wheelRotation += speed * 2.0f;

        frontLeftWheel.pitch = wheelRotation;
        frontRightWheel.pitch = wheelRotation;
        backLeftWheel.pitch = wheelRotation;
        backRightWheel.pitch = wheelRotation;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        // Render all parts - scaling handled by renderer
        chassis.render(matrices, vertices, light, overlay, color);
        cabin.render(matrices, vertices, light, overlay, color);
        hood.render(matrices, vertices, light, overlay, color);
        trunk.render(matrices, vertices, light, overlay, color);
        frontLeftWheel.render(matrices, vertices, light, overlay, color);
        frontRightWheel.render(matrices, vertices, light, overlay, color);
        backLeftWheel.render(matrices, vertices, light, overlay, color);
        backRightWheel.render(matrices, vertices, light, overlay, color);

        // Render sirens with flashing effect - make the active one glow
        if (sirenRed) {
            redSiren.render(matrices, vertices, 15728880, overlay, color); // Full bright for active
            blueSiren.render(matrices, vertices, light / 2, overlay, color); // Dim
        } else {
            redSiren.render(matrices, vertices, light / 2, overlay, color); // Dim
            blueSiren.render(matrices, vertices, 15728880, overlay, color); // Full bright for active
        }
    }
}
