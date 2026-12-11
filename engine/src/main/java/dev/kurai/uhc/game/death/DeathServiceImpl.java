package dev.kurai.uhc.game.death;

import com.google.common.collect.Lists;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.event.defaults.game.death.GameDeathDropEvent;
import dev.kurai.uhc.event.defaults.game.death.GameDeathEvent;
import dev.kurai.uhc.event.defaults.game.death.GamePreDeathEvent;
import dev.kurai.uhc.game.GameService;
import dev.kurai.uhc.item.CustomItem;
import dev.kurai.uhc.logger.LogCategories;
import dev.kurai.uhc.module.power.defaults.item.AbstractItemPower;
import dev.kurai.uhc.profile.Profile;
import dev.kurai.uhc.profile.component.DeathRecordComponent;
import dev.kurai.uhc.profile.component.DisconnectComponent;
import dev.kurai.uhc.profile.component.PlayerInformationComponent;
import dev.kurai.uhc.profile.component.ProcessingDeathComponent;
import dev.kurai.uhc.profile.state.ProfileState;
import dev.kurai.uhc.win.BuiltinWinInformation;
import dev.kurai.uhc.win.WinCelebration;
import dev.kurai.uhc.win.WinService;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.sound.Sound;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static dev.kurai.uhc.util.CC.center;
import static dev.kurai.uhc.util.CC.emptyLine;
import static net.kyori.adventure.key.Key.key;
import static org.bukkit.ChatColor.DARK_PURPLE;
import static org.bukkit.ChatColor.LIGHT_PURPLE;

@Getter
@Setter
public final class DeathServiceImpl implements DeathService {

    private final UltraHardcoreAPI ultraHardcore;

    private DeathAnnounce deathAnnounce;
    private DeathProcessor deathProcessor;

    public DeathServiceImpl(final UltraHardcoreAPI ultraHardcore) {
        this.ultraHardcore = ultraHardcore;

        this.deathAnnounce = new BuiltinDeathAnnounce(ultraHardcore.teamService());
        this.deathProcessor = new BuiltinDeathProcessor(ultraHardcore, this);
    }

    @Override
    public void processDeath(final DeathContext context) {
        final GamePreDeathEvent event = new GamePreDeathEvent(context.profile(), context.killer(), context);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            this.revive(context.profile(), event.getRespawnLocation());
            return;
        }

