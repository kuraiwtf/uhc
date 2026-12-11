package dev.kurai.uhc.i18n;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import java.util.Collection;
import java.util.Locale;
import java.util.Optional;

@NullMarked
public interface LocaleService {

    Locale locale(final Player player);

    Optional<Locale> chosenLocale(final Player player);

    Collection<Locale> availableLocales();

    void setLocale(final Player player, final Locale locale);

    void resetLocale(final Player player);

    void refresh(final Player player);

    default Component render(final Player player, final Component component) {
        return this.render(this.locale(player), component);
    }

    Component render(final Locale locale, final Component component);

    default void sendMessage(final Player player, final Component component) {
        player.sendMessage(this.render(player, component));
    }

    default void sendActionBar(final Player player, final Component component) {
        player.sendActionBar(this.render(player, component));
    }
}
