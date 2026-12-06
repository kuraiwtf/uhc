package dev.kurai.uhc.event.defaults.game.death;

import dev.kurai.uhc.profile.Profile;
import org.bukkit.Location;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;

@NullMarked
public final class GameDeathDropEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Profile victim;
    private final @Nullable Profile killer;
    private final List<ItemStack> drops;

    private Location location;

    public GameDeathDropEvent(
            final Profile victim, final @Nullable Profile killer, final Location location, final List<ItemStack> drops) {
        this.victim = victim;
        this.killer = killer;
        this.location = location;
        this.drops = drops;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public Profile getVictim() {
        return this.victim;
    }

    public @Nullable Profile getKiller() {
        return this.killer;
    }

    public List<ItemStack> getDrops() {
        return this.drops;
    }

    public Location getLocation() {
        return this.location;
    }

    public void setLocation(final Location location) {
        this.location = location;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
