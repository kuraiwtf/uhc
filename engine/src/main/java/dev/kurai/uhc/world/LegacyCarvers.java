package dev.kurai.uhc.world;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator.ChunkData;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

import static dev.kurai.uhc.world.LegacyMath.PI;
import static dev.kurai.uhc.world.LegacyMath.cos;
import static dev.kurai.uhc.world.LegacyMath.floor;
import static dev.kurai.uhc.world.LegacyMath.sin;

final class LegacyCarvers {

    private static final int RANGE = 8;
    private static final int MAX_Y = 248;

    private static final Set<Material> STONES = EnumSet.of(
            Material.STONE, Material.GRANITE, Material.DIORITE, Material.ANDESITE,
            Material.DEEPSLATE, Material.TUFF
    );

    private static final Set<Material> DIRTS = EnumSet.of(
            Material.DIRT, Material.COARSE_DIRT, Material.PODZOL, Material.ROOTED_DIRT
    );

    private static final Set<Material> CAVE_CARVABLE = EnumSet.of(
            Material.GRASS_BLOCK, Material.MYCELIUM, Material.TERRACOTTA,
            Material.SANDSTONE, Material.RED_SANDSTONE, Material.SNOW
    );

    private static final Set<Material> LOOSE = EnumSet.of(Material.SAND, Material.RED_SAND, Material.GRAVEL);

    private LegacyCarvers() {
    }

    static void carve(final long seed, final int caveRarity, final int ravineRarity,
                      final int chunkX, final int chunkZ, final ChunkData chunkData) {
        if (caveRarity > 0) {
            forEachOrigin(seed, chunkX, chunkZ, (random, originX, originZ) ->
                    caves(random, caveRarity, originX, originZ, chunkX, chunkZ, chunkData));
        }
        if (ravineRarity > 0) {
            forEachOrigin(seed, chunkX, chunkZ, (random, originX, originZ) ->
                    ravines(random, ravineRarity, originX, originZ, chunkX, chunkZ, chunkData));
        }
    }

    private static void forEachOrigin(final long seed, final int chunkX, final int chunkZ, final OriginCarver carver) {
        final Random random = new Random(seed);
        final long xFactor = random.nextLong();
        final long zFactor = random.nextLong();
        for (int originX = chunkX - RANGE; originX <= chunkX + RANGE; originX++) {
            for (int originZ = chunkZ - RANGE; originZ <= chunkZ + RANGE; originZ++) {
                random.setSeed(((long) originX * xFactor) ^ ((long) originZ * zFactor) ^ seed);
                carver.carve(random, originX, originZ);
            }
        }
    }

