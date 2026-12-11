package dev.kurai.uhc.item.builtin;

import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

import static net.kyori.adventure.text.Component.translatable;

public final class LogoutItem extends CustomItem {

    private static final String IDENTIFIER = "logout";

    public LogoutItem() {
        super(IDENTIFIER, 8, false, false);
    }

    @Override
    public ItemStack provideIcon(final Player player, final Locale locale) {
        return new ItemBuilder(Material.DARK_OAK_DOOR)
                .name(translatable(this.translationKey.append("name").key()), locale)
                .lore(translatable(this.translationKey.append("lore").key()), locale)
                .glowing(true)
                .asItemStack();
    }

    @Override
    public void onInteract(final Player player, final PlayerInteractEvent event) {
        event.setCancelled(true);
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        player.kickPlayer("A bientôt");
    }
}
