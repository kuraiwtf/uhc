package dev.kurai.uhc.world;

import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

final class LegacyOrePopulator extends BlockPopulator {

    private static final int MARGIN = 8;

    private static final Map<Material, Material> VANILLA_ORES = new EnumMap<>(Map.ofEntries(
            Map.entry(Material.COAL_ORE, Material.STONE),
            Map.entry(Material.IRON_ORE, Material.STONE),
            Map.entry(Material.COPPER_ORE, Material.STONE),
            Map.entry(Material.GOLD_ORE, Material.STONE),
            Map.entry(Material.REDSTONE_ORE, Material.STONE),
            Map.entry(Material.LAPIS_ORE, Material.STONE),
            Map.entry(Material.DIAMOND_ORE, Material.STONE),
            Map.entry(Material.EMERALD_ORE, Material.STONE),
            Map.entry(Material.DEEPSLATE_COAL_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_IRON_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_COPPER_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_GOLD_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_REDSTONE_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_LAPIS_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_DIAMOND_ORE, Material.DEEPSLATE),
            Map.entry(Material.DEEPSLATE_EMERALD_ORE, Material.DEEPSLATE),
            Map.entry(Material.RAW_IRON_BLOCK, Material.STONE),
            Map.entry(Material.RAW_COPPER_BLOCK, Material.STONE),
            Map.entry(Material.GRANITE, Material.STONE),
            Map.entry(Material.DIORITE, Material.STONE),
            Map.entry(Material.ANDESITE, Material.STONE),
            Map.entry(Material.AMETHYST_BLOCK, Material.STONE),
            Map.entry(Material.BUDDING_AMETHYST, Material.STONE),
            Map.entry(Material.CALCITE, Material.STONE),
            Map.entry(Material.SMOOTH_BASALT, Material.STONE),
            Map.entry(Material.AMETHYST_CLUSTER, Material.CAVE_AIR),
            Map.entry(Material.LARGE_AMETHYST_BUD, Material.CAVE_AIR),
            Map.entry(Material.MEDIUM_AMETHYST_BUD, Material.CAVE_AIR),
            Map.entry(Material.SMALL_AMETHYST_BUD, Material.CAVE_AIR),
            Map.entry(Material.GLOW_LICHEN, Material.CAVE_AIR)
    ));

    private static final Map<Material, Material> VANILLA_BURIED_BLOBS = new EnumMap<>(Map.of(
            Material.DIRT, Material.STONE,
            Material.GRAVEL, Material.STONE
    ));

    private static final int SURFACE_DEPTH = 8;

    private static final int GEODE_MAX_VOLUME = 4096;

    private static final int[][] NEIGHBOURS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private static final Set<Material> GEODE_WALLS = EnumSet.of(Material.AMETHYST_BLOCK, Material.BUDDING_AMETHYST);

    private static final Set<Material> GEODE_CRYSTALS = EnumSet.of(Material.AMETHYST_CLUSTER,
            Material.LARGE_AMETHYST_BUD, Material.MEDIUM_AMETHYST_BUD, Material.SMALL_AMETHYST_BUD);

    private static final Map<Material, Boolean> HOST_STONES = new EnumMap<>(Map.of(
            Material.STONE, false,
            Material.GRANITE, false,
            Material.DIORITE, false,
            Material.ANDESITE, false,
            Material.DEEPSLATE, true
    ));

    private final List<WorldGenerationSettings.OreSettings> ores;

    private final int bottom;
    private final int maxReach;

    LegacyOrePopulator(final List<WorldGenerationSettings.OreSettings> ores, final int bottom) {
        this.ores = ores;
        this.bottom = bottom;
        this.maxReach = ores.stream().mapToInt(ore -> ore.size() / 4 + 2).max().orElse(0);
    }