    private static void caves(final Random random, final int rarity, final int originX, final int originZ,
                              final int chunkX, final int chunkZ, final ChunkData chunkData) {
        int caves = random.nextInt(random.nextInt(random.nextInt(15) + 1) + 1);
        if (random.nextInt(rarity) != 0) {
            caves = 0;
        }

        for (int cave = 0; cave < caves; cave++) {
            final double x = originX * 16 + random.nextInt(16);
            final double y = random.nextInt(random.nextInt(120) + 8);
            final double z = originZ * 16 + random.nextInt(16);

            int tunnels = 1;
            if (random.nextInt(4) == 0) {
                final long roomSeed = random.nextLong();
                cave(roomSeed, chunkX, chunkZ, chunkData, x, y, z,
                        1.0F + random.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5);
                tunnels += random.nextInt(4);
            }

            for (int i = 0; i < tunnels; i++) {
                final float yaw = random.nextFloat() * PI * 2.0F;
                final float pitch = (random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float width = random.nextFloat() * 2.0F + random.nextFloat();
                if (random.nextInt(10) == 0) {
                    width *= random.nextFloat() * random.nextFloat() * 3.0F + 1.0F;
                }
                cave(random.nextLong(), chunkX, chunkZ, chunkData, x, y, z, width, yaw, pitch, 0, 0, 1.0);
            }
        }
    }

    private static void cave(final long seed, final int chunkX, final int chunkZ, final ChunkData chunkData,
                             double x, double y, double z, final float width, float yaw, float pitch,
                             int step, int maxSteps, final double verticalScale) {
        final double centerX = chunkX * 16 + 8;
        final double centerZ = chunkZ * 16 + 8;
        float yawChange = 0.0F;
        float pitchChange = 0.0F;
        final Random random = new Random(seed);

        if (maxSteps <= 0) {
            final int length = RANGE * 16 - 16;
            maxSteps = length - random.nextInt(length / 4);
        }

        boolean room = false;
        if (step == -1) {
            step = maxSteps / 2;
            room = true;
        }

        final int branchStep = random.nextInt(maxSteps / 2) + maxSteps / 4;

        for (final boolean steep = random.nextInt(6) == 0; step < maxSteps; step++) {
            final double horizontalRadius = 1.5 + sin(step * PI / maxSteps) * width * 1.0F;
            final double verticalRadius = horizontalRadius * verticalScale;
            final float cosPitch = cos(pitch);
            final float sinPitch = sin(pitch);
            x += cos(yaw) * cosPitch;
            y += sinPitch;
            z += sin(yaw) * cosPitch;

            pitch *= steep ? 0.92F : 0.7F;
            pitch += pitchChange * 0.1F;
            yaw += yawChange * 0.1F;
            pitchChange *= 0.9F;
            yawChange *= 0.75F;
            pitchChange += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            yawChange += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;

            if (!room && step == branchStep && width > 1.0F && maxSteps > 0) {
                cave(random.nextLong(), chunkX, chunkZ, chunkData, x, y, z,
                        random.nextFloat() * 0.5F + 0.5F, yaw - PI / 2.0F, pitch / 3.0F, step, maxSteps, 1.0);
                cave(random.nextLong(), chunkX, chunkZ, chunkData, x, y, z,
                        random.nextFloat() * 0.5F + 0.5F, yaw + PI / 2.0F, pitch / 3.0F, step, maxSteps, 1.0);
                return;
            }

            if (!room && random.nextInt(4) == 0) {
                continue;
            }

            final double dx = x - centerX;
            final double dz = z - centerZ;
            final double remaining = maxSteps - step;
            final double reach = width + 2.0F + 16.0F;
            if (dx * dx + dz * dz - remaining * remaining > reach * reach) {
                return;
            }

            if (!isNearChunk(x, z, centerX, centerZ, horizontalRadius)) {
                continue;
            }

            final Box box = Box.of(chunkX, chunkZ, x, y, z, horizontalRadius, verticalRadius);
            if (box.touchesWater(chunkData)) {
                continue;
            }

            for (int localX = box.minX(); localX < box.maxX(); localX++) {
                final double nx = (localX + chunkX * 16 + 0.5 - x) / horizontalRadius;
                for (int localZ = box.minZ(); localZ < box.maxZ(); localZ++) {
                    final double nz = (localZ + chunkZ * 16 + 0.5 - z) / horizontalRadius;
                    if (nx * nx + nz * nz >= 1.0) {
                        continue;
                    }
                    boolean grass = false;
                    for (int blockY = box.maxY(); blockY > box.minY(); blockY--) {
                        final double ny = (blockY - 1 + 0.5 - y) / verticalRadius;
                        if (ny <= -0.7 || nx * nx + ny * ny + nz * nz >= 1.0) {
                            continue;
                        }
                        final Material type = chunkData.getType(localX, blockY, localZ);
                        final Material above = chunkData.getType(localX, blockY + 1, localZ);
                        if (type == Material.GRASS_BLOCK || type == Material.MYCELIUM) {
                            grass = true;
                        }
                        if (!isCaveCarvable(type, above)) {
                            continue;
                        }
                        chunkData.setBlock(localX, blockY, localZ, Material.CAVE_AIR);
                        if (above == Material.SAND) {
                            chunkData.setBlock(localX, blockY + 1, localZ, Material.SANDSTONE);
                        } else if (above == Material.RED_SAND) {
                            chunkData.setBlock(localX, blockY + 1, localZ, Material.RED_SANDSTONE);
                        }
                        if (grass && chunkData.getType(localX, blockY - 1, localZ) == Material.DIRT) {
                            chunkData.setBlock(localX, blockY - 1, localZ, Material.GRASS_BLOCK);
                        }
                    }
                }
            }

            if (room) {
                break;
            }
        }
    }

    private static void ravines(final Random random, final int rarity, final int originX, final int originZ,
                                final int chunkX, final int chunkZ, final ChunkData chunkData) {
        if (random.nextInt(rarity) != 0) {
            return;
        }
        final double x = originX * 16 + random.nextInt(16);
        final double y = random.nextInt(random.nextInt(40) + 8) + 20;
        final double z = originZ * 16 + random.nextInt(16);
        final float yaw = random.nextFloat() * PI * 2.0F;
        final float pitch = (random.nextFloat() - 0.5F) * 2.0F / 8.0F;
        final float width = (random.nextFloat() * 2.0F + random.nextFloat()) * 2.0F;
        ravine(random.nextLong(), chunkX, chunkZ, chunkData, x, y, z, width, yaw, pitch, 0, 0, 3.0);
    }

    private static void ravine(final long seed, final int chunkX, final int chunkZ, final ChunkData chunkData,
                               double x, double y, double z, final float width, float yaw, float pitch,
                               int step, int maxSteps, final double verticalScale) {
        final Random random = new Random(seed);
        final double centerX = chunkX * 16 + 8;
        final double centerZ = chunkZ * 16 + 8;
        float yawChange = 0.0F;
        float pitchChange = 0.0F;

        if (maxSteps <= 0) {
            final int length = RANGE * 16 - 16;
            maxSteps = length - random.nextInt(length / 4);
        }

        boolean single = false;
        if (step == -1) {
            step = maxSteps / 2;
            single = true;
        }

        final float[] wallShape = new float[1024];
        float wall = 1.0F;
        for (int i = 0; i < 256; i++) {
            if (i == 0 || random.nextInt(3) == 0) {
                wall = 1.0F + random.nextFloat() * random.nextFloat() * 1.0F;
            }
            wallShape[i] = wall * wall;
        }

        for (; step < maxSteps; step++) {
            double horizontalRadius = 1.5 + sin(step * PI / maxSteps) * width * 1.0F;
            double verticalRadius = horizontalRadius * verticalScale;
            horizontalRadius *= random.nextFloat() * 0.25 + 0.75;
            verticalRadius *= random.nextFloat() * 0.25 + 0.75;
            final float cosPitch = cos(pitch);
            final float sinPitch = sin(pitch);
            x += cos(yaw) * cosPitch;
            y += sinPitch;
            z += sin(yaw) * cosPitch;

            pitch *= 0.7F;
            pitch += pitchChange * 0.05F;
            yaw += yawChange * 0.05F;
            pitchChange *= 0.8F;
            yawChange *= 0.5F;
            pitchChange += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            yawChange += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;

            if (!single && random.nextInt(4) == 0) {
                continue;
            }

            final double dx = x - centerX;
            final double dz = z - centerZ;
            final double remaining = maxSteps - step;
            final double reach = width + 2.0F + 16.0F;
            if (dx * dx + dz * dz - remaining * remaining > reach * reach) {
                return;
            }

            if (!isNearChunk(x, z, centerX, centerZ, horizontalRadius)) {
                continue;
            }

            final Box box = Box.of(chunkX, chunkZ, x, y, z, horizontalRadius, verticalRadius);
            if (box.touchesWater(chunkData)) {
                continue;
            }

            for (int localX = box.minX(); localX < box.maxX(); localX++) {
                final double nx = (localX + chunkX * 16 + 0.5 - x) / horizontalRadius;
                for (int localZ = box.minZ(); localZ < box.maxZ(); localZ++) {
                    final double nz = (localZ + chunkZ * 16 + 0.5 - z) / horizontalRadius;
                    if (nx * nx + nz * nz >= 1.0) {
                        continue;
                    }
                    boolean grass = false;
                    for (int blockY = box.maxY(); blockY > box.minY(); blockY--) {
                        final double ny = (blockY - 1 + 0.5 - y) / verticalRadius;
                        if ((nx * nx + nz * nz) * wallShape[blockY - 1] + ny * ny / 6.0 >= 1.0) {
                            continue;
                        }
                        final Material type = chunkData.getType(localX, blockY, localZ);
                        if (type == Material.GRASS_BLOCK) {
                            grass = true;
                        }
                        if (!STONES.contains(type) && !DIRTS.contains(type) && type != Material.GRASS_BLOCK) {
                            continue;
                        }
                        chunkData.setBlock(localX, blockY, localZ, Material.CAVE_AIR);
                        if (grass && chunkData.getType(localX, blockY - 1, localZ) == Material.DIRT) {
                            chunkData.setBlock(localX, blockY - 1, localZ, Material.GRASS_BLOCK);
                        }
                    }
                }
            }

            if (single) {
                break;
            }
        }
    }

    private static boolean isNearChunk(final double x, final double z, final double centerX, final double centerZ,
                                       final double radius) {
        return x >= centerX - 16.0 - radius * 2.0 && z >= centerZ - 16.0 - radius * 2.0
                && x <= centerX + 16.0 + radius * 2.0 && z <= centerZ + 16.0 + radius * 2.0;
    }

    private static boolean isCaveCarvable(final Material type, final Material above) {
        if (STONES.contains(type) || DIRTS.contains(type) || CAVE_CARVABLE.contains(type)) {
            return true;
        }
        return LOOSE.contains(type) && above != Material.WATER;
    }

    @FunctionalInterface
    private interface OriginCarver {
        void carve(Random random, int originX, int originZ);
    }

    private record Box(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {

        static Box of(final int chunkX, final int chunkZ, final double x, final double y, final double z,
                      final double horizontalRadius, final double verticalRadius) {
            return new Box(
                    Math.max(0, floor(x - horizontalRadius) - chunkX * 16 - 1),
                    Math.min(16, floor(x + horizontalRadius) - chunkX * 16 + 1),
                    Math.max(1, floor(y - verticalRadius) - 1),
                    Math.min(MAX_Y, floor(y + verticalRadius) + 1),
                    Math.max(0, floor(z - horizontalRadius) - chunkZ * 16 - 1),
                    Math.min(16, floor(z + horizontalRadius) - chunkZ * 16 + 1));
        }

        boolean touchesWater(final ChunkData chunkData) {
            for (int x = this.minX; x < this.maxX; x++) {
                for (int z = this.minZ; z < this.maxZ; z++) {
                    for (int y = this.maxY + 1; y >= this.minY - 1; y--) {
                        if (y < 0 || y >= 256) {
                            continue;
                        }
                        if (chunkData.getType(x, y, z) == Material.WATER) {
                            return true;
                        }
                        if (y != this.minY - 1 && x != this.minX && x != this.maxX - 1
                                && z != this.minZ && z != this.maxZ - 1) {
                            y = this.minY;
                        }
                    }
                }
            }
            return false;
        }
    }
}
