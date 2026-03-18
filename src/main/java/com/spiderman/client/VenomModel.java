package com.spiderman.client;

import com.spiderman.entity.VenomEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;

public class VenomModel extends BipedEntityModel<VenomEntity> {

    public VenomModel(ModelPart root) {
        super(root);
    }

    public static TexturedModelData getTexturedModelData() {
        // Use standard biped model data for proper animation
        ModelData modelData = BipedEntityModel.getModelData(Dilation.NONE, 0.0F);
        return TexturedModelData.of(modelData, 64, 64);
    }
}
