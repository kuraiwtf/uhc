package dev.kurai.uhc.item;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public abstract class CustomItem {

    private final String identifier;

    private final int slot;

    private final boolean hostOnly;
    private final boolean spectatorOnly;

    public CustomItem(final String identifier, final int slot, final boolean hostOnly, final boolean spectatorOnly) {
        this.identifier = identifier;
        this.slot = slot;
        this.hostOnly = hostOnly;
        this.spectatorOnly = spectatorOnly;
    }

    public abstract ItemStack provideIcon(final Player player);

    public void onHandSwitch(final Player player, final PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    public void onInteract(final Player player, final PlayerInteractEvent event) {
        event.setCancelled(true);
    }

    public void onInventoryClick(final Player player, final InventoryClickEvent event) {
        event.setCancelled(true);
    }

    public void onDrop(final Player player, final PlayerDropItemEvent event) {
        event.setCancelled(true);
    }

    public final String identifier() {
        return this.identifier;
    }

    public final int slot() {
        return this.slot;
    }

    public final boolean hostOnly() {
        return this.hostOnly;
    }

    public final boolean spectatorOnly() {
        return this.spectatorOnly;
    }
}
