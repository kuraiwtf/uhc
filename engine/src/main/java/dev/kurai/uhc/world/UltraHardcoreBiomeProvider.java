package dev.kurai.uhc.world;

import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public final class UltraHardcoreBiomeProvider extends BiomeProvider {

    private final WorldGenerationSettings settings;

    private volatile @Nullable SimplexOctaveGenerator noise;

    public UltraHardcoreBiomeProvider(final WorldGenerationSettings settings) {
        this.settings = settings;
    }

    @Override
    public Biome getBiome(final WorldInfo worldInfo, final int x, final int y, final int z) {
        final long distanceSquared = (long) x * x + (long) z * z;
        for (final WorldGenerationSettings.BiomeRing ring : this.settings.rings()) {
            if (distanceSquared < (long) ring.radius() * ring.radius()) {
                return ring.biome();
            }
        }

        final List<Biome> outerBiomes = this.settings.outerBiomes();
        final double value = this.noise(worldInfo).noise(x, z, 0.5, 0.5, true);
        final int index = (int) ((value + 1) / 2 * outerBiomes.size());
        return outerBiomes.get(Math.clamp(index, 0, outerBiomes.size() - 1));
    }

    @Override
    public List<Biome> getBiomes(final WorldInfo worldInfo) {
        return Stream.concat(
                        this.settings.rings().stream().map(WorldGenerationSettings.BiomeRing::biome),
                        this.settings.outerBiomes().stream())
                .distinct()
                .toList();
    }

    private SimplexOctaveGenerator noise(final WorldInfo worldInfo) {
        SimplexOctaveGenerator generator = this.noise;
        if (generator == null) {
            generator = new SimplexOctaveGenerator(worldInfo.getSeed(), 2);
            generator.setScale(1 / this.settings.outerBiomeScale());
            this.noise = generator;
        }
        return generator;
    }
}
