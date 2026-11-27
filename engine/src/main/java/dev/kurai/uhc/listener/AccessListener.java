package dev.kurai.uhc.listener;

import dev.kurai.uhc.game.host.HostService;
import dev.kurai.uhc.whitelist.WhitelistService;
import io.papermc.paper.event.player.PlayerServerFullCheckEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.util.UUID;

import static dev.kurai.uhc.game.GameService.WHITELIST_OPTION;

public final class AccessListener implements Listener {

    private final HostService hostService;
    private final WhitelistService whitelistService;

    public AccessListener(final HostService hostService, final WhitelistService whitelistService) {
        this.hostService = hostService;
        this.whitelistService = whitelistService;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFullCheck(final PlayerServerFullCheckEvent event) {
        final UUID uniqueId = event.getPlayerProfile().getId();
        if (!event.isAllowed() && uniqueId != null && this.hostService.hasHostAccess(uniqueId)) {
            event.allow(true);
        }
    }

    @EventHandler
    public void onJoin(final AsyncPlayerPreLoginEvent event) {
        final UUID uniqueId = event.getUniqueId();
        if (WHITELIST_OPTION.getValue()
                && !this.whitelistService.whitelisted(uniqueId)
                && !this.hostService.hasHostAccess(uniqueId)) {
            event.setLoginResult(AsyncPlayerPreLoginEvent.Result.KICK_WHITELIST);
            event.setKickMessage("§cVous n'êtes pas dans la liste blanche de la partie.");
        }
    }
}
