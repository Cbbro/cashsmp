package com.bubbleaero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Every block that does something. */
public class FunBlock extends Block {
    public enum Kind { CLOUD, LIFT, BOUNCE, SPEED, FOUNTAIN, CHIME, PRIZE, BUBBLER, VENDING, SPA }

    private static final String[] SNACKS = {"aqua_soda", "bubble_tea", "peach_fizz", "melon_smoothie", "lime_jelly",
            "cloud_candy", "star_donut", "glow_tart", "lagoon_roll", "bamboo_bun", "rainbow_sherbet"};
    private static final String[] PRIZES = {"rainbow_block", "bubble_wand", "star_donut", "orb_lamp", "pearl_block",
            "bounce_pad", "speed_track", "chime_block", "aurora_block", "lucky_clover"};

    private final Kind kind;

    public FunBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        // clouds and bounce pads are soft
        if (kind != Kind.CLOUD && kind != Kind.BOUNCE && kind != Kind.LIFT) {
            super.fallOn(level, state, pos, entity, distance);
        }
    }

    @Override
    public void updateEntityAfterFallOn(net.minecraft.world.level.BlockGetter level, Entity entity) {
        if (kind == Kind.BOUNCE && !entity.isSuppressingBounce()) {
            Vec3 v = entity.getDeltaMovement();
            entity.setDeltaMovement(v.x, 1.25, v.z);
        } else {
            super.updateEntityAfterFallOn(level, entity);
        }
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!(entity instanceof Player player)) return;
        if (kind == Kind.SPEED) {
            if (!level.isClientSide) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 3));
                Goals.award(player, "speed");
            }
        } else if (kind == Kind.BOUNCE) {
            if (level.isClientSide) {
                if (!player.isShiftKeyDown() && player.getDeltaMovement().y <= 0) {
                    Vec3 v = player.getDeltaMovement();
                    player.setDeltaMovement(v.x, 1.25, v.z);
                }
            } else {
                Goals.award(player, "bounce");
            }
        } else if (kind == Kind.LIFT && player instanceof ServerPlayer p && !p.isOnPortalCooldown()) {
            lift(p, (ServerLevel) level, pos);
        }
    }

    private void lift(ServerPlayer p, ServerLevel level, BlockPos pos) {
        BlockPos target = null;
        if (pos.getY() >= AeroStructures.CLOUD_Y) {
            // going down: first solid block below the cloud layer
            for (int y = AeroStructures.CLOUD_Y - 12; y > level.getMinBuildHeight(); y--) {
                BlockPos at = new BlockPos(pos.getX(), y, pos.getZ());
                if (level.getBlockState(at).is(this)) {
                    target = at;
                    break;
                }
            }
        } else {
            for (int y = pos.getY() + 3; y < level.getMaxBuildHeight(); y++) {
                BlockPos at = new BlockPos(pos.getX(), y, pos.getZ());
                if (level.getBlockState(at).is(this)) {
                    target = at;
                    break;
                }
            }
        }
        if (target == null) {
            p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 6));
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0));
        } else {
            p.teleportTo(level, target.getX() + 1.5, target.getY() + 1, target.getZ() + 0.5, p.getYRot(), p.getXRot());
            level.playSound(null, target, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.BLOCKS, 1, 1.6F);
            if (target.getY() >= AeroStructures.CLOUD_Y) Goals.award(p, "cloud");
        }
        p.setPortalCooldown();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (kind == Kind.CLOUD || kind == Kind.LIFT || kind == Kind.BOUNCE || kind == Kind.SPEED) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ServerLevel server = (ServerLevel) level;
        ItemStack held = player.getItemInHand(hand);
        double x = pos.getX() + 0.5, y = pos.getY() + 1.1, z = pos.getZ() + 0.5;
        switch (kind) {
            case FOUNTAIN -> {
                if (!pay(player, held, "a wish")) return InteractionResult.CONSUME;
                var wishes = new net.minecraft.world.effect.MobEffect[]{MobEffects.LUCK, MobEffects.REGENERATION,
                        MobEffects.MOVEMENT_SPEED, MobEffects.JUMP, MobEffects.ABSORPTION};
                player.addEffect(new MobEffectInstance(wishes[level.random.nextInt(wishes.length)], 1200, 1));
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 30, 0.6, 0.6, 0.6, 0);
                Goals.award(player, "wish");
            }
            case CHIME -> {
                float pitch = 0.6F + level.random.nextInt(8) * 0.15F;
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 2, pitch);
                server.sendParticles(ParticleTypes.NOTE, x, y, z, 1, 0, 0, 0, 1);
                Goals.award(player, "chime");
            }
            case PRIZE -> {
                if (!pay(player, held, "a prize")) return InteractionResult.CONSUME;
                Block.popResource(level, pos.above(), new ItemStack(ModContent.itemOf(PRIZES[level.random.nextInt(PRIZES.length)])));
                server.sendParticles(ParticleTypes.FIREWORK, x, y, z, 30, 0.2, 0.2, 0.2, 0.1);
                Goals.award(player, "prize");
            }
            case VENDING -> {
                // one free snack a minute, or pay a coin any time
                long now = level.getGameTime();
                if (now >= player.getPersistentData().getLong("bubbleaero_snack")) {
                    player.getPersistentData().putLong("bubbleaero_snack", now + 1200);
                } else if (!pay(player, held, "another snack")) {
                    return InteractionResult.CONSUME;
                }
                Block.popResource(level, pos.above(), new ItemStack(ModContent.itemOf(SNACKS[level.random.nextInt(SNACKS.length)])));
                Goals.award(player, "vending");
            }
            case BUBBLER -> {
                server.sendParticles(ParticleTypes.BUBBLE_POP, x, y + 1, z, 200, 2, 1.5, 2, 0.02);
                level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 2, 1);
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 200, 1));
                Goals.award(player, "bubbler");
            }
            case SPA -> {
                player.heal(20);
                player.removeAllEffects();
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
                server.sendParticles(ParticleTypes.HEART, x, y, z, 8, 0.5, 0.5, 0.5, 0);
                Goals.award(player, "spa");
            }
            default -> {
            }
        }
        return InteractionResult.CONSUME;
    }

    private static boolean pay(Player player, ItemStack held, String what) {
        if (held.is(ModContent.itemOf("aero_coin"))) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            return true;
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("Hold an Aero Coin for " + what + "."), true);
        return false;
    }
}
