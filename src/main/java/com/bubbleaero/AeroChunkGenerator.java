package com.bubbleaero;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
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

public class AeroChunkGenerator extends ChunkGenerator {
    public static final Codec<AeroChunkGenerator> CODEC = RecordCodecBuilder.create(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
    ).apply(i, AeroChunkGenerator::new));

    public AeroChunkGenerator(BiomeSource source) {
        super(source);
    }

    public static int groundHeight(int x, int z) {
        return AeroStructures.ground(x, z);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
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
                int ground = AeroStructures.ground(x, z);
                for (int y = 0; y < AeroStructures.TOP; y++) {
                    BlockState state = AeroStructures.blockAt(x, y, z, ground);
                    if (state.isAir()) continue;
                    chunk.setBlockState(pos.set(x, y, z), state, false);
                    floor.update(lx, y, lz, state);
                    surface.update(lx, y, lz, state);
                    if (state.is(Blocks.CHEST)) {
                        ChestBlockEntity chest = new ChestBlockEntity(pos.immutable(), state);
                        chest.setLootTable(new ResourceLocation(BubbleAero.MODID,
                                "chests/" + AeroStructures.lootAt(x, y, z)), pos.asLong());
                        chunk.setBlockEntity(chest);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        ChunkPos center = region.getCenter();
        var biome = region.getBiome(center.getWorldPosition().atY(region.getMaxBuildHeight() - 1));
        RandomSource random = RandomSource.create(region.getSeed() ^ center.toLong());
        NaturalSpawner.spawnMobsForChunkGeneration(region, biome, center, random);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return Math.max(AeroStructures.ground(x, z), AeroStructures.SEA) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        int ground = AeroStructures.ground(x, z);
        BlockState[] column = new BlockState[AeroStructures.TOP];
        for (int y = 0; y < column.length; y++) column[y] = AeroStructures.blockAt(x, y, z, ground);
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
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
    }

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return AeroStructures.SEA;
    }

    @Override
    public int getMinY() {
        return 0;
    }
}
