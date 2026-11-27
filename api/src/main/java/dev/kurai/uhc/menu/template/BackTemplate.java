package dev.kurai.uhc.menu.template;

import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.Menu;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.template.Template;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class BackTemplate implements Template {

    private final Menu parentMenu;

    public BackTemplate(final Menu parentMenu) {
        this.parentMenu = parentMenu;
    }

    @Override
    public void apply(final BackgroundLayer background, final ForegroundLayer foreground) {
        if (this.parentMenu == null) {
            return;
        }

        foreground.set(background.getMenu().getTotalSlots() - 5, new Button() {
            @Override
            public ItemStack getIcon() {
                return new ItemBuilder(Material.PLAYER_HEAD)
                        .name("&cRevenir en arrière")
                        .asItemStack();
            }

            @Override
            public void onClick(final ButtonClick click) {
                BackTemplate.this.parentMenu.open();
            }
        });
    }
}
