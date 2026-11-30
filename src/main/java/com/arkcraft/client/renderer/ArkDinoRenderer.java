package com.arkcraft.client.renderer;

import com.arkcraft.ArkCraftMod;
import com.arkcraft.entity.ArkDinoBase;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ArkDinoRenderer<T extends ArkDinoBase, M extends HierarchicalModel<T>> extends MobRenderer<T, M> {
    private final ResourceLocation[] variantTextures;
    private final float microVoxelScale;

    public ArkDinoRenderer(EntityRendererProvider.Context ctx, M model, float shadowRadius,
                           String speciesId, float microVoxelScale) {
        super(ctx, model, shadowRadius);
        this.microVoxelScale = microVoxelScale;
        this.variantTextures = new ResourceLocation[]{
                new ResourceLocation(ArkCraftMod.MODID, "textures/entity/" + speciesId + "_0.png"),
                new ResourceLocation(ArkCraftMod.MODID, "textures/entity/" + speciesId + "_1.png"),
                new ResourceLocation(ArkCraftMod.MODID, "textures/entity/" + speciesId + "_2.png")
        };
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(microVoxelScale, microVoxelScale, microVoxelScale);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        int idx = Math.floorMod(entity.getColorVariant(), variantTextures.length);
        return variantTextures[idx];
    }
}
