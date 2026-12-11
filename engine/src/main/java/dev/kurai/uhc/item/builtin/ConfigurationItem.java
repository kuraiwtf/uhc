package dev.kurai.uhc.item.builtin;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.menu.ConfigurationMenu;
import dev.kurai.uhc.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

import static net.kyori.adventure.text.Component.translatable;
import static org.bukkit.event.block.Action.RIGHT_CLICK_AIR;
import static org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK;

public final class ConfigurationItem extends CustomItem {

    private static final String IDENTIFIER = "configuration";

    private final UltraHardcoreAPI ultraHardcore;

    public ConfigurationItem(final UltraHardcoreAPI ultraHardcore) {
        super(IDENTIFIER, 4, true, false);
        this.ultraHardcore = ultraHardcore;
    }

    @Override
    public ItemStack provideIcon(final Player player, final Locale locale) {
        return new ItemBuilder(Material.COMPARATOR)
                .name(translatable(this.translationKey.append("name").key()), locale)
                .lore(translatable(this.translationKey.append("lore").key()), locale)
                .glowing(true)
                .asItemStack();
    }

    @Override
    public void onInteract(final Player player, final PlayerInteractEvent event) {
        event.setCancelled(true);
        final var action = event.getAction();
        if (action != RIGHT_CLICK_AIR && action != RIGHT_CLICK_BLOCK) {
            return;
        }

        new ConfigurationMenu(player, this.ultraHardcore).open();
    }
}
