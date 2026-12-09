package dev.kurai.uhc.listener;

import dev.kurai.uhc.item.ItemService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ItemListener implements Listener {

    private final ItemService itemService;

    public ItemListener(final ItemService itemService) {
        this.itemService = itemService;
    }

    @EventHandler
    public void onHandSwitch(final PlayerSwapHandItemsEvent event) {
        final Player player = event.getPlayer();
        this.handleHandSwitch(player, event, event.getMainHandItem());
        this.handleHandSwitch(player, event, event.getOffHandItem());
    }

    private void handleHandSwitch(
            final Player player, final PlayerSwapHandItemsEvent event, final @Nullable ItemStack item) {
        if (item == null) {
            return;
        }

        this.itemService.findByIcon(player, item).ifPresent(customItem -> customItem.onHandSwitch(player, event));
    }

    @EventHandler
    public void onInteract(final PlayerInteractEvent event) {
        if (event.getItem() == null) {
            return;
        }

        final var player = event.getPlayer();
        this.itemService
                .findByIcon(player, event.getItem())
                .ifPresent(customItem -> customItem.onInteract(player, event));
    }

    @EventHandler
    public void onDrop(final PlayerDropItemEvent event) {
        final var player = event.getPlayer();
        this.itemService
                .findByIcon(player, event.getItemDrop().getItemStack())
                .ifPresent(customItem -> customItem.onDrop(player, event));
    }

    @EventHandler
    public void onClick(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof final Player player)) {
            return;
        }

        final var item = event.getCurrentItem();
        if (item == null) {
            return;
        }

        this.itemService.findByIcon(player, item).ifPresent(customItem -> customItem.onInventoryClick(player, event));
    }
}
