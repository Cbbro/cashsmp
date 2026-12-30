package com.bubbleaero;

import com.bubbleaero.entity.FloatingCreature;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BubbleAero.MODID)
public class BubbleAero {
    public static final String MODID = "bubbleaero";

    public BubbleAero() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContent.BLOCKS.register(bus);
        ModContent.ITEMS.register(bus);
        ModContent.ENTITIES.register(bus);
        ModContent.TABS.register(bus);
        ModContent.GENERATORS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::spawns);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        event.put(ModContent.BUTTERFLY.get(), FloatingCreature.createAttributes().build());
        event.put(ModContent.SKY_JELLY.get(), FloatingCreature.createAttributes().build());
        event.put(ModContent.BUBBLE_SPRITE.get(), FloatingCreature.createAttributes().build());
    }

    private void spawns(SpawnPlacementRegisterEvent event) {
        floatingSpawn(event, ModContent.BUTTERFLY.get());
        floatingSpawn(event, ModContent.SKY_JELLY.get());
        floatingSpawn(event, ModContent.BUBBLE_SPRITE.get());
    }

    private static <T extends FloatingCreature> void floatingSpawn(SpawnPlacementRegisterEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (entity, level, reason, pos, random) -> random.nextInt(4) == 0,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
