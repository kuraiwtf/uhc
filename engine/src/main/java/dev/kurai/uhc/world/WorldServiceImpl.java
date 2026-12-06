package dev.kurai.uhc.world;

import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.WorldCreator;

public final class WorldServiceImpl implements WorldService {

    private static final String WORLD_NAME = "uhc_world";

    private final World world;

    public WorldServiceImpl() {
        this.world = WorldCreator.name(WORLD_NAME).createWorld();
        this.world.setAutoSave(false);
        this.world.setGameRule(GameRules.ADVANCE_TIME, false);
        this.world.setGameRule(GameRules.ADVANCE_WEATHER, false);
        this.world.setGameRule(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0);
        this.world.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, false);
        this.world.setGameRule(GameRules.BLOCK_DROPS, true);
        this.world.setSpawnLocation(0, 200, 0);
    }

    @Override
    public World getWorld() {
        return this.world;
    }
}
