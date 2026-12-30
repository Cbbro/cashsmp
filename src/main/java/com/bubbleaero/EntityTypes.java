package com.bubbleaero;

import com.bubbleaero.entity.*;
import net.minecraft.world.entity.*;
import net.minecraftforge.registries.RegistryObject;

public class EntityTypes {
    public static final RegistryObject<EntityType<Flyer>> BUTTERFLY = entity("butterfly", Flyer::new, MobCategory.AMBIENT, 0.6F, 0.4F);
    public static final RegistryObject<EntityType<Flyer>> SKY_JELLY = entity("sky_jelly", Flyer::new, MobCategory.AMBIENT, 0.8F, 1.0F);
    public static final RegistryObject<EntityType<Flyer>> BUBBLE_SPRITE = entity("bubble_sprite", Flyer::new, MobCategory.AMBIENT, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<Whale>> CLOUD_WHALE = entity("cloud_whale", Whale::new, MobCategory.AMBIENT, 3.0F, 1.6F);
    public static final RegistryObject<EntityType<Swimmer>> GLASS_KOI = entity("glass_koi", Swimmer::new, MobCategory.WATER_AMBIENT, 0.6F, 0.4F);
    public static final RegistryObject<EntityType<Swimmer>> AERO_DOLPHIN = entity("aero_dolphin", Swimmer::new, MobCategory.WATER_CREATURE, 1.2F, 0.8F);
    public static final RegistryObject<EntityType<Walker>> ECO_FROG = entity("eco_frog", Walker::new, MobCategory.CREATURE, 0.7F, 0.5F);
    public static final RegistryObject<EntityType<Walker>> HELPER_BOT = entity("helper_bot", Walker::new, MobCategory.CREATURE, 0.7F, 1.4F);
    public static final RegistryObject<EntityType<Walker>> FLUFF_BUNNY = entity("fluff_bunny", Walker::new, MobCategory.CREATURE, 0.6F, 0.7F);
    public static final RegistryObject<EntityType<Walker>> GLOW_SNAIL = entity("glow_snail", Walker::new, MobCategory.CREATURE, 0.8F, 0.7F);

    private static <T extends Entity> RegistryObject<EntityType<T>> entity(String name, EntityType.EntityFactory<T> factory,
                                                                          MobCategory category, float w, float h) {
        return ModContent.ENTITIES.register(name,
                () -> EntityType.Builder.of(factory, category).sized(w, h).build(BubbleAero.MODID + ":" + name));
    }

    static void init() {
    }
}
