package com.bubbleaero.entity;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Touch it for a floaty jump boost. */
public class BubbleSprite extends FloatingCreature {
    public BubbleSprite(EntityType<? extends BubbleSprite> type, Level level) {
        super(type, level);
    }

    @Override
    public void playerTouch(Player player) {
        if (!level().isClientSide() && tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 200, 2));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
        }
    }
}
