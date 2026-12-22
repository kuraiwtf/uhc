package dev.kurai.uhc.world;

import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.WorldCreator;

public final class WorldServiceImpl implements WorldService {

    private static final String WORLD_NAME = "uhc_world";
    private static final String NETHER_WORLD_NAME = WORLD_NAME + "_nether";

    private final World world;
    private final World netherWorld;

    public WorldServiceImpl() {
        this.world = createWorld(WorldCreator.name(WORLD_NAME));
        this.world.setSpawnLocation(0, 200, 0);

        this.netherWorld = createWorld(WorldCreator.name(NETHER_WORLD_NAME).environment(World.Environment.NETHER));
    }

    private static World createWorld(final WorldCreator creator) {
        final World world = creator.createWorld();
        world.setAutoSave(false);
        world.setGameRule(GameRules.ADVANCE_TIME, false);
        world.setGameRule(GameRules.ADVANCE_WEATHER, false);
        world.setGameRule(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0);
        world.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, false);
        world.setGameRule(GameRules.BLOCK_DROPS, true);
        return world;
    }

    @Override
    public World getWorld() {
        return this.world;
    }

    @Override
    public World getNetherWorld() {
        return this.netherWorld;
    }
}
