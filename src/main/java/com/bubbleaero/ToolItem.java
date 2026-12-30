package com.bubbleaero;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Bubble Wand dashes you forward. The Golden Bubble lets you fly in the Aero world. */
public class ToolItem extends Item {
    private final boolean golden;

    public ToolItem(Properties properties, boolean golden) {
        super(properties);
        this.golden = golden;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.getCooldowns().addCooldown(this, 40);
        if (golden) {
            if (!level.isClientSide && level.dimension() == BubbleItem.AERO) {
                player.getAbilities().mayfly = true;
                player.getPersistentData().putBoolean("bubbleaero_fly", true);
                player.onUpdateAbilities();
            }
        } else {
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(look.x * 1.4, look.y * 0.9 + 0.3, look.z * 1.4);
            if (!level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
                Goals.award(player, "wand");
            }
        }
        if (level instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getY() + 1, player.getZ(), 40, 0.6, 0.6, 0.6, 0.05);
            level.playSound(null, player.blockPosition(), SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.PLAYERS, 1, 1.4F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