    @Override
    public void populate(final WorldInfo worldInfo, final Random random, final int chunkX, final int chunkZ,
                         final LimitedRegion region) {
        final Bounds bounds = new Bounds((chunkX << 4) - MARGIN, (chunkX << 4) + 16 + MARGIN,
                (chunkZ << 4) - MARGIN, (chunkZ << 4) + 16 + MARGIN);

        this.removeVanillaOres(region, bounds);

        final int minOriginX = Math.floorDiv(bounds.minX() - 24 - this.maxReach, 16);
        final int maxOriginX = Math.floorDiv(bounds.maxX() - 8 + this.maxReach, 16);
        final int minOriginZ = Math.floorDiv(bounds.minZ() - 24 - this.maxReach, 16);
        final int maxOriginZ = Math.floorDiv(bounds.maxZ() - 8 + this.maxReach, 16);

        final List<List<List<Vein>>> veinsByChunk = new ArrayList<>();
        for (int originX = minOriginX; originX <= maxOriginX; originX++) {
            for (int originZ = minOriginZ; originZ <= maxOriginZ; originZ++) {
                veinsByChunk.add(this.veins(worldInfo.getSeed(), originX, originZ));
            }
        }
        for (int oreIndex = 0; oreIndex < this.ores.size(); oreIndex++) {
            final WorldGenerationSettings.OreSettings ore = this.ores.get(oreIndex);
            for (final List<List<Vein>> chunkVeins : veinsByChunk) {
                for (final Vein vein : chunkVeins.get(oreIndex)) {
                    place(region, bounds, this.bottom, ore, vein);
                }
            }
        }
    }

    private void removeVanillaOres(final LimitedRegion region, final Bounds bounds) {
        final Set<Long> open = new HashSet<>();
        for (int x = bounds.minX(); x < bounds.maxX(); x++) {
            for (int z = bounds.minZ(); z < bounds.maxZ(); z++) {
                if (!region.isInRegion(x, 0, z)) {
                    continue;
                }
                final int top = region.getHighestBlockYAt(x, z, HeightMap.WORLD_SURFACE_WG);
                final int buried = region.getHighestBlockYAt(x, z, HeightMap.OCEAN_FLOOR_WG) - SURFACE_DEPTH;
                for (int y = this.bottom; y <= top; y++) {
                    final Material type = region.getType(x, y, z);
                    if (GEODE_WALLS.contains(type)) {
                        this.fillGeodeInterior(region, x, y, z, open);
                    }
                    Material replacement = VANILLA_ORES.get(type);
                    if (replacement == null && y < buried) {
                        replacement = VANILLA_BURIED_BLOBS.get(type);
                    }
                    if (replacement != null) {
                        region.setType(x, y, z, replacement);
                    }
                }
            }
        }
    }

    private void fillGeodeInterior(final LimitedRegion region, final int wallX, final int wallY, final int wallZ,
                                   final Set<Long> open) {
        for (final int[] offset : NEIGHBOURS) {
            final int startX = wallX + offset[0];
            final int startY = wallY + offset[1];
            final int startZ = wallZ + offset[2];
            if (!this.isGeodeHollow(region, startX, startY, startZ) || open.contains(pack(startX, startY, startZ))) {
                continue;
            }
            final Set<Long> visited = new HashSet<>();
            final ArrayDeque<Long> queue = new ArrayDeque<>();
            visited.add(pack(startX, startY, startZ));
            queue.add(pack(startX, startY, startZ));
            boolean enclosed = true;
            while (!queue.isEmpty() && enclosed) {
                final long current = queue.poll();
                final int x = unpackX(current);
                final int y = unpackY(current);
                final int z = unpackZ(current);
                for (final int[] step : NEIGHBOURS) {
                    final int nx = x + step[0];
                    final int ny = y + step[1];
                    final int nz = z + step[2];
                    final long next = pack(nx, ny, nz);
                    if (visited.contains(next)) {
                        continue;
                    }
                    if (open.contains(next) || ny < this.bottom || !region.isInRegion(nx, ny, nz)) {
                        enclosed = false;
                        break;
                    }
                    if (this.isGeodeHollow(region, nx, ny, nz)) {
                        visited.add(next);
                        queue.add(next);
                        if (visited.size() > GEODE_MAX_VOLUME) {
                            enclosed = false;
                            break;
                        }
                    }
                }
            }
            if (!enclosed) {
                open.addAll(visited);
                continue;
            }
            for (final long position : visited) {
                region.setType(unpackX(position), unpackY(position), unpackZ(position), Material.STONE);
            }
        }
    }

    private boolean isGeodeHollow(final LimitedRegion region, final int x, final int y, final int z) {
        if (y < this.bottom || !region.isInRegion(x, y, z)) {
            return false;
        }
        final Material type = region.getType(x, y, z);
        return type.isAir() || GEODE_CRYSTALS.contains(type);
    }

    private static long pack(final int x, final int y, final int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (y & 0xFFF);
    }

    private static int unpackX(final long packed) {
        return (int) (packed >> 38);
    }

