package com.bubbleaero;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/** Only runs in the automated build (BUBBLEAERO_SMOKE is set): loads the world and pokes it. */
@Mod.EventBusSubscriber(modid = BubbleAero.MODID)
public class SmokeTest {
    private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static final boolean ON = System.getenv("BUBBLEAERO_SMOKE") != null;
    private static final List<Mob> MOBS = new ArrayList<>();
    private static int ticks;

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (!ON || event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = event.getServer();
        ticks++;
        try {
            if (ticks == 20) setup(server);
            if (ticks == 300) {
                for (Mob m : MOBS) {
                    LOG.info("SMOKE mob {} alive={} at {}", m.getType(), m.isAlive(), m.blockPosition());
                }
                LOG.info("SMOKE DONE");
                server.halt(false);
            }
        } catch (Throwable t) {
            LOG.error("SMOKE FAIL", t);
            server.halt(false);
        }
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new IllegalStateException(what);
        LOG.info("SMOKE ok: {}", what);
    }

    private static void setup(MinecraftServer server) {
        ServerLevel level = server.getLevel(BubbleItem.AERO);
        check(level != null, "dimension exists");
        long goals = server.getAdvancements().getAllAdvancements().stream()
                .filter(a -> a.getId().getNamespace().equals(BubbleAero.MODID)).count();
        check(goals == 31, "31 advancements loaded, got " + goals);
        long recipes = server.getRecipeManager().getRecipes().stream()
                .filter(r -> r.getId().getNamespace().equals(BubbleAero.MODID)).count();
        check(recipes == 12, "12 recipes loaded, got " + recipes);

        int[][] spots = {{0, 0}, {16, 0}, {11, -253}, {256, 0}, {-256, 0}, {0, 256}};
        for (int[] s : spots) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) level.setChunkForced((s[0] >> 4) + dx, (s[1] >> 4) + dz, true);
            }
            var biome = level.getBiome(new BlockPos(s[0], 80, s[1])).unwrapKey().orElseThrow().location();
            LOG.info("SMOKE biome at {},{} = {}", s[0], s[1], biome);
        }
        chest(level, new BlockPos(10, 67, 6));
        int sky = 28;
        level.getChunk((sky + 7) >> 4, sky >> 4);
        chest(level, new BlockPos(sky + 7, AeroStructures.CLOUD_Y + 1, sky));
        check(level.getBlockState(new BlockPos(sky, AeroStructures.CLOUD_Y, sky)).is(ModContent.get("sky_lift")), "cloud lift");

        for (RegistryObject<net.minecraft.world.entity.EntityType<?>> type : ModContent.ENTITIES.getEntries()) {
            var entity = type.get().create(level);
            check(entity instanceof Mob, "creates " + type.getId());
            Mob mob = (Mob) entity;
            mob.moveTo(0.5, 72, 4.5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.COMMAND, null, null);
            mob.setPersistenceRequired();
            check(level.addFreshEntity(mob), "spawns " + type.getId());
            MOBS.add(mob);
        }
        for (RegistryObject<net.minecraft.world.level.block.Block> block : ModContent.BLOCKS.getEntries()) {
            ResourceLocation table = block.get().getLootTable();
            check(server.getLootData().getLootTable(table) != net.minecraft.world.level.storage.loot.LootTable.EMPTY,
                    "drops " + block.getId().getPath());
        }
    }

    private static void chest(ServerLevel level, BlockPos pos) {
        level.getChunkAt(pos);
        check(level.getBlockEntity(pos) instanceof ChestBlockEntity, "chest at " + pos);
        ChestBlockEntity chest = (ChestBlockEntity) level.getBlockEntity(pos);
        chest.unpackLootTable(null);
        check(!chest.isEmpty(), "chest has loot at " + pos);
    }
}
