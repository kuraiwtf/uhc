package dev.kurai.uhc.menu.scenario;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.game.scenario.AbstractScenario;
import dev.kurai.uhc.game.scenario.ScenarioService;
import dev.kurai.uhc.menu.button.GlassButton;
import dev.kurai.uhc.menu.scenario.button.ScenarioButton;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.menu.template.PaginationTemplate;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.pagination.PaginatedMenu;
import net.j4c0b3y.api.menu.pagination.PaginationSlot;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static net.kyori.adventure.text.Component.translatable;

public final class ScenarioViewMenu extends PaginatedMenu {

    private static final Button GLASS = new GlassButton(new ItemStack(Material.GRAY_STAINED_GLASS_PANE));

    private final ScenarioService scenarioService;
    private final Locale locale;

    public ScenarioViewMenu(final Player player, final ScenarioService scenarioService) {
        super("uhc.menu.scenario.title", MenuSize.FIVE, player);
        this.scenarioService = scenarioService;
        this.locale = UltraHardcoreAPI.getInstance().localeService().locale(player);
    }

    @Override
    public List<Button> getEntries() {
        return this.scenarioService.getEnabledScenarios().stream()
                .sorted(Comparator.comparing(AbstractScenario::getName))
                .map(scenario -> new ScenarioButton(scenario, this.locale))
                .map(Button.class::cast)
                .toList();
    }

    @Override
    public void setup(final BackgroundLayer background, final ForegroundLayer foreground) {
        this.apply(new BorderTemplate(new ItemStack(Material.LIME_STAINED_GLASS_PANE)));
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new PaginationTemplate());

        for (final int i : new int[] {2, 3, 5, 6, 18, 26, 38, 39, 41, 42}) {
            background.set(i, GLASS);
        }

        foreground.center(new PaginationSlot(this));

        if (this.getEntries().isEmpty()) {
            foreground.set(22, new EmptyButton(this.locale));
        }
    }

    private static final class EmptyButton extends Button {

        private final Locale locale;

        private EmptyButton(final Locale locale) {
            this.locale = locale;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.RED_DYE)
                    .name(translatable("uhc.menu.scenario.empty.name"), this.locale)
                    .lore(translatable("uhc.menu.scenario.empty.lore"), this.locale)
                    .asItemStack();
        }
    }
}