        this.deathProcessor.processDeath(context);
    }

    @Override
    public void revive(final Profile profile, final @Nullable Location location) {
        final DeathRecordComponent component = profile.getComponent(DeathRecordComponent.class);
        profile.executeAction(online -> this.respawn(online, player -> {
            player.teleport(location != null ? location : this.randomLocation());

            player.setGameMode(GameMode.SURVIVAL);
            player.setHealth(player.getMaxHealth());

            player.setFoodLevel(20);
            player.setSaturation(20.0f);
            player.setExhaustion(0.0f);

            player.setFireTicks(0);

            if (component != null) {
                final var droppedItems = component.droppedItems();
                for (final var entity : component.location().getWorld().getEntities()) {
                    if (droppedItems.contains(entity.getUniqueId())) {
                        entity.remove();
                    }
                }

                player.getInventory().setContents(component.inventory());
                player.getInventory().setArmorContents(component.armor());
            }
        }));

        profile.state(ProfileState.ALIVE);
        profile.removeComponent(DeathRecordComponent.class);

        profile.removeComponent(ProcessingDeathComponent.class);
        profile.removeComponent(PlayerInformationComponent.class);
    }

    private void respawn(final Player player, final Consumer<Player> action) {
        Bukkit.getScheduler().runTask(this.ultraHardcore.plugin(), () -> {
            if (!player.isOnline()) {
                return;
            }

            if (player.isDead()) {
                player.spigot().respawn();
            }

            action.accept(player);
        });
    }

    private Location randomLocation() {
        final World world = this.ultraHardcore.worldService().getWorld();
        final int radius = (int) (world.getWorldBorder().getSize() / 2);
        return this.ultraHardcore
                .gameService()
                .scatterService()
                .getPositionProvider()
                .provideLocations(radius, 1)
                .iterator()
                .next();
    }

    @Override
    public void eliminate(final Profile profile, final @Nullable Profile killer, final boolean offline) {
        final PlayerInformationComponent component = profile.getComponent(PlayerInformationComponent.class);
        if (component == null) {
            return;
        }

        profile.executeAction(online -> this.respawn(online, player -> {
            final PlayerInventory inventory = player.getInventory();
            inventory.setContents(new ItemStack[36]);
            inventory.setArmorContents(new ItemStack[4]);

            for (final CustomItem item : this.ultraHardcore.itemService().findAllBySpectatorOnly()) {
                inventory.setItem(item.slot(), this.ultraHardcore.itemService().createIcon(item, player));
            }

            player.setGameMode(GameMode.SPECTATOR);
            player.teleport(component.lastLocation());
        }));

        Bukkit.getPluginManager().callEvent(new GameDeathEvent(killer, profile));

        final Location location = component.lastLocation();
        final List<ItemStack> drops = Lists.newArrayList();
        this.collectDrops(component.inventory(), drops);
        this.collectDrops(component.armor(), drops);

        final GameDeathDropEvent dropEvent = new GameDeathDropEvent(profile, killer, location.clone(), drops);
        Bukkit.getPluginManager().callEvent(dropEvent);

        final Location dropLocation = dropEvent.getLocation();
        final List<UUID> droppedItems = Lists.newArrayList();
        for (final ItemStack stack : dropEvent.getDrops()) {
            if (stack != null && !stack.isEmpty()) {
                droppedItems.add(dropLocation.getWorld().dropItem(dropLocation, stack).getUniqueId());
            }
        }

        if (killer != null) {
            killer.kills(killer.kills() + 1);
            this.ultraHardcore
                    .loggerService()
                    .broadcastSpectator(
                            LogCategories.KILL, "§c" + killer.getName() + " §8» §c" + profile.getName(), location);
        } else {
            this.ultraHardcore
                    .loggerService()
                    .broadcastSpectator(LogCategories.KILL, "§c? §8» §c" + profile.getName(), location);
        }

        final GameService gameService = this.ultraHardcore.gameService();
        gameService.playSound(Sound.sound()
                .source(Sound.Source.HOSTILE)
                .type(key("mob.wither.death"))
                .volume(1f)
                .pitch(1f)
                .build());

        gameService.sendMessage(this.deathAnnounce.provideDeathMessage(profile, killer, offline));

        this.processVictimDeath(profile, killer, component, droppedItems);
        this.processWin(location.clone());
    }

    private void processVictimDeath(
            final Profile profile,
            final @Nullable Profile killer,
            final PlayerInformationComponent informationComponent,
            final List<UUID> droppedItems) {
        profile.removeComponent(DisconnectComponent.class);
        profile.removeComponent(PlayerInformationComponent.class);
        profile.removeComponent(ProcessingDeathComponent.class);

        profile.addComponent(new DeathRecordComponent(
                killer == null ? null : killer.getId(),
                System.currentTimeMillis() - this.ultraHardcore.gameService().startTime(),
                informationComponent.lastLocation().clone(),
                informationComponent.inventory().clone(),
                informationComponent.armor().clone(),
                droppedItems));
        profile.state(ProfileState.DEAD);

        profile.sendMessage(emptyLine(DARK_PURPLE, LIGHT_PURPLE));
        profile.sendMessage("");
        profile.sendMessage(center("&d&l»&r &lSPECTATEUR&d &l«"));
        profile.sendMessage(center("Suite à votre&c mort&r, vous êtes devenu"));
        profile.sendMessage(center("un&d spectateur&r de la&d partie&r."));
        profile.sendMessage("");
        profile.sendMessage(center("Utilisez la&c boussole&r dans votre&a inventaire"));
        profile.sendMessage(center("pour accéder à l'interface&d spectateur&r."));
        profile.sendMessage("");
        profile.sendMessage(emptyLine(DARK_PURPLE, LIGHT_PURPLE));
    }

    private void processWin(final Location location) {
        final WinService winService = this.ultraHardcore.winService();
        final Collection<Profile> profiles = winService.winCondition().validateWin();
        if (profiles != null && !profiles.isEmpty()) {
            final WinCelebration celebration = winService.winCelebration();
            celebration.celebrate(location, new BuiltinWinInformation(profiles));

            this.ultraHardcore.gameService().playing(false);
            this.ultraHardcore.gameService().startService().stopGameTasks();
        }
    }

    private void collectDrops(final @Nullable ItemStack[] stacks, final List<ItemStack> drops) {
        for (final ItemStack stack : stacks) {
            if (stack != null
                    && !stack.isEmpty()
                    && !stack.getPersistentDataContainer().has(AbstractItemPower.POWER_KEY)) {
                drops.add(stack.clone());
            }
        }
    }
}
