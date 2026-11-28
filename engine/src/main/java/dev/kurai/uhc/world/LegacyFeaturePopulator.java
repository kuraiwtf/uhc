package dev.kurai.uhc.world;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

final class LegacyFeaturePopulator extends BlockPopulator {

    private static final Set<Material> SPRING_STONES = EnumSet.of(
            Material.STONE, Material.GRANITE, Material.DIORITE, Material.ANDESITE, Material.DEEPSLATE
    );

    private final int bottom;
    private final int lavaLevel;
    private final int waterLakeChance;
    private final int waterSprings;
    private final int lavaSprings;

    LegacyFeaturePopulator(final WorldGenerationSettings settings, final int bottom) {
        this.bottom = bottom;
        this.lavaLevel = settings.lavaLevel();
        this.waterLakeChance = settings.waterLakeChance();
        this.waterSprings = settings.waterSprings();
        this.lavaSprings = settings.lavaSprings();
    }

    @Override
    public void populate(final WorldInfo worldInfo, final Random random, final int chunkX, final int chunkZ,
                         final LimitedRegion region) {
        final int baseX = chunkX << 4;
        final int baseZ = chunkZ << 4;

        this.removeVanillaFeatures(region, baseX, baseZ, worldInfo.getMinHeight());

        if (this.waterLakeChance > 0 && random.nextInt(this.waterLakeChance) == 0) {
            lake(region, random, worldInfo.getMaxHeight(),
                    baseX + random.nextInt(16), random.nextInt(256), baseZ + random.nextInt(16));
        }

        for (int i = 0; i < this.waterSprings; i++) {
            final int x = baseX + random.nextInt(16);
            final int z = baseZ + random.nextInt(16);
            final int y = random.nextInt(random.nextInt(248) + 8);
            spring(region, x, y, z, Material.WATER);
        }

        for (int i = 0; i < this.lavaSprings; i++) {
            final int x = baseX + random.nextInt(16);
            final int z = baseZ + random.nextInt(16);
            final int y = random.nextInt(random.nextInt(random.nextInt(240) + 8) + 8);
            spring(region, x, y, z, Material.LAVA);
        }
    }

    private void removeVanillaFeatures(final LimitedRegion region, final int baseX, final int baseZ,
                                       final int minHeight) {
        for (int x = baseX; x < baseX + 16; x++) {
            for (int z = baseZ; z < baseZ + 16; z++) {
                final int top = region.getHighestBlockYAt(x, z, HeightMap.WORLD_SURFACE_WG);
                for (int y = Math.max(this.bottom, minHeight) + 1; y <= top; y++) {
                    final Material type = region.getType(x, y, z);
                    if ((type == Material.WATER || (type == Material.LAVA && y > this.lavaLevel))
                            && isVanillaSpring(region, x, y, z)) {
                        region.setType(x, y, z, Material.STONE);
                    }
                }
            }
        }
    }

    private static boolean isVanillaSpring(final LimitedRegion region, final int x, final int y, final int z) {
        if (!region.getType(x, y + 1, z).isSolid() || !region.getType(x, y - 1, z).isSolid()) {
            return false;
        }
        return !isFluid(region.getType(x + 1, y, z)) && !isFluid(region.getType(x - 1, y, z))
                && !isFluid(region.getType(x, y, z + 1)) && !isFluid(region.getType(x, y, z - 1));
    }

    private static boolean isFluid(final Material material) {
        return material == Material.WATER || material == Material.LAVA;
    }

