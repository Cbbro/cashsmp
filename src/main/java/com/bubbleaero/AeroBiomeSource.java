package com.bubbleaero;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.List;
import java.util.stream.Stream;

public class AeroBiomeSource extends BiomeSource {
    public static final Codec<AeroBiomeSource> CODEC = RecordCodecBuilder.create(i -> i.group(
            Biome.CODEC.fieldOf("meadow").forGetter(s -> s.biomes.get(0)),
            Biome.CODEC.fieldOf("metropolis").forGetter(s -> s.biomes.get(1)),
            Biome.CODEC.fieldOf("lagoon").forGetter(s -> s.biomes.get(2)),
            Biome.CODEC.fieldOf("grove").forGetter(s -> s.biomes.get(3)),
            Biome.CODEC.fieldOf("bloom").forGetter(s -> s.biomes.get(4))
    ).apply(i, AeroBiomeSource::new));

    private final List<Holder<Biome>> biomes;

    public AeroBiomeSource(Holder<Biome> meadow, Holder<Biome> metropolis, Holder<Biome> lagoon,
                           Holder<Biome> grove, Holder<Biome> bloom) {
        biomes = List.of(meadow, metropolis, lagoon, grove, bloom);
    }

    @Override
    protected Codec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return biomes.stream();
    }

    @Override
    public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
        return biomes.get(AeroStructures.biome(x << 2, z << 2));
    }
}
