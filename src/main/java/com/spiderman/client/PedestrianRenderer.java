package com.spiderman.client;

import com.spiderman.SpidermanMod;
import com.spiderman.entity.PedestrianEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class PedestrianRenderer extends BipedEntityRenderer<PedestrianEntity, BipedEntityModel<PedestrianEntity>> {

    // Different textures for pedestrian variants
    private static final Identifier[] TEXTURES = new Identifier[] {
            SpidermanMod.id("textures/entity/pedestrian/pedestrian_1.png"),
            SpidermanMod.id("textures/entity/pedestrian/pedestrian_2.png"),
            SpidermanMod.id("textures/entity/pedestrian/pedestrian_3.png"),
            SpidermanMod.id("textures/entity/pedestrian/pedestrian_4.png"),
            SpidermanMod.id("textures/entity/pedestrian/pedestrian_5.png"),
            SpidermanMod.id("textures/entity/pedestrian/pedestrian_6.png")
    };

    // Fallback to zombie texture if custom ones don't exist
    private static final Identifier FALLBACK = Identifier.ofVanilla("textures/entity/zombie/zombie.png");

    public PedestrianRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
    }

    @Override
    public Identifier getTexture(PedestrianEntity entity) {
        int variant = entity.getSkinVariant() % TEXTURES.length;
        // For now, use fallback texture - we can add custom textures later
        return FALLBACK;
    }

    @Override
    public void render(PedestrianEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        // Vary the scale slightly for visual variety
        float scale = 0.9f + (entity.getSkinVariant() % 3) * 0.05f;
        matrices.push();
        matrices.scale(scale, scale, scale);
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        matrices.pop();
    }
}
