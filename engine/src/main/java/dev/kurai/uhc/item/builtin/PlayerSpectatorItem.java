package dev.kurai.uhc.item.builtin;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.menu.spectator.BuiltinPlayerListMenu;
import dev.kurai.uhc.module.AbstractModule;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

import static net.kyori.adventure.text.Component.translatable;

public final class PlayerSpectatorItem extends CustomItem {

    private static final String IDENTIFIER = "player_spectator";

    private final UltraHardcoreAPI ultraHardcore;

    public PlayerSpectatorItem(final UltraHardcoreAPI ultraHardcore) {
        super(IDENTIFIER, 4, false, true);
        this.ultraHardcore = ultraHardcore;
    }

    @Override
    public ItemStack provideIcon(final Player player, final Locale locale) {
        return new ItemBuilder(Material.COMPASS)
                .name(translatable(this.translationKey.append("name").key()), locale)
                .lore(translatable(this.translationKey.append("lore").key()), locale)
                .glowing(true)
                .asItemStack();
    }

    @Override
    public void onInventoryClick(final Player player, final InventoryClickEvent event) {
        event.setCancelled(true);
        final AbstractModule module = this.ultraHardcore.moduleService().getCurrentModule();
        final Menu moduleListMenu = module.providePlayerListMenu(player);
        if (moduleListMenu == null) {
            new BuiltinPlayerListMenu(player, this.ultraHardcore).open();
            return;
        }

        moduleListMenu.open();
    }
}
