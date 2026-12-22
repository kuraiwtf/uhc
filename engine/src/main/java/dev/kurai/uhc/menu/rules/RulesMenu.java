package dev.kurai.uhc.menu.rules;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.game.cycle.CycleService;
import dev.kurai.uhc.game.drop.DropRateService;
import dev.kurai.uhc.game.enchantment.EnchantmentLimitService;
import dev.kurai.uhc.game.episode.EpisodeService;
import dev.kurai.uhc.game.recipe.RecipeService;
import dev.kurai.uhc.game.rule.GameRuleService;
import dev.kurai.uhc.menu.button.ItemButton;
import dev.kurai.uhc.menu.rules.border.BorderConfigurationMenu;
import dev.kurai.uhc.menu.rules.cycle.CycleTimeMenu;
import dev.kurai.uhc.menu.rules.disconnect.DisconnectMenu;
import dev.kurai.uhc.menu.rules.drop.DropRateMenu;
import dev.kurai.uhc.menu.rules.enchantment.EnchantmentLimitMenu;
import dev.kurai.uhc.menu.rules.episode.EpisodeTimeMenu;
import dev.kurai.uhc.menu.rules.game.GameRulesMenu;
import dev.kurai.uhc.menu.rules.inventory.StartInventoryMenu;
import dev.kurai.uhc.menu.rules.nether.NetherConfigurationMenu;
import dev.kurai.uhc.menu.rules.nether.NetherSetting;
import dev.kurai.uhc.menu.rules.ore.OreLimitMenu;
import dev.kurai.uhc.menu.rules.recipe.RecipeMenu;
import dev.kurai.uhc.menu.rules.timer.TimerDurationMenu;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.ModernBorderTemplate;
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

import java.util.ArrayList;
import java.util.List;

