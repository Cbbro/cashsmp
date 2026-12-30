package com.bubbleaero.entity;

import com.bubbleaero.EntityTypes;
import com.bubbleaero.Goals;
import com.bubbleaero.ModContent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Frogs, helper bots, bunnies and snails. */
public class Walker extends PathfinderMob {
    private static final String[] GIFTS = {"bubble_tea", "star_donut", "cloud_candy", "orb_lamp", "speed_track",
            "sky_lift", "lagoon_roll", "rainbow_sherbet"};
    private int readyAt;

    public Walker(EntityType<? extends Walker> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 12.0D).add(Attributes.MOVEMENT_SPEED, 0.22D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, getType() == EntityTypes.GLOW_SNAIL.get() ? 0.35D : 0.8D));
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide) {
            // frogs and bunnies hop
            boolean hopper = getType() == EntityTypes.ECO_FROG.get() || getType() == EntityTypes.FLUFF_BUNNY.get();
            if (hopper && onGround() && !getNavigation().isDone() && random.nextInt(5) == 0) getJumpControl().jump();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (getType() == EntityTypes.HELPER_BOT.get()) {
            if (held.is(ModContent.itemOf("aero_coin"))) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                spawnAtLocation(new ItemStack(ModContent.itemOf(GIFTS[random.nextInt(GIFTS.length)])));
                playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.0F, 1.5F);
                Goals.award(player, "bot");
            } else {
                player.displayClientMessage(Component.literal("Helper Bot: One Aero Coin gets you a surprise!"), true);
            }
        } else if (getType() == EntityTypes.ECO_FROG.get()) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 3));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0));
            playSound(SoundEvents.FROG_AMBIENT, 1.0F, 1.2F);
            Goals.award(player, "frog");
        } else if (tickCount >= readyAt) {
            readyAt = tickCount + 600;
            boolean bunny = getType() == EntityTypes.FLUFF_BUNNY.get();
            spawnAtLocation(new ItemStack(ModContent.itemOf(bunny ? "fluff" : "glow_gel"), 1 + random.nextInt(3)));
            Goals.award(player, bunny ? "bunny" : "snail");
        }
        return InteractionResult.CONSUME;
    }
}
