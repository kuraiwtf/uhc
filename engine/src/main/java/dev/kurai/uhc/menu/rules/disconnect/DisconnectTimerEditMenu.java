package dev.kurai.uhc.menu.rules.disconnect;

import com.google.common.collect.Lists;
import dev.kurai.uhc.game.disconnect.DisconnectService;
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

import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

public final class DisconnectTimerEditMenu extends Menu {

    private final DisconnectService disconnectService;

    public DisconnectTimerEditMenu(final Player player, final DisconnectService disconnectService) {
        super("Déconnexion", MenuSize.THREE, player);
        this.disconnectService = disconnectService;
    }

    @Override
    public void setup(final BackgroundLayer background, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new BorderTemplate(new ItemStack(Material.RED_STAINED_GLASS_PANE)));

        front.set(10, new TimeModifierButton(this.disconnectService, Material.RED_BANNER, -5 * 60));
        front.set(11, new TimeModifierButton(this.disconnectService, Material.ORANGE_BANNER, -60));
        front.set(12, new TimeModifierButton(this.disconnectService, Material.YELLOW_BANNER, -30));
        front.set(13, new CurrentValueButton(this.disconnectService));
        front.set(14, new TimeModifierButton(this.disconnectService, Material.LIGHT_BLUE_BANNER, 30));
        front.set(15, new TimeModifierButton(this.disconnectService, Material.LIME_BANNER, 60));
        front.set(16, new TimeModifierButton(this.disconnectService, Material.GREEN_BANNER, 5 * 60));
    }

    private static final class TimeModifierButton extends Button {

        private final DisconnectService disconnectService;
        private final Material banner;
        private final int modifier;

        private TimeModifierButton(
                final DisconnectService disconnectService, final Material banner, final int modifier) {
            this.disconnectService = disconnectService;
            this.banner = banner;
            this.modifier = modifier;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(this.banner)
                    .name((this.modifier > 0 ? "&a+" : "&c") + TimeUtil.formatDuration(this.modifier * 1000L))
                    .amount(Math.max(1, Math.abs(this.modifier) / 60))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            this.disconnectService.disconnectTime(
                    Math.clamp(this.disconnectService.disconnectTime() + (this.modifier), 5 * 60, 20 * 60));
            click.getMenu().update();
        }
    }

    private static final class CurrentValueButton extends Button {

        private final DisconnectService disconnectService;

        private CurrentValueButton(final DisconnectService service) {
            this.disconnectService = service;
        }

        @Override
        public ItemStack getIcon() {
            final var lines = Lists.<String>newArrayList();
            lines.add("");
            lines.add("&6 "
                    + SQUARE
                    + "&f Durée actuelle: &b"
                    + TimeUtil.formatDuration(this.disconnectService.disconnectTime() * 1000L));
            lines.add("");
            lines.add("&7" + BAR + "&f Modifiez le temps avec");
            lines.add("  les boutons autour.");
            lines.add("");

            return new ItemBuilder(Material.CLOCK)
                    .name("&6&lTemps de déconnexion")
                    .lore(lines)
                    .amount(Math.clamp(this.disconnectService.disconnectTime() / 60, 1, 64))
                    .asItemStack();
        }
    }
}
