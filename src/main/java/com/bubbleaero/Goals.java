package com.bubbleaero;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Ticks off one of the "things to do" advancements. */
public final class Goals {
    private Goals() {
    }

    public static void award(Player player, String name) {
        if (player instanceof ServerPlayer p) {
            Advancement a = p.server.getAdvancements().getAdvancement(new ResourceLocation(BubbleAero.MODID, name));
            if (a != null) p.getAdvancements().award(a, "done");
        }
    }
}