    private static void lake(final LimitedRegion region, final Random random, final int maxHeight,
                             final int x, int y, final int z) {
        while (y > 5 && region.getType(x, y, z).isAir()) {
            y--;
        }
        if (y <= 4) {
            return;
        }
        y -= 4;

        final boolean[] shape = new boolean[2048];
        final int blobs = random.nextInt(4) + 4;
        for (int i = 0; i < blobs; i++) {
            final double sizeX = random.nextDouble() * 6.0 + 3.0;
            final double sizeY = random.nextDouble() * 4.0 + 2.0;
            final double sizeZ = random.nextDouble() * 6.0 + 3.0;
            final double centerX = random.nextDouble() * (16.0 - sizeX - 2.0) + 1.0 + sizeX / 2.0;
            final double centerY = random.nextDouble() * (8.0 - sizeY - 4.0) + 2.0 + sizeY / 2.0;
            final double centerZ = random.nextDouble() * (16.0 - sizeZ - 2.0) + 1.0 + sizeZ / 2.0;

            for (int lx = 1; lx < 15; lx++) {
                for (int lz = 1; lz < 15; lz++) {
                    for (int ly = 1; ly < 7; ly++) {
                        final double dx = (lx - centerX) / (sizeX / 2.0);
                        final double dy = (ly - centerY) / (sizeY / 2.0);
                        final double dz = (lz - centerZ) / (sizeZ / 2.0);
                        if (dx * dx + dy * dy + dz * dz < 1.0) {
                            shape[(lx * 16 + lz) * 8 + ly] = true;
                        }
                    }
                }
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 0; ly < 8; ly++) {
                    if (!isLakeEdge(shape, lx, ly, lz)) {
                        continue;
                    }
                    final Material type = region.getType(x + lx, y + ly, z + lz);
                    if (ly >= 4 && isFluid(type)) {
                        return;
                    }
                    if (ly < 4 && !type.isSolid() && type != Material.WATER) {
                        return;
                    }
                }
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 0; ly < 8; ly++) {
                    if (shape[(lx * 16 + lz) * 8 + ly]) {
                        region.setType(x + lx, y + ly, z + lz, ly >= 4 ? Material.AIR : Material.WATER);
                    }
                }
            }
        }

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                for (int ly = 4; ly < 8; ly++) {
                    if (shape[(lx * 16 + lz) * 8 + ly]
                            && region.getType(x + lx, y + ly - 1, z + lz) == Material.DIRT
                            && isSkyExposed(region, maxHeight, x + lx, y + ly, z + lz)) {
                        region.setType(x + lx, y + ly - 1, z + lz, Material.GRASS_BLOCK);
                    }
                }
            }
        }
    }

    private static boolean isLakeEdge(final boolean[] shape, final int x, final int y, final int z) {
        if (shape[(x * 16 + z) * 8 + y]) {
            return false;
        }
        return x < 15 && shape[((x + 1) * 16 + z) * 8 + y]
                || x > 0 && shape[((x - 1) * 16 + z) * 8 + y]
                || z < 15 && shape[(x * 16 + z + 1) * 8 + y]
                || z > 0 && shape[(x * 16 + (z - 1)) * 8 + y]
                || y < 7 && shape[(x * 16 + z) * 8 + y + 1]
                || y > 0 && shape[(x * 16 + z) * 8 + (y - 1)];
    }

    private static boolean isSkyExposed(final LimitedRegion region, final int maxHeight,
                                        final int x, final int y, final int z) {
        for (int by = y + 1; by < maxHeight; by++) {
            if (region.getType(x, by, z).isOccluding()) {
                return false;
            }
        }
        return true;
    }

    private static void spring(final LimitedRegion region, final int x, final int y, final int z, final Material fluid) {
        if (y <= 0 || !SPRING_STONES.contains(region.getType(x, y + 1, z))
                || !SPRING_STONES.contains(region.getType(x, y - 1, z))) {
            return;
        }
        final Material self = region.getType(x, y, z);
        if (!self.isAir() && !SPRING_STONES.contains(self)) {
            return;
        }

        int stones = 0;
        int holes = 0;
        for (final int[] offset : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            final Material neighbor = region.getType(x + offset[0], y, z + offset[1]);
            if (SPRING_STONES.contains(neighbor)) {
                stones++;
            }
            if (neighbor.isAir()) {
                holes++;
            }
        }
        if (stones == 3 && holes == 1) {
            region.setType(x, y, z, fluid);
            region.scheduleFluidUpdate(x, y, z);
        }
    }
}
