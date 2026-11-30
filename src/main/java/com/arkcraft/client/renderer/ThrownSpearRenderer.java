package com.arkcraft.client.renderer;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.projectile.ThrownSpearEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ThrownSpearRenderer extends ArrowRenderer<ThrownSpearEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ArkCraftMod.MODID, "textures/entity/thrown_spear.png");

    public ThrownSpearRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownSpearEntity entity) {
        return TEXTURE;
    }
}
