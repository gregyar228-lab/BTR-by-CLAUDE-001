package com.btrmod.client;

import com.btrmod.BtrMod;
import com.btrmod.entity.BtrEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class BtrRenderer extends MobRenderer<BtrEntity, BtrModel<BtrEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(BtrMod.MODID, "textures/entity/btr.png");

    public BtrRenderer(EntityRendererProvider.Context context) {
        super(context, new BtrModel<>(context.bakeLayer(BtrModel.LAYER_LOCATION)), 1.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(BtrEntity entity) {
        return TEXTURE;
    }
}
