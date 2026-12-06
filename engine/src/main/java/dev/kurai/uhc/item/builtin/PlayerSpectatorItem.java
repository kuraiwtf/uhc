package dev.kurai.uhc.item.builtin;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.menu.spectator.BuiltinPlayerListMenu;
import dev.kurai.uhc.module.AbstractModule;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.Menu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class PlayerSpectatorItem extends CustomItem {

    private final UltraHardcoreAPI ultraHardcore;

    public PlayerSpectatorItem(final UltraHardcoreAPI ultraHardcore) {
        super("player_spectator", 4, false, true);
        this.ultraHardcore = ultraHardcore;
    }

    @Override
    public ItemStack provideIcon(final Player player) {
        return new ItemBuilder(Material.COMPASS)
                .name("&b&lJoueurs&8 " + CC.SQUARE + "&7 Clic-Droit")
                .lore("", "&7" + CC.BAR + "&f Permet de voir les joueurs de la partie.", "")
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
