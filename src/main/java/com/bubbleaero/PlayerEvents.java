package com.bubbleaero;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BubbleAero.MODID)
public class PlayerEvents {
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)
                || p.tickCount % 20 != 0 || p.level().dimension() != BubbleItem.AERO) return;
        int x = p.getBlockX(), y = p.getBlockY(), z = p.getBlockZ();
        if (AeroStructures.isIndoors(x, y, z)) Goals.award(p, "indoors");
        if (AeroStructures.isRooftop(x, y, z)) Goals.award(p, "rooftop");
        if (p.isPassenger()) Goals.award(p, "whale");
    }

    /** Golden Bubble flight ends when you leave the Aero world. */
    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerChangedDimensionEvent event) {
        var p = event.getEntity();
        if (event.getFrom() == BubbleItem.AERO && p.getPersistentData().getBoolean("bubbleaero_fly")) {
            p.getPersistentData().remove("bubbleaero_fly");
            if (!p.isCreative() && !p.isSpectator()) {
                p.getAbilities().mayfly = false;
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
            }
        }
    }
}
