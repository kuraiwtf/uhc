package dev.kurai.uhc.item;

import dev.kurai.i18n4j.TranslationKey;
import dev.kurai.uhc.i18n.TranslationKeys;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public abstract class CustomItem {

    public static final NamespacedKey IDENTIFIER_KEY = new NamespacedKey("uhc", "custom_item");

    protected final String identifier;

    protected final int slot;

    protected final boolean hostOnly;
    protected final boolean spectatorOnly;

    protected final TranslationKey translationKey;

    public CustomItem(final String identifier, final int slot, final boolean hostOnly, final boolean spectatorOnly) {
        this.identifier = identifier;

        this.slot = slot;

        this.hostOnly = hostOnly;
        this.spectatorOnly = spectatorOnly;

        this.translationKey = TranslationKeys.ITEM_KEY.append(this.identifier);
    }

    public abstract ItemStack provideIcon(final Player player, final Locale locale);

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

    public final TranslationKey translationKey() {
        return this.translationKey;
    }
}
