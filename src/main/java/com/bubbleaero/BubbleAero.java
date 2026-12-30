package com.bubbleaero;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BubbleAero.MODID)
public class BubbleAero {
    public static final String MODID = "bubbleaero";

    public BubbleAero() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContent.init();
        ModContent.BLOCKS.register(bus);
        ModContent.ITEMS.register(bus);
        ModContent.ENTITIES.register(bus);
        ModContent.TABS.register(bus);
        ModContent.GENERATORS.register(bus);
        ModContent.BIOME_SOURCES.register(bus);
        bus.addListener(Entities::attributes);
        bus.addListener(Entities::placements);
    }
}
