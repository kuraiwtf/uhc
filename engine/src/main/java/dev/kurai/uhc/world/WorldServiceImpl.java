package dev.kurai.uhc.world;

import com.google.common.collect.Sets;
import dev.kurai.uhc.profile.ProfileService;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Set;

public final class WorldServiceImpl implements WorldService {

    private static final String WORLD_NAME = "uhc_world";

    private final World world;

    private final Plugin plugin;
    private final ProfileService profileService;

    private final Set<String> preloadedWorlds;

    public WorldServiceImpl(final Plugin plugin, final ProfileService profileService) {
        this.plugin = plugin;
        this.profileService = profileService;

        this.world = WorldCreator.name(WORLD_NAME).createWorld();
        this.world.setAutoSave(false);
        this.world.setGameRuleValue("doDaylightCycle", "false");
        this.world.setGameRuleValue("doWeatherCycle", "false");
        this.world.setGameRuleValue("doFireTick", "false");
        this.world.setGameRuleValue("naturalRegeneration", "false");
        this.world.setGameRuleValue("doTileDrops", "true");
        this.world.setSpawnLocation(0, 200, 0);

        this.preloadedWorlds = Sets.newHashSet();
    }

    @Override
    public World getWorld() {
        return this.world;
    }
}
