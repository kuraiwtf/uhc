package dev.kurai.uhc.command.argument.builtin.uhc;

import dev.kurai.uhc.command.argument.ArgumentResolver;
import dev.kurai.uhc.i18n.LocaleService;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Locale;

import static dev.kurai.uhc.util.CC.prefix;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

public final class LocaleArgumentResolver implements ArgumentResolver<@Nullable Locale> {

    private final LocaleService localeService;

    public LocaleArgumentResolver(final LocaleService localeService) {
        this.localeService = localeService;
    }

    @Override
    public @Nullable Locale resolve(final CommandSender sender, final String argument) {
        final Locale found = this.localeService.availableLocales().stream()
                .filter(locale -> locale.toString().equalsIgnoreCase(argument)
                        || locale.toLanguageTag().equalsIgnoreCase(argument))
                .findFirst()
                .orElse(null);

        if (found == null) {
            final Component message = prefix()
                    .append(translatable("uhc.command.lang.unknown").arguments(text(argument)))
                    .build();
            if (sender instanceof final Player player) {
                this.localeService.sendMessage(player, message);
            } else {
                sender.sendMessage(message);
            }
        }

        return found;
    }

    @Override
    public Collection<String> complete(final CommandSender sender, final String argument) {
        return this.localeService.availableLocales().stream()
                .map(Locale::toString)
                .filter(locale -> locale.toLowerCase(Locale.ROOT).startsWith(argument.toLowerCase(Locale.ROOT)))
                .toList();
    }
}
