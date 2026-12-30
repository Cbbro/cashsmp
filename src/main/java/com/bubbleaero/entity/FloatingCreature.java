package com.bubbleaero.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A gentle creature that drifts around in the air. */
public class FloatingCreature extends AmbientCreature {
    private Vec3 goal;

    public FloatingCreature(EntityType<? extends FloatingCreature> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 6.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (goal == null || random.nextInt(80) == 0 || position().distanceToSqr(goal) < 1.0D) {
            double y = getY() + random.nextInt(7) - 3;
            // stay close to the ground so players can see them
            BlockPos below = blockPosition().below(6);
            if (level().isEmptyBlock(below)) y = getY() - 3;
            goal = new Vec3(getX() + random.nextInt(13) - 6, y, getZ() + random.nextInt(13) - 6);
        }
        Vec3 push = goal.subtract(position()).normalize().scale(0.012D);
        setDeltaMovement(getDeltaMovement().scale(0.9D).add(push));
        Vec3 move = getDeltaMovement();
        setYRot((float) (Math.atan2(move.z, move.x) * 180.0D / Math.PI) - 90.0F);
        yBodyRot = getYRot();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }
}
