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

import static dev.kurai.uhc.game.configuration.border.BorderConfiguration.FINAL_SIZE_OPTION;
import static dev.kurai.uhc.game.configuration.border.BorderConfiguration.INITIAL_SIZE_OPTION;
import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class BorderSizeConfigurationMenu extends Menu {

    private final BorderSizeType type;

    public BorderSizeConfigurationMenu(final Player player, final BorderSizeType type) {
        super(type == BorderSizeType.INITIAL ? "Taille initiale" : "Taille finale", MenuSize.THREE, player);
        this.type = type;
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new BorderTemplate(new ItemStack(
                this.type == BorderSizeType.INITIAL ? Material.GREEN_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE)));

        front.set(10, new ValueModifierButton(this.type, Material.RED_BANNER, -100));
        front.set(11, new ValueModifierButton(this.type, Material.ORANGE_BANNER, -50));
        front.set(12, new ValueModifierButton(this.type, Material.YELLOW_BANNER, -10));
        front.set(13, new ValueButton(this.type));
        front.set(14, new ValueModifierButton(this.type, Material.LIGHT_BLUE_BANNER, 10));
        front.set(15, new ValueModifierButton(this.type, Material.LIME_BANNER, 50));
        front.set(16, new ValueModifierButton(this.type, Material.GREEN_BANNER, 100));
    }

    public enum BorderSizeType {
        INITIAL,
        FINAL
    }

    private static final class ValueModifierButton extends Button {

        private final BorderSizeType type;
        private final Material banner;
        private final int modifier;

        private ValueModifierButton(final BorderSizeType type, final Material banner, final int modifier) {
            this.type = type;
            this.banner = banner;
            this.modifier = modifier;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(this.banner)
                    .name(this.modifier > 0 ? "&a+" + this.modifier : "&c" + this.modifier)
                    .amount(Math.abs(this.modifier))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var option = this.type == BorderSizeType.INITIAL ? INITIAL_SIZE_OPTION : FINAL_SIZE_OPTION;
            final var currentValue = option.getValue();
            final int min = this.type == BorderSizeType.INITIAL ? 100 : 50;
            final int max = this.type == BorderSizeType.INITIAL ? 5000 : 2500;
            final var newValue = Math.max(min, Math.min(max, currentValue + this.modifier));
            option.setValue(newValue);
            click.getMenu().update();
        }
    }

    private static final class ValueButton extends Button {

        private final BorderSizeType type;

        private ValueButton(final BorderSizeType type) {
            this.type = type;
        }

        @Override
        public ItemStack getIcon() {
            final var option = this.type == BorderSizeType.INITIAL ? INITIAL_SIZE_OPTION : FINAL_SIZE_OPTION;
            final var size = option.getValue();
            final var color = this.type == BorderSizeType.INITIAL ? "&a" : "&c";
            final var material =
                    this.type == BorderSizeType.INITIAL ? Material.GREEN_STAINED_GLASS : Material.RED_STAINED_GLASS;

            return new ItemBuilder(material)
                    .name(color + "&l" + (this.type == BorderSizeType.INITIAL ? "Taille initiale" : "Taille finale"))
                    .lore(
                            "",
                            color + " " + SQUARE + "&f Taille: " + color + size,
                            "",
                            "&7"
                                    + BAR
                                    + "&f La taille "
                                    + (this.type == BorderSizeType.INITIAL ? "initiale" : "finale")
                                    + " de la",
                            "  bordure"
                                    + (this.type == BorderSizeType.INITIAL
                                            ? " au &adébut&f de la partie."
                                            : " après &créduction&f."),
                            "")
                    .amount(Math.min(size / 10, 64))
                    .asItemStack();
        }
    }
}
