package com.bubbleaero.entity;

import com.bubbleaero.Goals;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A huge friendly sky whale. Right click to ride, look to steer, sneak to get off. */
public class Whale extends Flyer {
    public Whale(EntityType<? extends Whale> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 60.0D);
    }

    @Override
    protected int hover() {
        return 30;
    }

    @Override
    protected void customServerAiStep() {
        if (getFirstPassenger() instanceof Player rider) {
            Vec3 look = rider.getLookAngle();
            steer(position().add(look.scale(10)), 0.035D);
        } else {
            super.customServerAiStep();
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isVehicle() || player.isSecondaryUseActive()) return InteractionResult.PASS;
        if (!level().isClientSide && player.startRiding(this)) Goals.award(player, "whale");
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide && passenger instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0));
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        return getBbHeight() * 0.9;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isVehicle() && distance > 16384;
    }
}
