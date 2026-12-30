package com.bubbleaero;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModContent {
    private static final String ID = BubbleAero.MODID;
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final DeferredRegister<Codec<? extends ChunkGenerator>> GENERATORS = DeferredRegister.create(Registries.CHUNK_GENERATOR, ID);
    public static final DeferredRegister<Codec<? extends BiomeSource>> BIOME_SOURCES = DeferredRegister.create(Registries.BIOME_SOURCE, ID);

    private static final Map<String, RegistryObject<Block>> BLOCK_MAP = new LinkedHashMap<>();
    private static final Map<String, RegistryObject<Item>> ITEM_MAP = new LinkedHashMap<>();

    public static Block get(String name) {
        return BLOCK_MAP.get(name).get();
    }

    public static BlockState state(String name) {
        return get(name).defaultBlockState();
    }

    public static Item itemOf(String name) {
        RegistryObject<Item> item = ITEM_MAP.get(name);
        return item != null ? item.get() : get(name).asItem();
    }

    static BlockBehaviour.Properties props(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.8F).sound(sound);
    }

    static void block(String name, Supplier<Block> supplier) {
        RegistryObject<Block> block = BLOCKS.register(name, supplier);
        BLOCK_MAP.put(name, block);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    static void item(String name, Supplier<Item> supplier) {
        ITEM_MAP.put(name, ITEMS.register(name, supplier));
    }

    static Item.Properties food(int nutrition, MobEffect effect, int ticks, int amplifier) {
        return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationMod(0.5F)
                .alwaysEat().effect(() -> new MobEffectInstance(effect, ticks, amplifier), 1.0F).build());
    }

    static void init() {
        GeneratedContent.blocks();
        EntityTypes.init();
        GeneratedContent.items();
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.bubbleaero"))
                .icon(() -> new ItemStack(itemOf("bubble")))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
        GENERATORS.register("aero", () -> AeroChunkGenerator.CODEC);
        BIOME_SOURCES.register("aero", () -> AeroBiomeSource.CODEC);
    }
}
