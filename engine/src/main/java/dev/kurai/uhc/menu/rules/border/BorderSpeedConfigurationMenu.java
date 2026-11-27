package dev.kurai.uhc.menu.rules.border;

import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.Menu;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import static dev.kurai.uhc.game.configuration.border.BorderConfiguration.SHRINK_SPEED_OPTION;
import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class BorderSpeedConfigurationMenu extends Menu {

    public BorderSpeedConfigurationMenu(final Player player) {
        super("Vitesse de réduction", MenuSize.THREE, player);
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new BorderTemplate(new ItemStack(Material.CYAN_STAINED_GLASS_PANE)));

        front.set(10, new ValueModifierButton(Material.RED_BANNER, -1.0f));
        front.set(11, new ValueModifierButton(Material.ORANGE_BANNER, -0.5f));
        front.set(12, new ValueModifierButton(Material.YELLOW_BANNER, -0.1f));
        front.set(13, new ValueButton());
        front.set(14, new ValueModifierButton(Material.LIGHT_BLUE_BANNER, 0.1f));
        front.set(15, new ValueModifierButton(Material.LIME_BANNER, 0.5f));
        front.set(16, new ValueModifierButton(Material.GREEN_BANNER, 1.0f));
    }

    private static final class ValueModifierButton extends Button {

        private final Material banner;
        private final float modifier;

        private ValueModifierButton(final Material banner, final float modifier) {
            this.banner = banner;
            this.modifier = modifier;
        }

        @Override
        public ItemStack getIcon() {
            final var modifierStr = String.format("%.1f", Math.abs(this.modifier));
            return new ItemBuilder(this.banner)
                    .name(this.modifier > 0 ? "&a+" + modifierStr : "&c-" + modifierStr)
                    .amount((int) Math.max(1, Math.abs(this.modifier * 10)))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var currentValue = SHRINK_SPEED_OPTION.getValue();
            final var newValue = Math.max(0.1f, Math.min(10.0f, currentValue + this.modifier));
            SHRINK_SPEED_OPTION.setValue(newValue);
            click.getMenu().update();
        }
    }

    private static final class ValueButton extends Button {

        @Override
        public ItemStack getIcon() {
            final var speed = SHRINK_SPEED_OPTION.getValue();
            return new ItemBuilder(Material.FEATHER)
                    .name("&b&lVitesse de réduction")
                    .lore(
                            "",
                            "&b " + SQUARE + "&f Vitesse: &b" + String.format("%.1f", speed) + "x",
                            "",
                            "&7" + BAR + "&f La vitesse à laquelle",
                            "  la bordure se &bréduit&f.",
                            "")
                    .asItemStack();
        }
    }
}
