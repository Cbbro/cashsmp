package com.bubbleaero.client;

import com.bubbleaero.BubbleAero;
import com.bubbleaero.ModContent;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BubbleAero.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FloatingModel.BUTTERFLY, FloatingModel::butterfly);
        event.registerLayerDefinition(FloatingModel.JELLY, FloatingModel::jelly);
        event.registerLayerDefinition(FloatingModel.BUBBLE, FloatingModel::bubble);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModContent.BUTTERFLY.get(),
                c -> new FloatingRenderer<>(c, FloatingModel.BUTTERFLY, "butterfly"));
        event.registerEntityRenderer(ModContent.SKY_JELLY.get(),
                c -> new FloatingRenderer<>(c, FloatingModel.JELLY, "sky_jelly"));
        event.registerEntityRenderer(ModContent.BUBBLE_SPRITE.get(),
                c -> new FloatingRenderer<>(c, FloatingModel.BUBBLE, "bubble_sprite"));
    }

    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(new ResourceLocation(BubbleAero.MODID, "aero"),
                new DimensionSpecialEffects(180.0F, true, DimensionSpecialEffects.SkyType.NORMAL, false, false) {
                    @Override
                    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
                        return color;
                    }

                    @Override
                    public boolean isFoggyAt(int x, int z) {
                        return false;
                    }
                });
    }
}
