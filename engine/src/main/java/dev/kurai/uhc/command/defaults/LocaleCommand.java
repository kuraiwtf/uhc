package dev.kurai.uhc.command.defaults;

import dev.kurai.uhc.command.annotation.Command;
import dev.kurai.uhc.command.annotation.CommandMeta;
import dev.kurai.uhc.command.annotation.DefaultCommand;
import dev.kurai.uhc.command.annotation.SubCommand;
import dev.kurai.uhc.command.argument.annotation.Argument;
import dev.kurai.uhc.i18n.LocaleService;
import dev.kurai.uhc.profile.ProfileService;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

@Command(@CommandMeta(name = "lang", aliases = {"language", "langue"}))
public final class LocaleCommand {

    private final LocaleService localeService;
    private final ProfileService profileService;

    public LocaleCommand(final LocaleService localeService, final ProfileService profileService) {
        this.localeService = localeService;
        this.profileService = profileService;
    }

    @DefaultCommand
    public void current(final Player player) {
        final String key = this.localeService.chosenLocale(player).isPresent()
                ? "uhc.command.lang.current"
                : "uhc.command.lang.current.client";
        this.send(player, translatable(key).arguments(text(this.localeService.locale(player).toString())));
    }

    @SubCommand(@CommandMeta(name = "set", description = "Choisir votre langue"))
    public void set(final Player player, final @Argument(name = "langue") @Nullable Locale locale) {
        if (locale == null) {
            return;
        }

        this.localeService.setLocale(player, locale);
        this.send(player, translatable("uhc.command.lang.set").arguments(text(locale.toString())));
    }

    @SubCommand(@CommandMeta(name = "reset", description = "Utiliser la langue de votre jeu"))
    public void reset(final Player player) {
        this.localeService.resetLocale(player);
        this.send(player, translatable("uhc.command.lang.reset").arguments(text(player.locale().toString())));
    }

    private void send(final Player player, final Component message) {
        this.profileService.getOrCreateProfile(player).sendMessage(message);
    }
}
