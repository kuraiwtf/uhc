package dev.kurai.uhc.i18n;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLocaleChangeEvent;
import org.bukkit.plugin.Plugin;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class LocaleListener implements Listener {

    private final Plugin plugin;
    private final LocaleService localeService;

    public LocaleListener(final Plugin plugin, final LocaleService localeService) {
        this.plugin = plugin;
        this.localeService = localeService;
    }

    @EventHandler
    public void onLocaleChange(final PlayerLocaleChangeEvent event) {
        final Player player = event.getPlayer();
        if (this.localeService.chosenLocale(player).isPresent()) {
            return;
        }

        Bukkit.getScheduler().runTask(this.plugin, () -> {
            if (player.isOnline()) {
                this.localeService.refresh(player);
            }
        });
    }
}
