package dev.kurai.uhc.util;

import dev.kurai.uhc.menu.rules.ore.OreType;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.bukkit.Material.*;

public final class Ores {

    private static final List<Tag<Material>> ORE_TAGS = List.of(
            Tag.COAL_ORES,
            Tag.IRON_ORES,
            Tag.COPPER_ORES,
            Tag.GOLD_ORES,
            Tag.REDSTONE_ORES,
            Tag.LAPIS_ORES,
            Tag.DIAMOND_ORES,
            Tag.EMERALD_ORES);

    private static final Set<Material> STANDALONE_ORES = Set.of(NETHER_QUARTZ_ORE, ANCIENT_DEBRIS);

    private static final Map<Material, Material> SMELTING = Map.ofEntries(
            Map.entry(RAW_IRON, IRON_INGOT),
            Map.entry(RAW_GOLD, GOLD_INGOT),
            Map.entry(RAW_COPPER, COPPER_INGOT),
            Map.entry(IRON_ORE, IRON_INGOT),
            Map.entry(DEEPSLATE_IRON_ORE, IRON_INGOT),
            Map.entry(GOLD_ORE, GOLD_INGOT),
            Map.entry(DEEPSLATE_GOLD_ORE, GOLD_INGOT),
            Map.entry(NETHER_GOLD_ORE, GOLD_INGOT),
            Map.entry(COPPER_ORE, COPPER_INGOT),
            Map.entry(DEEPSLATE_COPPER_ORE, COPPER_INGOT),
            Map.entry(COAL_ORE, COAL),
            Map.entry(DEEPSLATE_COAL_ORE, COAL),
            Map.entry(REDSTONE_ORE, REDSTONE),
            Map.entry(DEEPSLATE_REDSTONE_ORE, REDSTONE),
            Map.entry(LAPIS_ORE, LAPIS_LAZULI),
            Map.entry(DEEPSLATE_LAPIS_ORE, LAPIS_LAZULI),
            Map.entry(DIAMOND_ORE, DIAMOND),
            Map.entry(DEEPSLATE_DIAMOND_ORE, DIAMOND),
            Map.entry(EMERALD_ORE, EMERALD),
            Map.entry(DEEPSLATE_EMERALD_ORE, EMERALD),
            Map.entry(NETHER_QUARTZ_ORE, QUARTZ),
            Map.entry(ANCIENT_DEBRIS, NETHERITE_SCRAP));

    private Ores() {}

    public static boolean isOre(final Material material) {
        return STANDALONE_ORES.contains(material) || ORE_TAGS.stream().anyMatch(tag -> tag.isTagged(material));
    }

    public static boolean isSameOre(final Material first, final Material second) {
        return first == second
                || ORE_TAGS.stream().anyMatch(tag -> tag.isTagged(first) && tag.isTagged(second));
    }

    public static @Nullable Material smelt(final Material material) {
        return SMELTING.get(material);
    }

    public static @Nullable OreType limitedType(final Material material) {
        if (Tag.IRON_ORES.isTagged(material)) {
            return OreType.IRON;
        }
        if (material == GOLD_ORE || material == DEEPSLATE_GOLD_ORE) {
            return OreType.GOLD;
        }
        if (Tag.DIAMOND_ORES.isTagged(material)) {
            return OreType.DIAMOND;
        }
        return null;
    }
}
