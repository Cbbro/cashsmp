package com.bubbleaero;

import com.bubbleaero.entity.*;
import net.minecraft.world.entity.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.level.levelgen.Heightmap;

public class Entities {
    static void attributes(EntityAttributeCreationEvent e) {
        e.put(EntityTypes.BUTTERFLY.get(), Flyer.attributes().build());
        e.put(EntityTypes.SKY_JELLY.get(), Flyer.attributes().build());
        e.put(EntityTypes.BUBBLE_SPRITE.get(), Flyer.attributes().build());
        e.put(EntityTypes.CLOUD_WHALE.get(), Whale.attributes().build());
        e.put(EntityTypes.GLASS_KOI.get(), Swimmer.attributes().build());
        e.put(EntityTypes.AERO_DOLPHIN.get(), Swimmer.attributes().build());
        e.put(EntityTypes.ECO_FROG.get(), Walker.attributes().build());
        e.put(EntityTypes.HELPER_BOT.get(), Walker.attributes().build());
        e.put(EntityTypes.FLUFF_BUNNY.get(), Walker.attributes().build());
        e.put(EntityTypes.GLOW_SNAIL.get(), Walker.attributes().build());
    }

    static void placements(SpawnPlacementRegisterEvent e) {
        place(e, EntityTypes.BUTTERFLY.get(), SpawnPlacements.Type.NO_RESTRICTIONS, 2);
        place(e, EntityTypes.SKY_JELLY.get(), SpawnPlacements.Type.NO_RESTRICTIONS, 2);
        place(e, EntityTypes.BUBBLE_SPRITE.get(), SpawnPlacements.Type.NO_RESTRICTIONS, 2);
        place(e, EntityTypes.CLOUD_WHALE.get(), SpawnPlacements.Type.NO_RESTRICTIONS, 12);
        place(e, EntityTypes.GLASS_KOI.get(), SpawnPlacements.Type.IN_WATER, 2);
        place(e, EntityTypes.AERO_DOLPHIN.get(), SpawnPlacements.Type.IN_WATER, 2);
        place(e, EntityTypes.ECO_FROG.get(), SpawnPlacements.Type.ON_GROUND, 2);
        place(e, EntityTypes.HELPER_BOT.get(), SpawnPlacements.Type.ON_GROUND, 2);
        place(e, EntityTypes.FLUFF_BUNNY.get(), SpawnPlacements.Type.ON_GROUND, 2);
        place(e, EntityTypes.GLOW_SNAIL.get(), SpawnPlacements.Type.ON_GROUND, 2);
    }

    private static <T extends net.minecraft.world.entity.Mob> void place(SpawnPlacementRegisterEvent e, EntityType<T> type,
                                                        SpawnPlacements.Type where, int rarity) {
        e.register(type, where, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (t, level, reason, pos, random) -> random.nextInt(rarity) == 0,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
