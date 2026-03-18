package com.spiderman.client;

import com.spiderman.entity.SpiderGrenadeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class SpiderGrenadeRenderer extends FlyingItemEntityRenderer<SpiderGrenadeEntity> {
    public SpiderGrenadeRenderer(EntityRendererFactory.Context context) {
        super(context, 1.0f, true);
    }
}
