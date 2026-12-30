package com.bubbleaero.client;

import com.bubbleaero.BubbleAero;
import com.bubbleaero.EntityTypes;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = BubbleAero.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(new ResourceLocation(BubbleAero.MODID, name), "main");
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(layer("butterfly"), AeroModels::butterfly);
        e.registerLayerDefinition(layer("sky_jelly"), AeroModels::sky_jelly);
        e.registerLayerDefinition(layer("bubble_sprite"), AeroModels::bubble_sprite);
        e.registerLayerDefinition(layer("cloud_whale"), AeroModels::cloud_whale);
        e.registerLayerDefinition(layer("glass_koi"), AeroModels::glass_koi);
        e.registerLayerDefinition(layer("aero_dolphin"), AeroModels::aero_dolphin);
        e.registerLayerDefinition(layer("eco_frog"), AeroModels::eco_frog);
        e.registerLayerDefinition(layer("helper_bot"), AeroModels::helper_bot);
        e.registerLayerDefinition(layer("fluff_bunny"), AeroModels::fluff_bunny);
        e.registerLayerDefinition(layer("glow_snail"), AeroModels::glow_snail);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        render(e, EntityTypes.BUTTERFLY.get(), "butterfly", 0.2F);
        render(e, EntityTypes.SKY_JELLY.get(), "sky_jelly", 0.4F);
        render(e, EntityTypes.BUBBLE_SPRITE.get(), "bubble_sprite", 0.3F);
        render(e, EntityTypes.CLOUD_WHALE.get(), "cloud_whale", 1.4F);
        render(e, EntityTypes.GLASS_KOI.get(), "glass_koi", 0.2F);
        render(e, EntityTypes.AERO_DOLPHIN.get(), "aero_dolphin", 0.6F);
        render(e, EntityTypes.ECO_FROG.get(), "eco_frog", 0.4F);
        render(e, EntityTypes.HELPER_BOT.get(), "helper_bot", 0.4F);
        render(e, EntityTypes.FLUFF_BUNNY.get(), "fluff_bunny", 0.4F);
        render(e, EntityTypes.GLOW_SNAIL.get(), "glow_snail", 0.4F);
    }

    private static <T extends Mob> void render(EntityRenderersEvent.RegisterRenderers e, EntityType<T> type,
                                               String name, float shadow) {
        ResourceLocation texture = new ResourceLocation(BubbleAero.MODID, "textures/entity/" + name + ".png");
        e.registerEntityRenderer(type, context -> new MobRenderer<T, AeroModel<T>>(context,
                new AeroModel<>(context.bakeLayer(layer(name))), shadow) {
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return texture;
            }
        });
    }

    @SubscribeEvent
    public static void effects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(new ResourceLocation(BubbleAero.MODID, "aero"),
                new DimensionSpecialEffects(200.0F, true, DimensionSpecialEffects.SkyType.NORMAL, false, false) {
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
