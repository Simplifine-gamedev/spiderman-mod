package com.spiderman.client;

import com.spiderman.SpidermanMod;
import com.spiderman.entity.NYPDCarEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class NYPDCarRenderer extends MobEntityRenderer<NYPDCarEntity, NYPDCarModel> {
    private static final Identifier TEXTURE = Identifier.of(SpidermanMod.MOD_ID, "textures/entity/nypd_car.png");

    public NYPDCarRenderer(EntityRendererFactory.Context context) {
        super(context, new NYPDCarModel(NYPDCarModel.getTexturedModelData().createModel()), 0.8f);
    }

    @Override
    public Identifier getTexture(NYPDCarEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(NYPDCarEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        // Scale up and flip right-side up (Minecraft renders entities upside down)
        matrices.scale(1.5f, -1.5f, 1.5f);
        matrices.translate(0, -1.5, 0);

        // If wrecked, rotate sideways (90 degrees on Z axis)
        if (entity.isWrecked()) {
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(90f));
            matrices.translate(0, -0.5, 0);
        }

        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        matrices.pop();
    }
}
