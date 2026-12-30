package com.bubbleaero;

import com.bubbleaero.entity.BubbleSprite;
import com.bubbleaero.entity.FloatingCreature;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModContent {
    private static final String ID = BubbleAero.MODID;
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> GENERATORS = DeferredRegister.create(Registries.CHUNK_GENERATOR, ID);

    private static BlockBehaviour.Properties props(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.8F).sound(sound);
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = BLOCKS.register(name, supplier);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    public static final RegistryObject<Block> AERO_GRASS = block("aero_grass", () -> new Block(props(MapColor.GRASS, SoundType.GRASS)));
    public static final RegistryObject<Block> GLOSSY_TILE = block("glossy_tile", () -> new Block(props(MapColor.SNOW, SoundType.STONE).friction(0.8F)));
    public static final RegistryObject<Block> CHROME = block("chrome_block", () -> new Block(props(MapColor.METAL, SoundType.METAL)));
    public static final RegistryObject<Block> TOWER_GLASS = block("tower_glass", () -> new Block(props(MapColor.COLOR_LIGHT_BLUE, SoundType.GLASS)));
    public static final RegistryObject<Block> AQUA_GLASS = block("aqua_glass", () -> new GlassBlock(props(MapColor.COLOR_CYAN, SoundType.GLASS).noOcclusion()));
    public static final RegistryObject<Block> JELLY_LAMP = block("jelly_lamp", () -> new Block(props(MapColor.COLOR_CYAN, SoundType.GLASS).lightLevel(s -> 15)));
    public static final RegistryObject<Block> AERO_CONSOLE = block("aero_console", () -> new Block(props(MapColor.COLOR_LIGHT_GREEN, SoundType.GLASS).lightLevel(s -> 12)));
    public static final RegistryObject<Block> CLOUD = block("cloud_block", () -> new CloudBlock(props(MapColor.SNOW, SoundType.WOOL)));
    public static final RegistryObject<Block> AERO_LOG = block("aero_log", () -> new RotatedPillarBlock(props(MapColor.WOOD, SoundType.WOOD)));
    public static final RegistryObject<Block> AERO_LEAVES = block("aero_leaves", () -> new LeavesBlock(props(MapColor.PLANT, SoundType.GRASS).noOcclusion()));

    public static final RegistryObject<Item> BUBBLE = ITEMS.register("bubble", () -> new BubbleItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> AQUA_SODA = ITEMS.register("aqua_soda", () -> new SodaItem(new Item.Properties().food(
            new FoodProperties.Builder().nutrition(2).saturationMod(0.3F).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1), 1.0F)
                    .effect(() -> new MobEffectInstance(MobEffects.JUMP, 1200, 1), 1.0F)
                    .build())));

    public static final RegistryObject<EntityType<FloatingCreature>> BUTTERFLY = ENTITIES.register("butterfly",
            () -> EntityType.Builder.<FloatingCreature>of(FloatingCreature::new, MobCategory.AMBIENT).sized(0.6F, 0.4F).build(ID + ":butterfly"));
    public static final RegistryObject<EntityType<FloatingCreature>> SKY_JELLY = ENTITIES.register("sky_jelly",
            () -> EntityType.Builder.<FloatingCreature>of(FloatingCreature::new, MobCategory.AMBIENT).sized(0.8F, 1.0F).build(ID + ":sky_jelly"));
    public static final RegistryObject<EntityType<BubbleSprite>> BUBBLE_SPRITE = ENTITIES.register("bubble_sprite",
            () -> EntityType.Builder.<BubbleSprite>of(BubbleSprite::new, MobCategory.AMBIENT).sized(0.8F, 0.8F).build(ID + ":bubble_sprite"));

    public static final RegistryObject<Item> BUTTERFLY_EGG = ITEMS.register("butterfly_spawn_egg",
            () -> new ForgeSpawnEggItem(BUTTERFLY, 0x1565FF, 0x101830, new Item.Properties()));
    public static final RegistryObject<Item> SKY_JELLY_EGG = ITEMS.register("sky_jelly_spawn_egg",
            () -> new ForgeSpawnEggItem(SKY_JELLY, 0x7FF6FF, 0xFFFFFF, new Item.Properties()));
    public static final RegistryObject<Item> BUBBLE_SPRITE_EGG = ITEMS.register("bubble_sprite_spawn_egg",
            () -> new ForgeSpawnEggItem(BUBBLE_SPRITE, 0xCFF4FF, 0x59B8FF, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.bubbleaero"))
            .icon(() -> new ItemStack(BUBBLE.get()))
            .displayItems((params, out) -> ITEMS.getEntries().forEach(item -> out.accept(item.get())))
            .build());

    public static final RegistryObject<Codec<? extends ChunkGenerator>> AERO_GENERATOR =
            GENERATORS.register("aero", () -> AeroChunkGenerator.CODEC);
}
