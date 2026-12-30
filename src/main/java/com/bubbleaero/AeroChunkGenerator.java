package com.bubbleaero;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Every block is a pure function of its position, so structures never break at chunk borders.
 */
public class AeroChunkGenerator extends ChunkGenerator {
    public static final Codec<AeroChunkGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
    ).apply(i, AeroChunkGenerator::new));

    private static final int SEA = 62;
    private static final int TOP = 160;

    public AeroChunkGenerator(BiomeSource source) {
        super(source);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private static int hash(int x, int z, int salt) {
        int h = x * 374761393 + z * 668265263 + salt * 1442695041;
        h = (h ^ (h >>> 13)) * 1274126177;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    /** City blocks repeat every 384 blocks; the first one is north of the arrival point. */
    private static boolean inCity(int x, int z) {
        int cx = Math.floorMod(x + 192, 384) - 192;
        int cz = Math.floorMod(z + 110 + 192, 384) - 192;
        return Math.abs(cx) < 56 && Math.abs(cz) < 40;
    }

    public static int groundHeight(int x, int z) {
        if (Math.abs(x) < 24 && Math.abs(z) < 24 || inCity(x, z)) return 66;
        double h = 66 + 4 * Math.sin(x / 37.0) * Math.cos(z / 29.0) + 3 * Math.sin((x + z) / 61.0);
        // winding streams
        double stream = Math.abs(Math.sin(x / 90.0 + Math.sin(z / 47.0)));
        if (stream < 0.09 && x * x + z * z > 2500) h = SEA - 3;
        return (int) Math.round(h);
    }

    private static BlockState blockAt(int x, int y, int z) {
        int ground = groundHeight(x, z);
        if (y == 0) return Blocks.BEDROCK.defaultBlockState();

        BlockState room = loungeAt(x, y, z);
        if (room != null) return room;

        if (y <= ground) {
            if (inCity(x, z) && y == ground) return ModContent.GLOSSY_TILE.get().defaultBlockState();
            if (y == ground) return ground < SEA ? Blocks.SAND.defaultBlockState() : ModContent.AERO_GRASS.get().defaultBlockState();
            return y > ground - 4 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState();
        }
        if (y <= SEA) return Blocks.WATER.defaultBlockState();

        BlockState state = towerAt(x, y, z);
        if (state == null) state = treeAt(x, y, z);
        if (state == null) state = skyBubbleAt(x, y, z);
        if (state == null) state = cloudAt(x, y, z);
        return state == null ? Blocks.AIR.defaultBlockState() : state;
    }

    private static BlockState towerAt(int x, int y, int z) {
        if (!inCity(x, z)) return null;
        int gx = Math.floorDiv(x, 16), gz = Math.floorDiv(z, 16);
        int lx = Math.floorMod(x, 16), lz = Math.floorMod(z, 16);
        int half = 3 + hash(gx, gz, 1) % 3;
        int dx = Math.abs(lx - 8), dz = Math.abs(lz - 8);
        if (!inCity(gx * 16 + 8, gz * 16 + 8)) return null;
        int height = 24 + hash(gx, gz, 2) % 50;
        int up = y - 66;
        if (up > height) {
            // spire
            return dx == 0 && dz == 0 && up <= height + 8 ? ModContent.CHROME.get().defaultBlockState() : null;
        }
        if (up > height * 3 / 4) half -= 1;
        if (dx > half || dz > half) return null;
        boolean shell = dx == half || dz == half;
        if (up == height || (dx == half && dz == half) || up % 5 == 0) return ModContent.CHROME.get().defaultBlockState();
        return shell ? ModContent.TOWER_GLASS.get().defaultBlockState() : null;
    }

    private static BlockState treeAt(int x, int y, int z) {
        int gx = Math.floorDiv(x, 9), gz = Math.floorDiv(z, 9);
        int tx = gx * 9 + 4, tz = gz * 9 + 4;
        // groves in bands, leaving open meadow between them
        if (hash(Math.floorDiv(tx, 54), Math.floorDiv(tz, 54), 3) % 3 != 0) return null;
        if (hash(gx, gz, 4) % 2 != 0 || inCity(tx, tz) || Math.abs(tx) < 32 && Math.abs(tz) < 32) return null;
        int ground = groundHeight(tx, tz);
        if (ground <= SEA) return null;
        int trunk = 3 + hash(gx, gz, 5) % 3;
        if (x == tx && z == tz && y <= ground + trunk) return ModContent.AERO_LOG.get().defaultBlockState();
        int dx = x - tx, dz = z - tz, dy = y - (ground + trunk + 1);
        if (dx * dx + dz * dz + dy * dy <= 10) {
            return ModContent.AERO_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        }
        return null;
    }

    /** Giant hollow glass bubbles floating in the sky. */
    private static BlockState skyBubbleAt(int x, int y, int z) {
        int gx = Math.floorDiv(x, 80), gz = Math.floorDiv(z, 80);
        if (hash(gx, gz, 6) % 3 != 0) return null;
        int r = 6 + hash(gx, gz, 7) % 7;
        double dx = x - (gx * 80 + 40), dz = z - (gz * 80 + 40), dy = y - (112 + hash(gx, gz, 8) % 16);
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return d <= r && d > r - 1.1 ? ModContent.AQUA_GLASS.get().defaultBlockState() : null;
    }

    private static BlockState cloudAt(int x, int y, int z) {
        if (y < 137 || y > 150) return null;
        int gx = Math.floorDiv(x, 64), gz = Math.floorDiv(z, 64);
        if (hash(gx, gz, 9) % 2 != 0) return null;
        for (int i = -1; i <= 1; i++) {
            double dx = (x - (gx * 64 + 32 + i * 9)) / 11.0;
            double dz = (z - (gz * 64 + 32)) / 9.0;
            double dy = (y - 141) / (i == 0 ? 7.0 : 4.0);
            if (y >= 140 && dx * dx + dy * dy + dz * dz <= 1) return ModContent.CLOUD.get().defaultBlockState();
        }
        return null;
    }

    /** The glowing aqua room, a short walk east of where you arrive. */
    private static BlockState loungeAt(int x, int y, int z) {
        if (x < 8 || x > 22 || z < -7 || z > 7 || y < 66 || y > 73) return null;
        BlockState air = Blocks.AIR.defaultBlockState();
        if (y == 66) {
            boolean rug = x >= 13 && x <= 17 && Math.abs(z) <= 2;
            return (rug ? ModContent.AERO_GRASS : ModContent.GLOSSY_TILE).get().defaultBlockState();
        }
        boolean wall = x == 8 || x == 22 || Math.abs(z) == 7;
        if (x == 8 && Math.abs(z) <= 1 && y <= 69) return air; // doorway
        if (y == 73) return ModContent.AQUA_GLASS.get().defaultBlockState();
        if (wall) return (y == 72 ? ModContent.CHROME : ModContent.AQUA_GLASS).get().defaultBlockState();
        // hanging jellyfish lamps
        if (y == 71 && (x == 12 || x == 18) && Math.abs(z) == 3) return ModContent.JELLY_LAMP.get().defaultBlockState();
        if (y == 72 && (x == 12 || x == 18) && Math.abs(z) == 3) return ModContent.CHROME.get().defaultBlockState();
        // desk with glowing console
        if (x == 20 && Math.abs(z) <= 4) {
            if (y == 67) return (z == 0 ? ModContent.AERO_CONSOLE : ModContent.CHROME).get().defaultBlockState();
            if (y == 68 && Math.abs(z) == 3) return ModContent.AERO_CONSOLE.get().defaultBlockState();
        }
        return air;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                        StructureManager structures, ChunkAccess chunk) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Heightmap floor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int x = chunk.getPos().getMinBlockX() + lx;
                int z = chunk.getPos().getMinBlockZ() + lz;
                for (int y = 0; y < TOP; y++) {
                    BlockState state = blockAt(x, y, z);
                    if (state.isAir()) continue;
                    chunk.setBlockState(pos.set(x, y, z), state, false);
                    floor.update(lx, y, lz, state);
                    surface.update(lx, y, lz, state);
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return Math.max(groundHeight(x, z), SEA) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        BlockState[] column = new BlockState[TOP];
        for (int y = 0; y < TOP; y++) column[y] = blockAt(x, y, z);
        return new NoiseColumn(0, column);
    }

    @Override
    public void applyCarvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes,
                             StructureManager structures, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk) {
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return SEA;
    }

    @Override
    public int getMinY() {
        return 0;
    }
}
