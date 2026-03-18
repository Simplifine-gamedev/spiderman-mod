package com.spiderman.client;

import com.spiderman.entity.SpiderlingEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class SpiderlingRenderer extends MobEntityRenderer<SpiderlingEntity, SpiderEntityModel<SpiderlingEntity>> {
    private static final Identifier TEXTURE = Identifier.of("minecraft", "textures/entity/spider/spider.png");

    public SpiderlingRenderer(EntityRendererFactory.Context context) {
        super(context, new SpiderEntityModel<>(context.getPart(EntityModelLayers.SPIDER)), 0.3f);
    }

    @Override
    public Identifier getTexture(SpiderlingEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(SpiderlingEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        // Scale down to make it smaller than regular spiders
        matrices.push();
        matrices.scale(0.5f, 0.5f, 0.5f);
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        matrices.pop();
    }
}
