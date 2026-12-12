package dev.kurai.uhc.listener.game;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.ecs.component.defaults.NameComponent;
import dev.kurai.uhc.event.defaults.game.GameStartEvent;
import dev.kurai.uhc.event.defaults.host.HostAccessUpdateEvent;
import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.item.ItemService;
import dev.kurai.uhc.profile.ProfileService;
import dev.kurai.uhc.util.SpectatorVisibility;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

@NullMarked
public final class WaitingListener implements Listener {

    private final UltraHardcoreAPI ultraHardcore;

    public WaitingListener(final UltraHardcoreAPI ultraHardcore) {
        this.ultraHardcore = ultraHardcore;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        player.teleport(this.ultraHardcore.spawnLocation());
        player.setGameMode(GameMode.SURVIVAL);
        player.setFallDistance(0.0f);
        player.setExp(0.0F);
        player.setLevel(0);
        player.setFoodLevel(20);
        player.setSaturation(20f);
        player.setWalkSpeed(0.2F);
        player.setFallDistance(0f);
        final AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(20);
        }
        player.setHealth(20f);
        player.getInventory().setContents(new ItemStack[36]);
        player.getInventory().setArmorContents(new ItemStack[4]);
        for (final var effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }

        final var profile = this.ultraHardcore.profileService().getOrCreateProfile(player);
        this.ultraHardcore
                .plugin()
                .getLogger()
                .info("Created profile for %s (%s)."
                        .formatted(profile.getName(), profile.getId().toString()));
        profile.addComponent(new NameComponent(player.getName()));

        final Server server = player.getServer();
        this.broadcastActionBar(server, translatable("uhc.join")
                .arguments(player.name(), text(server.getOnlinePlayers().size()), text(server.getMaxPlayers())));

        for (final CustomItem item :
                this.ultraHardcore.itemService().findAllBy(customItem -> !customItem.spectatorOnly())) {
            if (!item.hostOnly()
                    || this.ultraHardcore.gameService().hostService().hasHostAccess(player)) {
                this.setItem(player, item.slot(), item.getClass());
            }
        }

        SpectatorVisibility.refresh(this.ultraHardcore);
    }

    @EventHandler
    public void onQuit(final PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final Server server = player.getServer();
        this.broadcastActionBar(server, translatable("uhc.quit")
                .arguments(player.name(), text(server.getOnlinePlayers().size() - 1), text(server.getMaxPlayers())));
    }

    private void broadcastActionBar(final Server server, final Component message) {
        final ProfileService profileService = this.ultraHardcore.profileService();
        for (final Player online : server.getOnlinePlayers()) {
            profileService.getOrCreateProfile(online).sendActionBar(message);
        }
    }

    @EventHandler
    public void onHostUpdate(final HostAccessUpdateEvent event) {
        final var player = Bukkit.getPlayer(event.getId());
        if (player == null) {
            return;
        }

        for (final CustomItem item :
                this.ultraHardcore.itemService().findAllBy(customItem -> !customItem.spectatorOnly())) {
            if (!item.hostOnly()) {
                continue;
            }

            final int slot = item.slot();
            if (event.getStatus() == HostAccessUpdateEvent.Status.ALLOWED) {
                this.setItem(player, slot, item.getClass());
            } else {
                player.getInventory().setItem(slot, new ItemStack(Material.AIR));
            }
        }
    }

    private void setItem(final Player player, final int slot, final Class<? extends CustomItem> clazz) {
        final ItemService itemService = this.ultraHardcore.itemService();
        itemService
                .findByClass(clazz)
                .ifPresent(item -> player.getInventory().setItem(slot, itemService.createIcon(item, player)));
    }

    @EventHandler
    public void onEntityDamage(final EntityDamageEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onFoodLevelChange(final FoodLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerMove(final PlayerMoveEvent event) {
        final var player = event.getPlayer();
        if (event.getTo().getBlockY() > 0) {
            return;
        }

        player.teleport(this.ultraHardcore.spawnLocation());
    }

    @EventHandler
    public void onBlockPlace(final BlockPlaceEvent event) {
        if (event.getPlayer().isOp()) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockBreak(final BlockBreakEvent event) {
        if (event.getPlayer().isOp()) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerArmorStandManipulate(final PlayerArmorStandManipulateEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerInteract(final PlayerInteractEvent event) {
        if (event.getPlayer().isOp()) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void onGameStart(final GameStartEvent event) {
        this.ultraHardcore.eventService().unregisterListener(this);
    }
}
