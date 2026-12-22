package dev.kurai.uhc.menu.rules.nether;

import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.ModernBorderTemplate;
import dev.kurai.uhc.util.ItemBuilder;
import dev.kurai.uhc.util.api.option.Option;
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

import static dev.kurai.uhc.game.configuration.nether.NetherConfiguration.POTION_TYPE_OPTIONS;
import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class NetherConfigurationMenu extends Menu {

    public NetherConfigurationMenu(final Player player) {
        super("Configuration du Nether", MenuSize.THREE, player);
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new ModernBorderTemplate(
                new ItemStack(Material.RED_STAINED_GLASS_PANE), new ItemStack(Material.GRAY_STAINED_GLASS_PANE)));

        front.set(10, new SettingButton(NetherSetting.ACCESS));
        front.set(12, new SettingButton(NetherSetting.POTIONS));
        front.set(13, new PotionTypesButton());
        front.set(14, new SettingButton(NetherSetting.UPGRADED));
        front.set(15, new SettingButton(NetherSetting.EXTENDED));
        front.set(16, new SettingButton(NetherSetting.SPLASH));
    }

    private static final class PotionTypesButton extends Button {

        @Override
        public ItemStack getIcon() {
            final long enabledTypes = POTION_TYPE_OPTIONS.values().stream()
                    .filter(Option::getValue)
                    .count();
            return new ItemBuilder(Material.POTION)
                    .name("&b&lTypes de potions")
                    .lore(
                            "",
                            "&b " + SQUARE + "&f Activés: &b" + enabledTypes + "&7/&b" + POTION_TYPE_OPTIONS.size(),
                            "",
                            "&7" + BAR + "&f Permet d'autoriser ou non",
                            "  chaque&b type de potion&f.",
                            "",
                            "&6» &eCliquez-ici pour configurer",
                            "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var typesMenu = new PotionTypesMenu(menu.getPlayer(), true);
            typesMenu.setPreviousMenu(menu);
            typesMenu.open();
        }
    }

    private static final class SettingButton extends Button {

        private final NetherSetting setting;

        private SettingButton(final NetherSetting setting) {
            this.setting = setting;
        }

        @Override
        public ItemStack getIcon() {
            final boolean enabled = this.setting.getOption().getValue();
            return new ItemBuilder(this.setting.getMaterial())
                    .name(this.setting.getColor() + "&l" + this.setting.getName())
                    .lore(
                            "",
                            this.setting.getColor() + " " + SQUARE + "&f Statut: " + (enabled ? "&aOui" : "&cNon"),
                            "",
                            "&7" + BAR + "&f Permet d'autoriser ou non",
                            "  " + this.setting.getDescription(),
                            "",
                            "&6» &eCliquez-ici pour " + (enabled ? "désactiver" : "activer"),
                            "")
                    .glowing(enabled)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var option = this.setting.getOption();
            option.setValue(!option.getValue());
            click.getMenu().update();
        }
    }
}
