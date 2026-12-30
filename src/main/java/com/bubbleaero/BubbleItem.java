package com.bubbleaero;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right click: go to the Aero world. Right click again there: go back. */
public class BubbleItem extends Item {
    public static final ResourceKey<Level> AERO = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation(BubbleAero.MODID, "aero"));
    private static final String RETURN_TAG = "bubbleaero_return";

    public BubbleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p && !player.isPassenger()) {
            player.getCooldowns().addCooldown(this, 60);
            if (level.dimension() == AERO) goBack(p);
            else goToAero(p);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void goToAero(ServerPlayer player) {
        ServerLevel target = player.server.getLevel(AERO);
        if (target == null) return;

        CompoundTag back = new CompoundTag();
        back.putString("dim", player.level().dimension().location().toString());
        back.putDouble("x", player.getX());
        back.putDouble("y", player.getY());
        back.putDouble("z", player.getZ());
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(RETURN_TAG, back);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);

        // find free space, in case something was built on the arrival point
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(0, AeroChunkGenerator.groundHeight(0, 0) + 1, 0);
        target.getChunk(0, 0);
        while (pos.getY() < 250 && (!target.getBlockState(pos).getCollisionShape(target, pos).isEmpty()
                || !target.getBlockState(pos.above()).getCollisionShape(target, pos.above()).isEmpty())) {
            pos.move(0, 1, 0);
        }
        send(player, target, 0.5, pos.getY(), 0.5);
        Goals.award(player, "enter");
    }

    private void goBack(ServerPlayer player) {
        CompoundTag back = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(RETURN_TAG);
        ServerLevel target = null;
        if (back.contains("dim")) {
            target = player.server.getLevel(ResourceKey.create(Registries.DIMENSION,
                    new ResourceLocation(back.getString("dim"))));
        }
        if (target == null) {
            target = player.server.overworld();
            var spawn = target.getSharedSpawnPos();
            send(player, target, spawn.getX() + 0.5, spawn.getY() + 1, spawn.getZ() + 0.5);
        } else {
            send(player, target, back.getDouble("x"), back.getDouble("y"), back.getDouble("z"));
        }
    }

    private void send(ServerPlayer player, ServerLevel target, double x, double y, double z) {
        player.teleportTo(target, x, y, z, player.getYRot(), player.getXRot());
        player.fallDistance = 0;
        target.playSound(null, x, y, z, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