import static dev.kurai.uhc.game.configuration.border.BorderConfiguration.*;
import static dev.kurai.uhc.game.configuration.ore.OreConfiguration.*;
import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class RulesMenu extends Menu {

    private final UltraHardcoreAPI ultraHardcore;

    public RulesMenu(final Player player, final UltraHardcoreAPI ultraHardcore) {
        super("Règles de la partie", MenuSize.FIVE, player);
        this.ultraHardcore = ultraHardcore;
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new ModernBorderTemplate(new ItemStack(Material.RED_STAINED_GLASS_PANE), new ItemStack(Material.GRAY_STAINED_GLASS_PANE)));

        final var gameService = this.ultraHardcore.gameService();
        final var cycleService = gameService.cycleService();
        if (cycleService.enabled()) {
            front.set(4, new CycleButton(cycleService));
        } else {
            front.set(
                    4,
                    new ItemButton(new ItemBuilder(Material.CLOCK)
                            .name("&6&lCycle")
                            .lore(
                                    "",
                                    "&7" + BAR + "&f Il est impossible de",
                                    "&d  configurer&f la durée",
                                    "&f  du&e cycle&f de la partie",
                                    "&f  car il est&c désactivé&f.",
                                    "")
                            .amount(0)
                            .asItemStack()));
        }

        front.set(11, new GameRulesButton(gameService.ruleService()));
        front.set(12, new RecipeButton(gameService.recipeService()));
        front.set(14, new BorderTimerButton(this.ultraHardcore));
        front.set(15, new BorderButton());

        front.set(18, new DropRateButton(gameService.dropRateService()));
        front.set(19, new StartInventoryButton(this.ultraHardcore));
        front.set(22, new NetherButton());
        front.set(25, new EpisodeButton(this.ultraHardcore.gameService().episodeService()));
        front.set(26, new InvincibilityTimerButton(this.ultraHardcore));

        front.set(29, new OreLimitButton());
        front.set(30, new EnchantmentLimitButton(gameService.enchantmentLimitService()));
        front.set(32, new PvPTimerButton(this.ultraHardcore));
        front.set(33, new DisconnectButton(this.ultraHardcore));
    }

    private static final class GameRulesButton extends Button {

        private final GameRuleService ruleService;

        private GameRulesButton(final GameRuleService ruleService) {
            this.ruleService = ruleService;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.COMPARATOR)
                    .name("&c&lRègles de la partie")
                    .lore("", "&7" + BAR + "&r Permet de modifier", "  les&c règles&r de la&d partie&r.", "")
                    .glowing(true)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final Menu previousMenu = click.getMenu();
            final GameRulesMenu menu = new GameRulesMenu(previousMenu.getPlayer(), this.ruleService);
            menu.setPreviousMenu(previousMenu);
            menu.open();
        }
    }

    private static final class RecipeButton extends Button {

        private final RecipeService recipeService;

        private RecipeButton(final RecipeService recipeService) {
            this.recipeService = recipeService;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.CRAFTING_TABLE)
                    .name("&6&lRecettes personnalisées")
                    .lore("", "&7" + BAR + "&r Permet de modifier", "  les&6 recettes&r de la&d partie&r.", "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final Menu previousMenu = click.getMenu();
            final RecipeMenu menu = new RecipeMenu(previousMenu.getPlayer(), this.recipeService);
            menu.setPreviousMenu(previousMenu);
            menu.open();
        }
    }

    private static final class DropRateButton extends Button {

        private final DropRateService dropRateService;

        private DropRateButton(final DropRateService dropRateService) {
            this.dropRateService = dropRateService;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.APPLE)
                    .name("&a&lTaux de drop")
                    .lore(
                            "",
                            "&7" + BAR + "&f Permet de modifier les",
                            "  &ataux de drop&f de certains",
                            "  objets de la partie.",
                            "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var dropRateMenu = new DropRateMenu(menu.getPlayer(), this.dropRateService);
            dropRateMenu.setPreviousMenu(menu);
            dropRateMenu.open();
        }
    }

    private static final class BorderButton extends Button {

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.CYAN_STAINED_GLASS)
                    .name("&3&lBordure")
                    .lore(
                            "",
                            "&3 " + SQUARE + "&f Taille initiale: &a" + INITIAL_SIZE_OPTION.getValue(),
                            "&3 " + SQUARE + "&f Taille finale: &c" + FINAL_SIZE_OPTION.getValue(),
                            "",
                            "&3 " + SQUARE + "&f Vitesse: &b" + "%.1f".formatted(SHRINK_SPEED_OPTION.getValue()),
                            "&3 " + SQUARE + "&f Type: &c"
                                    + BORDER_TYPE_OPTION.getValue().getName(),
                            "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var borderMenu = new BorderConfigurationMenu(menu.getPlayer());
            borderMenu.setPreviousMenu(menu);
            borderMenu.open();
        }
    }

    private static final class NetherButton extends Button {

        @Override
        public ItemStack getIcon() {
            final var lore = new ArrayList<String>();
            lore.add("");
            lore.addAll(NetherSetting.statusLore());
            lore.addAll(List.of(
                    "", "&7" + BAR + "&f Permet de configurer l'accès", "  au&c Nether&f et les&d potions&f.", ""));

            return new ItemBuilder(Material.NETHERRACK)
                    .name("&c&lNether")
                    .lore(lore)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var netherMenu = new NetherConfigurationMenu(menu.getPlayer());
            netherMenu.setPreviousMenu(menu);
            netherMenu.open();
        }
    }

    private static final class PvPTimerButton extends Button {

        private final UltraHardcoreAPI ultraHardcore;

        private PvPTimerButton(final UltraHardcoreAPI ultraHardcore) {
            this.ultraHardcore = ultraHardcore;
        }

        @Override
        public ItemStack getIcon() {
            final var timerService = this.ultraHardcore.gameService().timerService();
            final var pvpTimerOpt = timerService.getTimer("pvp");

            if (pvpTimerOpt.isEmpty()) {
                return new ItemBuilder(Material.BARRIER)
                        .name("&cTimer PvP non trouvé")
                        .asItemStack();
            }

            final var timer = pvpTimerOpt.get();
            final var timeLeft = timer.getTimeLeft() * 1000L;

            return new ItemBuilder(Material.DIAMOND_SWORD)
                    .name("&6&lActivation du PvP")
                    .lore(
                            "",
                            "&6 " + SQUARE + "&f Temps: &b" + TimeUtil.formatDuration(timeLeft),
                            "",
                            "&7" + BAR + "&f Permet de modifier le",
                            "  temps avant l'activation",
                            "  du &cPvP&f dans la partie.",
                            "")
                    .amount(Math.min(Math.max(1, (int) (timeLeft / 60000)), 64))
                    .addFlags(org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var timerService = this.ultraHardcore.gameService().timerService();
            final var timerOpt = timerService.getTimer("pvp");

            if (timerOpt.isEmpty()) {
                return;
            }

            final var configMenu = new TimerDurationMenu(menu.getPlayer(), timerOpt.get());
            configMenu.setPreviousMenu(menu);
            configMenu.open();
        }
    }

    private static final class DisconnectButton extends Button {

        private final UltraHardcoreAPI ultraHardcore;

        private DisconnectButton(final UltraHardcoreAPI ultraHardcore) {
            this.ultraHardcore = ultraHardcore;
        }

        @Override
        public ItemStack getIcon() {
            final int time =
                    this.ultraHardcore.gameService().disconnectService().disconnectTime();
            return new ItemBuilder(Material.DARK_OAK_DOOR)
                    .name("&6&lDéconnexion")
                    .lore(
                            "",
                            "&6 " + SQUARE + "&f Temps: &b" + TimeUtil.formatDuration(time * 1000L),
                            "",
                            "&7" + BAR + "&f Permet de configurer le temps",
                            "  et la stratégie d'élimination",
                            "  des joueurs &chors-ligne&r.",
                            "")
                    .amount(Math.clamp(time / 60, 1, 64))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final Menu menu = click.getMenu();
            final Menu configMenu = new DisconnectMenu(
                    menu.getPlayer(), this.ultraHardcore.gameService().disconnectService());
            configMenu.setPreviousMenu(menu);
            configMenu.open();
        }
    }

    private static final class BorderTimerButton extends Button {

        private final UltraHardcoreAPI ultraHardcore;

        private BorderTimerButton(final UltraHardcoreAPI ultraHardcore) {
            this.ultraHardcore = ultraHardcore;
        }

        @Override
        public ItemStack getIcon() {
            final var timerService = this.ultraHardcore.gameService().timerService();
            final var borderTimerOpt = timerService.getTimer("border");

            if (borderTimerOpt.isEmpty()) {
                return new ItemBuilder(Material.BARRIER)
                        .name("&cTimer Bordure non trouvé")
                        .asItemStack();
            }

            final var timer = borderTimerOpt.get();
            final var timeLeft = timer.getTimeLeft() * 1000L;

            return new ItemBuilder(Material.IRON_BARS)
                    .name("&6&lRéduction de la bordure")
                    .lore(
                            "",
                            "&6 " + SQUARE + "&f Temps: &b" + TimeUtil.formatDuration(timeLeft),
                            "",
                            "&7" + BAR + "&f Permet de modifier le temps",
                            "  avant la &créduction&f de la",
                            "  &cbordure&f dans la partie.",
                            "")
                    .amount(Math.min(Math.max(1, (int) (timeLeft / 60000)), 64))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var timerService = this.ultraHardcore.gameService().timerService();
            final var timerOpt = timerService.getTimer("border");

            if (timerOpt.isEmpty()) {
                return;
            }

            final var configMenu = new TimerDurationMenu(menu.getPlayer(), timerOpt.get());
            configMenu.setPreviousMenu(menu);
            configMenu.open();
        }
    }

    private static final class CycleButton extends Button {

        private final CycleService cycleService;

        private CycleButton(final CycleService cycleService) {
            this.cycleService = cycleService;
        }

        @Override
        public ItemStack getIcon() {
            final int duration = this.cycleService.totalCycleDuration();
            return new ItemBuilder(Material.CLOCK)
                    .name("&6&lDurée d'un cycle")
                    .lore(
                            "",
                            "&6 " + SQUARE + "&f Temps: &b" + TimeUtil.formatDuration(duration * 1000L),
                            "",
                            "&7" + BAR + "&f Permet de modifier la",
                            "  durée d'un&e cycle complet",
                            "  au cours de la partie.",
                            "")
                    .amount(Math.clamp(duration / 60, 1, 64))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final Menu menu = click.getMenu();
            final var configMenu = new CycleTimeMenu(menu.getPlayer(), this.cycleService);
            configMenu.setPreviousMenu(menu);
            configMenu.open();
        }
    }

    private static final class EpisodeButton extends Button {

        private final EpisodeService episodeService;

        private EpisodeButton(final EpisodeService episodeService) {
            this.episodeService = episodeService;
        }

        @Override
        public ItemStack getIcon() {
            final int duration = this.episodeService.getTimePerEpisode();
            return new ItemBuilder(Material.BOOKSHELF)
                    .name("&b&lÉpisode")
                    .lore(
                            "",
                            "&b " + SQUARE + "&f Temps: &b" + TimeUtil.formatDuration(duration * 1000L),
                            "",
                            "&7" + BAR + "&r Permet de modifier la durée",
                            "  des&b épisodes&r de la partie.",
                            "")
                    .amount(Math.clamp(duration / 60, 1, 64))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final Menu menu = click.getMenu();
            final var configMenu = new EpisodeTimeMenu(menu.getPlayer(), this.episodeService);
            configMenu.setPreviousMenu(menu);
            configMenu.open();
        }
    }

    private static final class InvincibilityTimerButton extends Button {

        private final UltraHardcoreAPI ultraHardcore;

        private InvincibilityTimerButton(final UltraHardcoreAPI ultraHardcore) {
            this.ultraHardcore = ultraHardcore;
        }

        @Override
        public ItemStack getIcon() {
            final var timerService = this.ultraHardcore.gameService().timerService();
            final var invincibilityTimerOpt = timerService.getTimer("invincibility");

            if (invincibilityTimerOpt.isEmpty()) {
                return new ItemBuilder(Material.BARRIER)
                        .name("&cTimer Invincibilité non trouvé")
                        .asItemStack();
            }

            final var timer = invincibilityTimerOpt.get();
            final var timeLeft = timer.getTimeLeft() * 1000L;

            return new ItemBuilder(Material.GOLDEN_APPLE)
                    .name("&a&lInvincibilité")
                    .lore(
                            "",
                            "&a " + SQUARE + "&f Temps: &b" + TimeUtil.formatDuration(timeLeft),
                            "",
                            "&7" + BAR + "&f Permet de modifier le temps",
                            "  d'&ainvincibilité&f au début",
                            "  de la partie.",
                            "")
                    .amount(Math.min(Math.max(1, (int) (timeLeft / 1000)), 64))
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var timerService = this.ultraHardcore.gameService().timerService();
            final var timerOpt = timerService.getTimer("invincibility");

            if (timerOpt.isEmpty()) {
                return;
            }

            final var configMenu = new TimerDurationMenu(menu.getPlayer(), timerOpt.get());
            configMenu.setPreviousMenu(menu);
            configMenu.open();
        }
    }

    private static final class StartInventoryButton extends Button {

        private final UltraHardcoreAPI ultraHardcore;

        private StartInventoryButton(final UltraHardcoreAPI ultraHardcore) {
            this.ultraHardcore = ultraHardcore;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.CHEST)
                    .name("&6&lInventaire de départ")
                    .lore("", "&7" + BAR + "&f Permet de modifier l'&ainventaire", "  de&a départ&f de la partie.", "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var inventoryMenu = new StartInventoryMenu(menu.getPlayer(), this.ultraHardcore);
            inventoryMenu.setPreviousMenu(menu);
            inventoryMenu.open();
        }
    }

    private static final class EnchantmentLimitButton extends Button {

        private final EnchantmentLimitService limitService;

        private EnchantmentLimitButton(final EnchantmentLimitService limitService) {
            this.limitService = limitService;
        }

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.ENCHANTED_BOOK)
                    .name("&6&lLimites des enchantements")
                    .lore(
                            "",
                            "&7" + BAR + "&f Permet de modifier",
                            "  les limites des&d enchantements",
                            "  de la partie.",
                            "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var limitMenu = new EnchantmentLimitMenu(menu.getPlayer(), this.limitService, null, null);
            limitMenu.setPreviousMenu(menu);
            limitMenu.open();
        }
    }

    private static final class OreLimitButton extends Button {

        @Override
        public ItemStack getIcon() {
            final var ironLimit = IRON_LIMIT_OPTION.getValue();
            final var goldLimit = GOLD_LIMIT_OPTION.getValue();
            final var diamondLimit = DIAMOND_LIMIT_OPTION.getValue();

            return new ItemBuilder(Material.DIAMOND_ORE)
                    .name("&6&lLimites des minerais")
                    .lore(
                            "",
                            "&7 " + SQUARE + "&f Fer: " + (ironLimit == 0 ? "&cAucune" : "&7" + ironLimit),
                            "&e " + SQUARE + "&f Or: " + (goldLimit == 0 ? "&cAucune" : "&e" + goldLimit),
                            "&b " + SQUARE + "&f Diamant: " + (diamondLimit == 0 ? "&cAucune" : "&b" + diamondLimit),
                            "",
                            "&7" + BAR + "&f Permet de modifier les",
                            "  limites des&a minerais&f de la partie.",
                            "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = click.getMenu();
            final var oreLimitMenu = new OreLimitMenu(menu.getPlayer());
            oreLimitMenu.setPreviousMenu(menu);
            oreLimitMenu.open();
        }
    }
}
