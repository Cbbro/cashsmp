package com.bubbleaero.client;

import com.bubbleaero.BubbleAero;
import com.bubbleaero.entity.FloatingCreature;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class FloatingRenderer<T extends FloatingCreature> extends MobRenderer<T, FloatingModel<T>> {
    private final ResourceLocation texture;

    public FloatingRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name) {
        super(context, new FloatingModel<>(context.bakeLayer(layer)), 0.3F);
        texture = new ResourceLocation(BubbleAero.MODID, "textures/entity/" + name + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return texture;
    }
}
