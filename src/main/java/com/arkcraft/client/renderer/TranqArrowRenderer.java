package com.arkcraft.client.renderer;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.projectile.TranqArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class TranqArrowRenderer extends ArrowRenderer<TranqArrowEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ArkCraftMod.MODID, "textures/entity/tranq_arrow.png");

    public TranqArrowRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(TranqArrowEntity entity) {
        return TEXTURE;
    }
}
