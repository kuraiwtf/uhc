package dev.kurai.uhc.world;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.List;
import java.util.Random;

public final class UltraHardcoreChunkGenerator extends ChunkGenerator {

    private static final int BEDROCK_LAYERS = 5;

    private final WorldGenerationSettings settings;
    private final BiomeProvider biomeProvider;

    public UltraHardcoreChunkGenerator(final WorldGenerationSettings settings) {
        this.settings = settings;
        this.biomeProvider = new UltraHardcoreBiomeProvider(settings);
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(final WorldInfo worldInfo) {
        return this.biomeProvider;
    }

    @Override
    public void generateNoise(final WorldInfo worldInfo, final Random random, final int chunkX, final int chunkZ,
                              final ChunkData chunkData) {
        final boolean removeWater = this.settings.removeWater();
        final boolean legacyCaves = this.settings.caveStyle() == WorldGenerationSettings.CaveStyle.LEGACY;
        if (!removeWater && !legacyCaves) {
            return;
        }
        final int bottom = legacyCaves ? Math.max(0, chunkData.getMinHeight()) : chunkData.getMinHeight();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                boolean underground = false;
                for (int y = chunkData.getMaxHeight() - 1; y >= bottom; y--) {
                    final Material type = chunkData.getType(x, y, z);
                    if ((removeWater && type == Material.WATER) || (legacyCaves && underground && isEmpty(type))) {
                        chunkData.setBlock(x, y, z, Material.STONE);
                        underground = true;
                    } else if (!isEmpty(type)) {
                        underground = true;
                    }
                }
            }
        }
    }

    @Override
    public void generateCaves(final WorldInfo worldInfo, final Random random, final int chunkX, final int chunkZ,
                              final ChunkData chunkData) {
        if (this.settings.caveStyle() == WorldGenerationSettings.CaveStyle.LEGACY) {
            LegacyCarvers.carve(worldInfo.getSeed(), this.settings.caveRarity(), this.settings.ravineRarity(),
                    chunkX, chunkZ, chunkData);
        }

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 1; y <= this.settings.lavaLevel(); y++) {
                    if (chunkData.getType(x, y, z).isAir()) {
                        chunkData.setBlock(x, y, z, Material.LAVA);
                    }
                }
            }
        }
    }

    private static boolean isEmpty(final Material material) {
        return material.isAir() || material == Material.WATER || material == Material.LAVA;
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(final World world) {
        final boolean legacyCaves = this.settings.caveStyle() == WorldGenerationSettings.CaveStyle.LEGACY;
        final int bottom = legacyCaves ? 0 : world.getMinHeight();
        final LegacyOrePopulator ores = new LegacyOrePopulator(this.settings.ores(), bottom);
        final LegacyFeaturePopulator features = new LegacyFeaturePopulator(this.settings, bottom);
        final RoofedForestPopulator roofedForest = new RoofedForestPopulator(this.settings);
        return legacyCaves
                ? List.of(new BedrockFloorPopulator(), ores, features, roofedForest)
                : List.of(ores, features, roofedForest);
    }

    @Override
    public boolean shouldGenerateNoise() {
        return true;
    }

    @Override
    public boolean shouldGenerateSurface() {
        return true;
    }

    @Override
    public boolean shouldGenerateCaves() {
        return this.settings.caveStyle() == WorldGenerationSettings.CaveStyle.MODERN;
    }

    @Override
    public boolean shouldGenerateDecorations() {
        return true;
    }

    @Override
    public boolean shouldGenerateMobs() {
        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return true;
    }

    private static final class BedrockFloorPopulator extends BlockPopulator {

        @Override
        public void populate(final WorldInfo worldInfo, final Random random, final int chunkX, final int chunkZ,
                             final LimitedRegion region) {
            final int baseX = chunkX << 4;
            final int baseZ = chunkZ << 4;
            for (int x = baseX; x < baseX + 16; x++) {
                for (int z = baseZ; z < baseZ + 16; z++) {
                    for (int y = worldInfo.getMinHeight(); y < 0; y++) {
                        region.setType(x, y, z, Material.AIR);
                    }
                    for (int y = 0; y < BEDROCK_LAYERS; y++) {
                        if (y == 0 || random.nextInt(BEDROCK_LAYERS) >= y) {
                            region.setType(x, y, z, Material.BEDROCK);
                        }
                    }
                }
            }
        }
    }
}
