package dev.kurai.uhc.item.builtin;

import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

import static net.kyori.adventure.text.Component.translatable;
import static org.bukkit.event.block.Action.RIGHT_CLICK_AIR;
import static org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK;

public final class JumpItem extends CustomItem {

    private static final String IDENTIFIER = "jump";

    public JumpItem() {
        super(IDENTIFIER, 7, false, false);
    }

    @Override
    public ItemStack provideIcon(final Player player, final Locale locale) {
        return new ItemBuilder(Material.FEATHER)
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

        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1f);
    }
}
