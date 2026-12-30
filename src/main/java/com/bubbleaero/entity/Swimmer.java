package com.bubbleaero.entity;

import com.bubbleaero.Goals;
import com.bubbleaero.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Koi and dolphins. */
public class Swimmer extends WaterAnimal {
    private Vec3 goal;

    public Swimmer(EntityType<? extends Swimmer> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!isInWater()) return;
        if (goal == null || random.nextInt(50) == 0 || position().distanceToSqr(goal) < 1.0D) {
            BlockPos to = blockPosition().offset(random.nextInt(13) - 6, random.nextInt(3) - 1, random.nextInt(13) - 6);
            goal = level().getFluidState(to).is(FluidTags.WATER) ? Vec3.atCenterOf(to) : position();
        }
        Vec3 push = goal.subtract(position()).normalize().scale(0.015D);
        setDeltaMovement(getDeltaMovement().scale(0.92D).add(push));
        Vec3 move = getDeltaMovement();
        if (move.horizontalDistanceSqr() > 1.0E-5) {
            setYRot((float) (Math.atan2(move.z, move.x) * 180.0D / Math.PI) - 90.0F);
            yBodyRot = getYRot();
        }
    }

    @Override
    public void travel(Vec3 input) {
        if (isEffectiveAi() && isInWater()) {
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        } else {
            super.travel(input);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModContent.itemOf("lagoon_roll"))) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 2400, 0));
            spawnAtLocation(new ItemStack(ModContent.itemOf("aero_coin"), 3));
            Goals.award(player, "dolphin");
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
}
