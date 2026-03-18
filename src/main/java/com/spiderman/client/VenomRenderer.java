package com.spiderman.client;

import com.spiderman.SpidermanMod;
import com.spiderman.entity.VenomEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class VenomRenderer extends BipedEntityRenderer<VenomEntity, BipedEntityModel<VenomEntity>> {
    private static final Identifier TEXTURE = Identifier.of(SpidermanMod.MOD_ID, "textures/entity/venom.png");

    public VenomRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE)), 0.6f);
    }

    @Override
    public Identifier getTexture(VenomEntity entity) {
        return TEXTURE;
    }
}
