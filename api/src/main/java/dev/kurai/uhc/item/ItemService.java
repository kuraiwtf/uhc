package dev.kurai.uhc.item;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public interface ItemService {

    Collection<CustomItem> findAllBy(
            final Predicate<CustomItem> filter,
            final Collector<? super CustomItem, ?, ? extends Collection<CustomItem>> collector);

    default Collection<CustomItem> findAllBy(final Predicate<CustomItem> filter) {
        return this.findAllBy(filter, Collectors.toList());
    }

    default Collection<CustomItem> findAll() {
        return this.findAllBy(_ -> true);
    }

    default Collection<CustomItem> findAllByHostOnly() {
        return this.findAllBy(CustomItem::hostOnly);
    }

    default Collection<CustomItem> findAllBySpectatorOnly() {
        return this.findAllBy(CustomItem::spectatorOnly);
    }

    void registerItem(final CustomItem item);

    default void registerItems(final CustomItem... items) {
        for (final var item : items) {
            this.registerItem(item);
        }
    }

    void unregisterItem(final CustomItem item);

    default void unregisterItems(final CustomItem... items) {
        for (final var item : items) {
            this.unregisterItem(item);
        }
    }

    Optional<CustomItem> findByIdentifier(final String identifier);

    Optional<CustomItem> findByIcon(final ItemStack icon);

    ItemStack createIcon(final CustomItem item, final Player player);

    void refreshItems(final Player player);

    <T extends CustomItem> Optional<T> findByClass(final Class<T> clazz);
}
