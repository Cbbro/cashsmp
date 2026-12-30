package com.bubbleaero.entity;

import com.bubbleaero.EntityTypes;
import com.bubbleaero.Goals;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Butterflies, jellies and bubble sprites drift around in the air. */
public class Flyer extends AmbientCreature {
    private Vec3 goal;

    public Flyer(EntityType<? extends Flyer> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0D);
    }

    /** How fast it pushes itself along. */
    protected double speed() {
        return 0.012D;
    }

    protected int hover() {
        return 6;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (goal == null || random.nextInt(80) == 0 || position().distanceToSqr(goal) < 2.0D) {
            double y = getY() + random.nextInt(7) - 3;
            if (level().isEmptyBlock(blockPosition().below(hover()))) y = getY() - 3;
            goal = new Vec3(getX() + random.nextInt(17) - 8, y, getZ() + random.nextInt(17) - 8);
        }
        steer(goal, speed());
    }

    protected void steer(Vec3 target, double force) {
        Vec3 push = target.subtract(position()).normalize().scale(force);
        setDeltaMovement(getDeltaMovement().scale(0.9D).add(push));
        Vec3 move = getDeltaMovement();
        setYRot((float) (Math.atan2(move.z, move.x) * 180.0D / Math.PI) - 90.0F);
        yBodyRot = getYRot();
    }

    @Override
    public void playerTouch(Player player) {
        if (getType() == EntityTypes.BUBBLE_SPRITE.get() && !level().isClientSide && tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 200, 2));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0));
            Goals.award(player, "sprite");
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            if (getType() == EntityTypes.SKY_JELLY.get()) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
            } else if (getType() == EntityTypes.BUTTERFLY.get()) {
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 1200, 0));
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }
}
