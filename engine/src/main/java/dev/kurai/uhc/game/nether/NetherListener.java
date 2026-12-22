package dev.kurai.uhc.game.nether;

import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.world.WorldService;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.PortalType;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jspecify.annotations.Nullable;

import static dev.kurai.uhc.game.configuration.nether.NetherConfiguration.*;

public final class NetherListener implements Listener {

    private static final double PORTAL_BORDER_MARGIN = 16;

    private final WorldService worldService;

    public NetherListener(final WorldService worldService) {
        this.worldService = worldService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPortal(final PlayerPortalEvent event) {
        if (event.getCause() != TeleportCause.NETHER_PORTAL) {
            return;
        }

        if (this.isAccessDenied(event.getFrom())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(CC.prefix("L'accès au&c Nether&f est&c désactivé&f."));
            return;
        }

        final Location destination = this.destination(event.getFrom());
        if (destination != null) {
            event.setTo(destination);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityPortal(final EntityPortalEvent event) {
        if (event.getPortalType() != PortalType.NETHER) {
            return;
        }

        if (this.isAccessDenied(event.getFrom())) {
            event.setCancelled(true);
            return;
        }

        final Location destination = this.destination(event.getFrom());
        if (destination != null) {
            event.setTo(destination);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBrew(final BrewEvent event) {
        final var results = event.getResults();
        for (int slot = 0; slot < results.size(); slot++) {
            final ItemStack result = results.get(slot);
            if (result.equals(event.getContents().getItem(slot)) || !isForbidden(result)) {
                continue;
            }

            event.setCancelled(true);
            event.getContents()
                    .getViewers()
                    .forEach(viewer -> viewer.sendMessage(CC.prefix("Cette&c potion&f est&c désactivée&f.")));
            return;
        }
    }

    private boolean isAccessDenied(final Location from) {
        return !ACCESS_OPTION.getValue() && from.getWorld().equals(this.worldService.getWorld());
    }

    private @Nullable Location destination(final Location from) {
        final World world = this.worldService.getWorld();
        final World nether = this.worldService.getNetherWorld();

        final World target;
        if (from.getWorld().equals(world)) {
            target = nether;
        } else if (from.getWorld().equals(nether)) {
            target = world;
        } else {
            return null;
        }

        final double scale = from.getWorld().getCoordinateScale() / target.getCoordinateScale();
        final var border = target.getWorldBorder();
        final Location center = border.getCenter();
        final double radius = Math.max(0, border.getSize() / 2 - PORTAL_BORDER_MARGIN);
        return new Location(
                target,
                Math.clamp(from.getX() * scale, center.getX() - radius, center.getX() + radius),
                from.getY(),
                Math.clamp(from.getZ() * scale, center.getZ() - radius, center.getZ() + radius),
                from.getYaw(),
                from.getPitch());
    }

    private static boolean isForbidden(final ItemStack item) {
        if (!(item.getItemMeta() instanceof final PotionMeta meta)) {
            return false;
        }

        if (!POTIONS_OPTION.getValue()) {
            return true;
        }

        if (!SPLASH_POTIONS_OPTION.getValue() && item.getType() != Material.POTION) {
            return true;
        }

        final PotionType type = meta.getBasePotionType();
        return type != null && !isPotionTypeEnabled(type);
    }
}
