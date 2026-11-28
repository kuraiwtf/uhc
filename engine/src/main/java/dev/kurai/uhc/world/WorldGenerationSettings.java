package dev.kurai.uhc.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record WorldGenerationSettings(
        List<BiomeRing> rings,
        List<Biome> outerBiomes,
        double outerBiomeScale,
        boolean removeWater,
        CaveStyle caveStyle,
        int caveRarity,
        int ravineRarity,
        int lavaLevel,
        int waterLakeChance,
        int waterSprings,
        int lavaSprings,
        List<OreSettings> ores,
        boolean removeRoofedForestMushrooms,
        int roofedForestExtraTrees,
        Set<String> structures
) {

    public enum CaveStyle {
        LEGACY,
        MODERN
    }

    public record BiomeRing(Biome biome, int radius) {
    }

    public record OreSettings(Material material, Material deepslateMaterial, int veins, int size,
                              int minY, int maxY, boolean triangular) {
    }

    public static WorldGenerationSettings load(final ConfigurationSection section) {
        final Registry<Biome> biomes = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);

        final List<BiomeRing> rings = new ArrayList<>();
        for (final var ring : section.getMapList("biomes.rings")) {
            rings.add(new BiomeRing(
                    resolve(biomes, String.valueOf(ring.get("biome")), "biome"),
                    ((Number) ring.get("radius")).intValue()));
        }
        final List<Biome> outerBiomes = section.getStringList("biomes.outer").stream()
                .map(name -> resolve(biomes, name, "biome"))
                .toList();
        if (outerBiomes.isEmpty()) {
            throw new IllegalArgumentException("world-generation.biomes.outer must not be empty");
        }

        final List<OreSettings> ores = new ArrayList<>();
        final ConfigurationSection oreSection = section.getConfigurationSection("ores");
        if (oreSection != null) {
            for (final String name : oreSection.getKeys(false)) {
                final ConfigurationSection ore = oreSection.getConfigurationSection(name);
                if (ore == null) {
                    continue;
                }
                final int minY = ore.getInt("min-y");
                final int maxY = ore.getInt("max-y");
                if (maxY <= minY) {
                    throw new IllegalArgumentException("Ore " + name + ": max-y must be greater than min-y");
                }
                final Material block = material(ore.getString("block", name + "_ore"));
                final String deepslateName = ore.getString("deepslate-block", "deepslate_" + name + "_ore");
                final Material deepslateBlock = Material.matchMaterial(deepslateName);
                ores.add(new OreSettings(
                        block,
                        deepslateBlock == null ? block : deepslateBlock,
                        ore.getInt("veins"),
                        ore.getInt("size"),
                        minY,
                        maxY,
                        "triangular".equalsIgnoreCase(ore.getString("distribution", "uniform"))));
            }
        }

        final Set<String> structures = section.getStringList("structures").stream()
                .map(name -> key(name).asString())
                .collect(Collectors.toUnmodifiableSet());

        return new WorldGenerationSettings(
                List.copyOf(rings),
                outerBiomes,
                section.getDouble("biomes.outer-scale", 256),
                section.getBoolean("remove-water", true),
                caveStyle(section.getString("caves.style", "legacy")),
                section.getInt("caves.rarity", 3),
                section.getInt("caves.ravine-rarity", 50),
                section.getInt("caves.lava-level", 10),
                section.getInt("features.water-lake-chance", 4),
                section.getInt("features.water-springs", 50),
                section.getInt("features.lava-springs", 20),
                List.copyOf(ores),
                section.getBoolean("roofed-forest.remove-mushrooms", true),
                section.getInt("roofed-forest.extra-trees", 16),
                structures);
    }

    private static CaveStyle caveStyle(final String name) {
        return switch (name.toLowerCase()) {
            case "legacy", "1.8" -> CaveStyle.LEGACY;
            case "modern", "1.20" -> CaveStyle.MODERN;
            default -> throw new IllegalArgumentException(
                    "Unknown cave style in world-generation: " + name + " (expected legacy or modern)");
        };
    }

    private static <T extends Keyed> T resolve(final Registry<T> registry, final String name, final String type) {
        final T value = registry.get(key(name));
        if (value == null) {
            throw new IllegalArgumentException("Unknown " + type + " in world-generation: " + name);
        }
        return value;
    }

    private static NamespacedKey key(final String name) {
        final NamespacedKey key = NamespacedKey.fromString(name.toLowerCase());
        if (key == null) {
            throw new IllegalArgumentException("Invalid key in world-generation: " + name);
        }
        return key;
    }

    private static Material material(final String name) {
        final Material material = Material.matchMaterial(name);
        if (material == null) {
            throw new IllegalArgumentException("Unknown block in world-generation: " + name);
        }
        return material;
    }
}
