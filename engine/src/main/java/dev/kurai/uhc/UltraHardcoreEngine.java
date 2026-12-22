package dev.kurai.uhc;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import dev.kurai.actionbar.ActionbarService;
import dev.kurai.actionbar.update.configuration.ActionbarUpdateConfiguration;
import dev.kurai.i18n4j.TranslationStore;
import dev.kurai.i18n4j.adventure.BuiltinMiniMessageTranslator;
import dev.kurai.i18n4j.provider.FileTranslationProviders;
import java.io.File;
import java.util.List;
import java.util.Locale;
import dev.kurai.uhc.command.CommandRegistrar;
import dev.kurai.uhc.command.CommandRegistrarImpl;
import dev.kurai.uhc.command.argument.builtin.uhc.LocaleArgumentResolver;
import dev.kurai.uhc.command.argument.builtin.uhc.TimerArgumentResolver;
import dev.kurai.uhc.command.defaults.*;
import dev.kurai.uhc.effect.*;
import dev.kurai.uhc.event.EventService;
import dev.kurai.uhc.event.EventServiceImpl;
import dev.kurai.uhc.game.GameService;
import dev.kurai.uhc.game.GameServiceImpl;
import dev.kurai.uhc.game.combat.CombatValidatorTask;
import dev.kurai.uhc.game.configuration.inventory.InventoryConfiguration;
import dev.kurai.uhc.game.enchantment.EnchantmentLimitListener;
import dev.kurai.uhc.game.nether.NetherListener;
import dev.kurai.uhc.game.recipe.RecipeListener;
import dev.kurai.uhc.helpop.HelpOpService;
import dev.kurai.uhc.helpop.HelpOpServiceImpl;
import dev.kurai.uhc.i18n.LocaleListener;
import dev.kurai.uhc.i18n.LocaleService;
import dev.kurai.uhc.i18n.LocaleServiceImpl;
import dev.kurai.uhc.item.ItemService;
import dev.kurai.uhc.item.ItemServiceImpl;
import dev.kurai.uhc.listener.AccessListener;
import dev.kurai.uhc.listener.ChatListener;
import dev.kurai.uhc.listener.FixListener;
import dev.kurai.uhc.listener.ItemListener;
import dev.kurai.uhc.listener.game.ResourcePackListener;
import dev.kurai.uhc.listener.game.WaitingListener;
import dev.kurai.uhc.logger.LoggerService;
import dev.kurai.uhc.logger.LoggerServiceImpl;
import dev.kurai.uhc.module.ModuleServiceImpl;
import dev.kurai.uhc.module.command.RoleDataArgumentResolver;
import dev.kurai.uhc.module.role.RoleAttributor;
import dev.kurai.uhc.module.role.RoleAttributorImpl;
import dev.kurai.uhc.module.role.RoleMeta;
import dev.kurai.uhc.module.service.ModuleService;
import dev.kurai.uhc.nickname.NicknameService;
import dev.kurai.uhc.nickname.NicknameServiceImpl;
import dev.kurai.uhc.power.PowerService;
import dev.kurai.uhc.power.PowerServiceImpl;
import dev.kurai.uhc.profile.ProfileService;
import dev.kurai.uhc.profile.ProfileServiceImpl;
import dev.kurai.uhc.scoreboard.sidebar.SidebarService;
import dev.kurai.uhc.scoreboard.sidebar.service.SidebarServiceImpl;
import dev.kurai.uhc.skin.SkinService;
import dev.kurai.uhc.skin.SkinServiceImpl;
import dev.kurai.uhc.tablist.TabListService;
import dev.kurai.uhc.tablist.TabListServiceImpl;
import dev.kurai.uhc.tablist.TabListUpdaterTask;
import dev.kurai.uhc.team.TeamDisplayTask;
import dev.kurai.uhc.team.TeamListener;
import dev.kurai.uhc.team.TeamService;
import dev.kurai.uhc.team.TeamServiceImpl;
import dev.kurai.uhc.timer.AbstractTimer;
import dev.kurai.uhc.timer.TimerService;
import dev.kurai.uhc.timer.builtin.BorderTimer;
import dev.kurai.uhc.timer.builtin.InvincibilityTimer;
import dev.kurai.uhc.timer.builtin.PvPTimer;
import dev.kurai.uhc.whitelist.WhitelistService;
import dev.kurai.uhc.whitelist.WhitelistServiceImpl;
import dev.kurai.uhc.win.WinService;
import dev.kurai.uhc.win.WinServiceImpl;
import dev.kurai.uhc.world.WorldService;
import dev.kurai.uhc.world.WorldServiceImpl;
import lombok.AccessLevel;
import lombok.Getter;
import net.j4c0b3y.api.menu.MenuHandler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.translation.GlobalTranslator;
import net.kyori.adventure.translation.Translator;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;
import static net.kyori.adventure.text.format.NamedTextColor.DARK_GRAY;
import static org.bukkit.Material.*;

