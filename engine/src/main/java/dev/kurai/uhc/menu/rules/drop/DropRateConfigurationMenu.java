package dev.kurai.uhc.menu.rules.drop;

import dev.kurai.uhc.game.drop.AbstractDropRateModifier;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.util.CC;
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

@NullMarked
public final class DropRateConfigurationMenu extends Menu {

    private final AbstractDropRateModifier modifier;

    public DropRateConfigurationMenu(final Player player, final AbstractDropRateModifier modifier) {
        super(modifier.getName(), MenuSize.THREE, player);
        this.modifier = modifier;
    }

    @Override
    public void setup(final BackgroundLayer background, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new BorderTemplate(new ItemStack(Material.LIME_STAINED_GLASS_PANE)));

        front.set(10, new ValueModifierButton(this.modifier, Material.RED_BANNER, -10));
        front.set(11, new ValueModifierButton(this.modifier, Material.ORANGE_BANNER, -5));
        front.set(12, new ValueModifierButton(this.modifier, Material.YELLOW_BANNER, -1));
        front.set(13, new ValueButton(this.modifier));
        front.set(14, new ValueModifierButton(this.modifier, Material.LIGHT_BLUE_BANNER, 1));
        front.set(15, new ValueModifierButton(this.modifier, Material.LIME_BANNER, 5));
        front.set(16, new ValueModifierButton(this.modifier, Material.GREEN_BANNER, 10));
    }

    private static final class ValueModifierButton extends Button {

        private final AbstractDropRateModifier dropRateModifier;
        private final Material banner;
        private final int modifier;

        private ValueModifierButton(
                final AbstractDropRateModifier dropRateModifier, final Material banner, final int modifier) {
            this.dropRateModifier = dropRateModifier;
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
            this.dropRateModifier.setDropRate(
                    Math.max(Math.min(100, this.dropRateModifier.getDropRate() + this.modifier), 0));
            click.getMenu().update();
        }
    }

    private static final class ValueButton extends Button {

        private final AbstractDropRateModifier modifier;

        private ValueButton(final AbstractDropRateModifier modifier) {
            this.modifier = modifier;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(this.modifier.getIcon())
                    .amount(this.modifier.getDropRate())
                    .name("&a&l" + this.modifier.getName())
                    .lore("", "&a " + CC.SQUARE + "&f Taux de drop: &a%d%%".formatted(this.modifier.getDropRate()), "")
                    .asItemStack();
        }
    }
}
