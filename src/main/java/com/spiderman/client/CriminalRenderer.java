package com.spiderman.client;

import com.spiderman.SpidermanMod;
import com.spiderman.entity.CriminalEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

public class CriminalRenderer extends BipedEntityRenderer<CriminalEntity, BipedEntityModel<CriminalEntity>> {
    private static final Identifier TEXTURE = Identifier.of(SpidermanMod.MOD_ID, "textures/entity/criminal.png");

    public CriminalRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
    }

    @Override
    public Identifier getTexture(CriminalEntity entity) {
        return TEXTURE;
    }
}
