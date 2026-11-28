package dev.kurai.uhc.world;

import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.block.Biome;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

final class RoofedForestPopulator extends BlockPopulator {

    private static final int MARGIN = 4;

    private static final Set<Material> MUSHROOMS = EnumSet.of(
            Material.RED_MUSHROOM_BLOCK, Material.BROWN_MUSHROOM_BLOCK, Material.MUSHROOM_STEM,
            Material.RED_MUSHROOM, Material.BROWN_MUSHROOM
    );

    private static final Set<Material> SOIL = EnumSet.of(
            Material.GRASS_BLOCK, Material.DIRT, Material.PODZOL, Material.COARSE_DIRT
    );

    private final boolean removeMushrooms;
    private final int extraTrees;

    RoofedForestPopulator(final WorldGenerationSettings settings) {
        this.removeMushrooms = settings.removeRoofedForestMushrooms();
        this.extraTrees = settings.roofedForestExtraTrees();
    }

    @Override
    public void populate(final WorldInfo worldInfo, final Random random, final int chunkX, final int chunkZ,
                         final LimitedRegion region) {
        final int baseX = chunkX << 4;
        final int baseZ = chunkZ << 4;
        if (!isRoofedForest(region, baseX + 8, baseZ + 8)
                && !isRoofedForest(region, baseX, baseZ) && !isRoofedForest(region, baseX + 15, baseZ)
                && !isRoofedForest(region, baseX, baseZ + 15) && !isRoofedForest(region, baseX + 15, baseZ + 15)) {
            return;
        }

        final List<int[]> treeSpots = new ArrayList<>();
        for (int x = baseX - MARGIN; x < baseX + 16 + MARGIN; x++) {
            for (int z = baseZ - MARGIN; z < baseZ + 16 + MARGIN; z++) {
                if (!this.removeMushrooms || !region.isInRegion(x, 0, z) || !isRoofedForest(region, x, z)) {
                    continue;
                }
                final int top = region.getHighestBlockYAt(x, z, HeightMap.WORLD_SURFACE);
                for (int y = top; y >= 0; y--) {
                    final Material type = region.getType(x, y, z);
                    if (!MUSHROOMS.contains(type)) {
                        continue;
                    }
                    region.setType(x, y, z, Material.AIR);
                    if (type == Material.MUSHROOM_STEM && SOIL.contains(region.getType(x, y - 1, z))
                            && x >= baseX && x < baseX + 16 && z >= baseZ && z < baseZ + 16) {
                        treeSpots.add(new int[]{x, y, z});
                    }
                }
            }
        }

        for (final int[] spot : treeSpots) {
            region.generateTree(new Location(null, spot[0], spot[1], spot[2]), random, TreeType.DARK_OAK);
        }

        for (int i = 0; i < this.extraTrees; i++) {
            final int x = baseX + random.nextInt(16);
            final int z = baseZ + random.nextInt(16);
            if (!isRoofedForest(region, x, z)) {
                continue;
            }
            final int y = region.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING_NO_LEAVES);
            if (SOIL.contains(region.getType(x, y, z))) {
                region.generateTree(new Location(null, x, y + 1, z), random, TreeType.DARK_OAK);
            }
        }
    }

    private static boolean isRoofedForest(final LimitedRegion region, final int x, final int z) {
        return region.getBiome(x, 64, z) == Biome.DARK_FOREST;
    }
}