    private static int unpackY(final long packed) {
        return (int) (packed << 52 >> 52);
    }

    private static int unpackZ(final long packed) {
        return (int) (packed << 26 >> 38);
    }

    private List<List<Vein>> veins(final long seed, final int chunkX, final int chunkZ) {
        final Random random = new Random(seed ^ (chunkX * 341873128712L) ^ (chunkZ * 132897987541L));
        final List<List<Vein>> veins = new ArrayList<>(this.ores.size());
        for (final WorldGenerationSettings.OreSettings ore : this.ores) {
            final List<Vein> oreVeins = new ArrayList<>(ore.veins());
            for (int i = 0; i < ore.veins(); i++) {
                final int x = (chunkX << 4) + random.nextInt(16);
                final int spread = Math.max(1, (ore.maxY() - ore.minY()) / 2);
                final int y = ore.triangular()
                        ? ore.minY() + random.nextInt(spread) + random.nextInt(spread)
                        : random.nextInt(ore.maxY() - ore.minY()) + ore.minY();
                final int z = (chunkZ << 4) + random.nextInt(16);
                oreVeins.add(new Vein(x, y, z, random.nextLong()));
            }
            veins.add(oreVeins);
        }
        return veins;
    }

    private static void place(final LimitedRegion region, final Bounds bounds, final int bottom,
                              final WorldGenerationSettings.OreSettings ore, final Vein vein) {
        final int size = ore.size();
        final int reach = size / 4 + 2;
        if (vein.x() + 8 + reach < bounds.minX() || vein.x() + 8 - reach >= bounds.maxX()
                || vein.z() + 8 + reach < bounds.minZ() || vein.z() + 8 - reach >= bounds.maxZ()) {
            return;
        }
        final Random random = new Random(vein.seed());

        final float angle = random.nextFloat() * LegacyMath.PI;
        final double startX = (float) (vein.x() + 8) + LegacyMath.sin(angle) * (float) size / 8.0F;
        final double endX = (float) (vein.x() + 8) - LegacyMath.sin(angle) * (float) size / 8.0F;
        final double startZ = (float) (vein.z() + 8) + LegacyMath.cos(angle) * (float) size / 8.0F;
        final double endZ = (float) (vein.z() + 8) - LegacyMath.cos(angle) * (float) size / 8.0F;
        final double startY = vein.y() + random.nextInt(3) - 2;
        final double endY = vein.y() + random.nextInt(3) - 2;

        for (int i = 0; i < size; i++) {
            final float progress = (float) i / (float) size;
            final double centerX = startX + (endX - startX) * progress;
            final double centerY = startY + (endY - startY) * progress;
            final double centerZ = startZ + (endZ - startZ) * progress;
            final double scale = random.nextDouble() * size / 16.0;
            final double radius = ((LegacyMath.sin(LegacyMath.PI * progress) + 1.0F) * scale + 1.0) / 2.0;

            final int minX = LegacyMath.floor(centerX - radius);
            final int minY = LegacyMath.floor(centerY - radius);
            final int minZ = LegacyMath.floor(centerZ - radius);
            final int maxX = LegacyMath.floor(centerX + radius);
            final int maxY = LegacyMath.floor(centerY + radius);
            final int maxZ = LegacyMath.floor(centerZ + radius);

            for (int x = minX; x <= maxX; x++) {
                final double dx = (x + 0.5 - centerX) / radius;
                for (int y = Math.max(bottom, minY); y <= maxY; y++) {
                    final double dy = (y + 0.5 - centerY) / radius;
                    for (int z = minZ; z <= maxZ; z++) {
                        final double dz = (z + 0.5 - centerZ) / radius;
                        if (dx * dx + dy * dy + dz * dz >= 1.0
                                || !bounds.contains(x, z)
                                || !region.isInRegion(x, y, z)) {
                            continue;
                        }
                        final Boolean deepslate = HOST_STONES.get(region.getType(x, y, z));
                        if (deepslate != null) {
                            region.setType(x, y, z, deepslate ? ore.deepslateMaterial() : ore.material());
                        }
                    }
                }
            }
        }
    }

    private record Vein(int x, int y, int z, long seed) {
    }

    private record Bounds(int minX, int maxX, int minZ, int maxZ) {

        boolean contains(final int x, final int z) {
            return x >= this.minX && x < this.maxX && z >= this.minZ && z < this.maxZ;
        }
    }
}