@Getter
public final class UltraHardcoreEngine extends UltraHardcoreAPI {

    private static final String TRANSLATIONS_DIRECTORY = "i18n";
    private static final List<String> BUNDLED_TRANSLATIONS = List.of("en_US.json", "fr_FR.json");

    private ActionbarService actionbarService;
    private CommandRegistrar commandRegistrar;
    private EffectService effectService;
    private EventService eventService;
    private GameService gameService;
    private HelpOpService helpOpService;
    private ItemService itemService;
    private LocaleService localeService;
    private LoggerService loggerService;
    private ModuleService moduleService;
    private NicknameService nicknameService;
    private PowerService powerService;
    private ProfileService profileService;
    private RoleAttributor roleAttributor;
    private SidebarService sidebarService;
    private SkinService skinService;
    private TabListService tabListService;
    private TeamService teamService;
    private TranslationStore translationStore;
    private WhitelistService whitelistService;
    private WinService winService;
    private WorldService worldService;

    private Location spawnLocation;

    @Getter(AccessLevel.NONE)
    private Translator translator;

    public UltraHardcoreEngine(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public void onLoad() {
        this.plugin.saveDefaultConfig();
    }

    @Override
    public void onDisable() {
        if (this.translator != null) {
            GlobalTranslator.translator().removeSource(this.translator);
        }
        destroy(this);
    }

    @Override
    public void onEnable() {
        this.spawnLocation = Location.deserialize(
                this.plugin.getConfig().getConfigurationSection("spawn").getValues(false));

        new MenuHandler((JavaPlugin) this.plugin)
                .setInventoryCreator((player, size, title) -> Bukkit.createInventory(
                        player, size, this.localeService.render(player, translatable(title).fallback(title))));
        this.commandRegistrar = new CommandRegistrarImpl(this);
        this.eventService = new EventServiceImpl(this.plugin);

        this.effectService = new EffectServiceImpl();

        this.sidebarService = new SidebarServiceImpl(this);

        this.actionbarService = ActionbarService.actionbarService(
                this.plugin,
                player -> player,
                JoinConfiguration.builder()
                        .prefix(text("»", DARK_GRAY).appendSpace())
                        .separator(
                                Component.space().append(text("❘", DARK_GRAY)).appendSpace())
                        .suffix(Component.space().append(text("«", DARK_GRAY)))
                        .build(),
                ActionbarUpdateConfiguration.EVERY_TICK);
        this.teamService = new TeamServiceImpl(this);
        this.gameService = new GameServiceImpl(this);
        this.helpOpService = new HelpOpServiceImpl();
        this.itemService = new ItemServiceImpl(this);
        this.moduleService = new ModuleServiceImpl(this);
        this.nicknameService = new NicknameServiceImpl(this.plugin);
        this.powerService = new PowerServiceImpl();
        this.profileService = new ProfileServiceImpl(this);
        this.roleAttributor = new RoleAttributorImpl(this);
        this.loggerService = new LoggerServiceImpl(this.profileService);
        this.skinService = new SkinServiceImpl(this.plugin, this.profileService);
        this.tabListService = new TabListServiceImpl(this);
        this.translationStore = TranslationStore.translationStore();
        this.loadTranslations();
        this.localeService = new LocaleServiceImpl(this.profileService, this.itemService, this.translationStore);
        this.whitelistService = new WhitelistServiceImpl();
        this.winService = new WinServiceImpl(this.profileService, this.teamService);
        this.worldService = new WorldServiceImpl();

        this.commandRegistrar.registerCommands(
                new AnswerCommand(this),
                new DevelopmentCommands(this),
                new GroupCommand(
                        this.gameService().groupService(),
                        this.profileService,
                        this.gameService().hostService()),
                new HelpOpCommand(this),
                new HostCommand(this),
                new LocaleCommand(this.localeService, this.profileService),
                new ModerationCommands(this),
                new ModuleCommands(this),
                new PlayerCommands(this),
                new PlayersCommand(this),
                new SpectatorCommand(this),
                new TeamCommand(this),
                new TeamInventoryCommand(this),
                new UltraHardcoreCommand(this),
                new WhitelistCommand(this));

        final TimerService timerService = this.gameService.timerService();
        this.commandRegistrar
                .getArgumentResolverRegistrar()
                .registerArgumentResolver(AbstractTimer.class, new TimerArgumentResolver(timerService));
        this.commandRegistrar
                .getArgumentResolverRegistrar()
                .registerArgumentResolver(RoleMeta.class, new RoleDataArgumentResolver(this.moduleService));
        this.commandRegistrar
                .getArgumentResolverRegistrar()
                .registerArgumentResolver(Locale.class, new LocaleArgumentResolver(this.localeService, this.profileService));

        final EventManager eventManager = PacketEvents.getAPI().getEventManager();

        final var fixListener = new FixListener();
        final var resourcePackListener = new ResourcePackListener(this.plugin, this.moduleService);
        eventManager.registerListeners(fixListener, resourcePackListener);

        final var effectPacketSender = new EffectPacketSender(this.effectService, this.profileService);
        this.eventService.registerListeners(
                fixListener,
                resourcePackListener,
                new AccessListener(this.gameService.hostService(), this.whitelistService),
                new ChatListener(),
                new ItemListener(this.itemService),
                new LocaleListener(this.plugin, this.localeService),
                new WaitingListener(this),
                new EffectListener(effectPacketSender, this.profileService),
                new RecipeListener(this.gameService.recipeService()),
                new EnchantmentLimitListener(this.gameService.enchantmentLimitService()),
                new NetherListener(this.worldService),
                new TeamListener(this.teamService, this.moduleService));

        InventoryConfiguration.INVENTORY_CONTENT_OPTION.setValue(new ItemStack[] {
            new ItemStack(BOOK, 7),
            new ItemStack(WATER_BUCKET),
            new ItemStack(ARROW, 16),
            new ItemStack(GOLDEN_CARROT, 64)
        });

        timerService.registerTimers(
                new InvincibilityTimer(this), new PvPTimer(this), new BorderTimer(this.worldService));

        final BukkitScheduler scheduler = Bukkit.getScheduler();
        scheduler.runTaskTimer(this.plugin, new TabListUpdaterTask(this.tabListService), 0, 10L);
        scheduler.runTaskTimer(
                this.plugin, new TeamDisplayTask(this.profileService, this.teamService, this.moduleService), 0, 1L);
        scheduler.runTaskTimer(this.plugin, new EffectValidatorTask(this.profileService), 0, 5);
        scheduler.runTaskTimer(
                this.plugin, new CombatValidatorTask(this.profileService, this.gameService.combatService()), 0, 1L);
        scheduler.runTaskTimer(
                this.plugin, new EffectRefreshTask(effectPacketSender), 0, EffectRefreshTask.INTERVAL_TICKS);

        this.translator = new BuiltinMiniMessageTranslator(this.translationStore);
        GlobalTranslator.translator().addSource(this.translator);
    }

    private void loadTranslations() {
        final File directory = new File(this.plugin.getDataFolder(), TRANSLATIONS_DIRECTORY);
        for (final String fileName : BUNDLED_TRANSLATIONS) {
            if (!new File(directory, fileName).exists()) {
                this.plugin.saveResource(TRANSLATIONS_DIRECTORY + '/' + fileName, false);
            }
        }

        final File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (final File file : files) {
            this.translationStore.insertMany(FileTranslationProviders.JSON.provideTranslations(file));
        }
    }
}
