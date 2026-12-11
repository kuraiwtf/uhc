package dev.kurai.uhc.i18n;

import dev.kurai.i18n4j.Translation;
import dev.kurai.i18n4j.TranslationStore;
import dev.kurai.uhc.item.ItemService;
import dev.kurai.uhc.profile.ProfileService;
import dev.kurai.uhc.profile.component.LocaleComponent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Collectors;

@NullMarked
public final class LocaleServiceImpl implements LocaleService {

    private final ProfileService profileService;
    private final ItemService itemService;
    private final TranslationStore translationStore;

    public LocaleServiceImpl(
            final ProfileService profileService,
            final ItemService itemService,
            final TranslationStore translationStore) {
        this.profileService = profileService;
        this.itemService = itemService;
        this.translationStore = translationStore;
    }

    @Override
    public Locale locale(final Player player) {
        return this.chosenLocale(player).orElseGet(player::locale);
    }

    @Override
    public Optional<Locale> chosenLocale(final Player player) {
        return this.profileService
                .findProfile(player.getUniqueId())
                .map(profile -> profile.getComponent(LocaleComponent.class))
                .map(LocaleComponent::locale);
    }

    @Override
    public Collection<Locale> availableLocales() {
        return this.translationStore.findAll().stream()
                .map(Translation::locale)
                .collect(Collectors.toCollection(
                        () -> new TreeSet<>(Comparator.comparing(Locale::toString))));
    }

    @Override
    public void setLocale(final Player player, final Locale locale) {
        this.profileService.getOrCreateProfile(player).addComponent(new LocaleComponent(locale));
        this.refresh(player);
    }

    @Override
    public void resetLocale(final Player player) {
        this.profileService.getOrCreateProfile(player).removeComponent(LocaleComponent.class);
        this.refresh(player);
    }

    @Override
    public void refresh(final Player player) {
        this.itemService.refreshItems(player);
    }

    @Override
    public Component render(final Locale locale, final Component component) {
        return GlobalTranslator.render(component, locale);
    }
}
