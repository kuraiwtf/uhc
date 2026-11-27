package dev.kurai.uhc.menu.rules.cycle;

import dev.kurai.uhc.game.cycle.CycleService;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.util.ItemBuilder;
import dev.kurai.uhc.util.TimeUtil;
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

import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class CycleTimeMenu extends Menu {

    private static final int MIN_DURATION = 5 * 60;
    private static final int MAX_DURATION = 30 * 60;

    private final CycleService cycleService;

    public CycleTimeMenu(final Player player, final CycleService cycleService) {
        super("Durée du cycle", MenuSize.THREE, player);
        this.cycleService = cycleService;
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new BorderTemplate(new ItemStack(Material.ORANGE_STAINED_GLASS_PANE)));

        front.set(10, new ValueModifierButton(Material.RED_BANNER, -5 * 60, this.cycleService));
        front.set(11, new ValueModifierButton(Material.ORANGE_BANNER, -60, this.cycleService));
        front.set(12, new ValueModifierButton(Material.YELLOW_BANNER, -30, this.cycleService));
        front.set(13, new ValueButton(this.cycleService));
        front.set(14, new ValueModifierButton(Material.LIGHT_BLUE_BANNER, 30, this.cycleService));
        front.set(15, new ValueModifierButton(Material.LIME_BANNER, 60, this.cycleService));
        front.set(16, new ValueModifierButton(Material.GREEN_BANNER, 5 * 60, this.cycleService));
    }

    private static final class ValueModifierButton extends Button {

        private final Material banner;
        private final int modifier;
        private final CycleService cycleService;

        private ValueModifierButton(final Material banner, final int modifier, final CycleService cycleService) {
            this.banner = banner;
            this.modifier = modifier;
            this.cycleService = cycleService;
        }

        @Override
        public ItemStack getIcon() {
            final String modifierStr = TimeUtil.formatDuration(Math.abs(this.modifier * 1000L));
            return new ItemBuilder(this.banner)
                    .name((this.modifier > 0 ? "&a+" : "&c-") + modifierStr)
                    .amount(Math.max(1, Math.abs(this.modifier / 60)))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            this.cycleService.totalCycleDuration(
                    Math.clamp(this.cycleService.totalCycleDuration() + this.modifier, MIN_DURATION, MAX_DURATION));
            click.getMenu().update();
        }
    }

    private static final class ValueButton extends Button {

        private final CycleService cycleService;

        private ValueButton(final CycleService cycleService) {
            this.cycleService = cycleService;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.CLOCK)
                    .name("&6&lDurée du cycle")
                    .lore(
                            "",
                            "&6 "
                                    + SQUARE
                                    + "&f Durée: &b"
                                    + TimeUtil.formatDuration(this.cycleService.totalCycleDuration() * 1000L),
                            "",
                            "   &2" + SQUARE + "&f Min:&a " + TimeUtil.formatDuration(MIN_DURATION * 1000L),
                            "   &4" + SQUARE + "&f Max:&c " + TimeUtil.formatDuration(MAX_DURATION * 1000L),
                            "")
                    .asItemStack();
        }
    }
}
