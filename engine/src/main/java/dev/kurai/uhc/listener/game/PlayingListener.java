package dev.kurai.uhc.listener.game;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.adventure.UltraHardcoreKey;
import dev.kurai.uhc.ecs.component.defaults.NameComponent;
import dev.kurai.uhc.event.defaults.game.GameTickEvent;
import dev.kurai.uhc.event.defaults.player.PlayerDamageByPlayerEvent;
import dev.kurai.uhc.game.configuration.ore.OreConfiguration;
import dev.kurai.uhc.game.death.DeathContext;
import dev.kurai.uhc.game.disconnect.DisconnectService;
import dev.kurai.uhc.game.rule.GameRuleService;
import dev.kurai.uhc.logger.LogCategories;
import dev.kurai.uhc.menu.rules.ore.OreType;
import dev.kurai.uhc.menu.spectator.InventoryViewMenu;
import dev.kurai.uhc.profile.Profile;
import dev.kurai.uhc.profile.ProfileService;
import dev.kurai.uhc.profile.component.*;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.SitUtil;
import dev.kurai.uhc.util.SpectatorVisibility;
import dev.kurai.uhc.util.TimeUtil;
import io.papermc.paper.event.entity.EntityLungeEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

import static dev.kurai.uhc.util.CC.prefix;
import static net.kyori.adventure.text.Component.text;
import static org.bukkit.Material.*;
import static org.bukkit.event.entity.EntityDamageEvent.DamageCause.SUFFOCATION;

public final class PlayingListener implements Listener {

    private static final Map<Material, Consumer<ProfileMiningComponent>> MINING_STATISTICS = Maps.newHashMap();
    private static final Map<Material, OreType> ORE_TYPES = Map.of(
            IRON_ORE, OreType.IRON,
            GOLD_ORE, OreType.GOLD,
            DIAMOND_ORE, OreType.DIAMOND);
    private static final Map<Material, Component> ORE_NAMES = Map.of(
            IRON_ORE, text("fer", NamedTextColor.GRAY),
            GOLD_ORE, text("or", NamedTextColor.YELLOW),
            DIAMOND_ORE, text("diamant", NamedTextColor.AQUA));
    private static final Map<Material, String> ARTICLES = Map.of(
            IRON_ORE, "du ",
            GOLD_ORE, "de l'",
            DIAMOND_ORE, "du ");

    static {
        MINING_STATISTICS.put(STONE, component -> component.setStoneMined(component.getStoneMined() + 1));
        MINING_STATISTICS.put(IRON_ORE, component -> component.setIronMined(component.getIronMined() + 1));
        MINING_STATISTICS.put(GOLD_ORE, component -> component.setGoldMined(component.getGoldMined() + 1));
        MINING_STATISTICS.put(DIAMOND_ORE, component -> component.setDiamondMined(component.getDiamondMined() + 1));
    }

    private final UltraHardcoreAPI ultraHardcore;

    public PlayingListener(final UltraHardcoreAPI ultraHardcore) {
        this.ultraHardcore = ultraHardcore;
    }

    @EventHandler
    public void onPreLogin(final AsyncPlayerPreLoginEvent event) {
        final Profile profile = this.ultraHardcore.profileService().getOrCreateProfile(event.getUniqueId());
        final OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(event.getUniqueId());
        if (!profile.alive()
                && !offlinePlayer.isOp()
                && !offlinePlayer.isWhitelisted()
                && !this.ultraHardcore.gameService().ruleService().isRuleEnabled("spectator")) {
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER, "Les spectateurs sont interdits dans la partie.");
        }
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        event.setJoinMessage(null);

        final Player player = event.getPlayer();

        final Profile profile = this.ultraHardcore.profileService().getOrCreateProfile(player);
        profile.addComponent(new NameComponent(player.getName()));

        if (!profile.alive()) {
            player.teleport(this.ultraHardcore.worldService().getWorld().getSpawnLocation());
            player.setGameMode(GameMode.SPECTATOR);
            SpectatorVisibility.refresh(this.ultraHardcore);
            return;
        }

        SpectatorVisibility.refresh(this.ultraHardcore);

        this.ultraHardcore
                .gameService()
                .sendMessage(prefix().append(text("Le joueur "))
                        .append(text(player.getName(), NamedTextColor.AQUA))
                        .append(text(" s'est "))
                        .append(text("reconnecté", NamedTextColor.GREEN))
                        .append(text('.'))
                        .build());

        final PlayerInformationComponent informationComponent = profile.getComponent(PlayerInformationComponent.class);
        if (informationComponent != null) {
            player.teleport(informationComponent.lastLocation());

            final PlayerInventory inventory = player.getInventory();
            inventory.setContents(informationComponent.inventory());
            inventory.setArmorContents(informationComponent.armor());

            player.setFireTicks(informationComponent.fireTicks());
            player.setFallDistance(informationComponent.fallDistance());

            profile.removeComponent(PlayerInformationComponent.class);
        }

        final DisconnectComponent component = profile.getComponent(DisconnectComponent.class);
        if (component == null) {
            return;
        }

        final DisconnectService disconnectService =
                this.ultraHardcore.gameService().disconnectService();
        if (disconnectService.strategy() == DisconnectService.Strategy.ONCE) {
            component.timeLeft(disconnectService.disconnectTime());
        }

        component.lastLogin(Instant.now());
    }

    @EventHandler
    public void onPlayerQuit(final PlayerQuitEvent event) {
        event.setQuitMessage(null);

        final Player player = event.getPlayer();
        final Profile profile = this.ultraHardcore.profileService().getOrCreateProfile(player);
        if (!profile.alive()) {
            return;
        }

        final DisconnectComponent disconnectComponent = profile.getComponent(DisconnectComponent.class);
        if (disconnectComponent == null) {
            return;
        }

        Bukkit.broadcastMessage(
                CC.prefix("Le joueur&6 %s&r vient de se&c déconnecter&r. Il dispose de&6 &l%s&r pour se reconnecter"
                                + " avant d'être&c éliminé&r.")
                        .formatted(player.getName(), TimeUtil.formatDuration(disconnectComponent.timeLeft() * 1000L)));

        final PlayerInventory inventory = player.getInventory();
        profile.addComponent(new PlayerInformationComponent(
                player.getLocation(),
                inventory.getContents(),
                inventory.getArmorContents(),
                Lists.newArrayList(player.getActivePotionEffects()),
                player.getFireTicks(),
                player.getFallDistance()));
    }

    @EventHandler
    public void onSitKick(final PlayerKickEvent event) {
        if (event.getReason().equals("Flying is not enabled on this server") && SitUtil.isSit(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onSuffocationDamage(final EntityDamageEvent event) {
        if (event.getCause() != SUFFOCATION || !(event.getEntity() instanceof Player)) {
            return;
        }

        final GameRuleService ruleService = this.ultraHardcore.gameService().ruleService();
        final Block block = event.getEntity().getLocation().clone().add(0, 1, 0).getBlock();
        if (event.getCause() == SUFFOCATION
                && block.getType() != AIR
                && block.getType() != BEDROCK
                && !ruleService.isRuleEnabled("obsidian_trap")) {
            block.setType(AIR);
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onLavaPickup(final PlayerBucketFillEvent event) {
        final GameRuleService ruleService = this.ultraHardcore.gameService().ruleService();
        final Material bucket = event.getItemStack().getType();
        if (bucket == LAVA_BUCKET && !ruleService.isRuleEnabled("lava")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onLavaPlace(final PlayerBucketEmptyEvent event) {
        final GameRuleService ruleService = this.ultraHardcore.gameService().ruleService();
        final Material bucket = event.getBucket();
        if (bucket == LAVA_BUCKET && !ruleService.isRuleEnabled("lava")) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDisabledItemCraft(final PrepareItemCraftEvent event) {
        if (this.isDisabledItem(event.getInventory().getResult())) {
            event.getInventory().setResult(null);
        }
    }

    @EventHandler
    public void onDisabledItemSmith(final PrepareSmithingEvent event) {
        if (this.isDisabledItem(event.getResult())) {
            event.setResult(null);
        }
    }

    @EventHandler
    public void onDisabledItemInteract(final PlayerInteractEvent event) {
        if (this.isDisabledItem(event.getItem())) {
            event.setUseItemInHand(Event.Result.DENY);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDisabledItemShoot(final EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player && this.isDisabledItem(event.getBow())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDisabledItemAttack(final EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof final Player player
                && this.isDisabledItem(player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDisabledItemLunge(final EntityLungeEvent event) {
        if (event.getEntity() instanceof final Player player
                && this.isDisabledItem(player.getInventory().getItemInMainHand())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onLeavesPlace(final BlockPlaceEvent event) {
        final var block = event.getBlockPlaced();
        if (this.preventsLeavesWaterlog(block)
                && block.getBlockData() instanceof final Waterlogged data
                && data.isWaterlogged()) {
            data.setWaterlogged(false);
            block.setBlockData(data);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onLeavesBucketEmpty(final PlayerBucketEmptyEvent event) {
        if (!this.preventsLeavesWaterlog(event.getBlock())) {
            return;
        }

        event.setCancelled(true);

        final var clicked = event.getBlockClicked();
        if (!clicked.equals(event.getBlock()) || clicked.getWorld().getEnvironment() == World.Environment.NETHER) {
            return;
        }

        final var target = clicked.getRelative(event.getBlockFace());
        if (!target.isEmpty() && target.getType() != Material.WATER && !target.isReplaceable()) {
            return;
        }

        if (!target.isEmpty() && target.getType() != Material.WATER) {
            target.breakNaturally();
        }

        target.setType(Material.WATER);
        target.getWorld().playSound(target.getLocation(), Sound.ITEM_BUCKET_EMPTY, 1f, 1f);

        final var player = event.getPlayer();
        if (player.getGameMode() != GameMode.CREATIVE) {
            player.getInventory().setItem(event.getHand(), event.getItemStack());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onLeavesDispense(final BlockDispenseEvent event) {
        if (event.getItem().getType() != Material.WATER_BUCKET
                || !(event.getBlock().getBlockData() instanceof final Directional directional)) {
            return;
        }

        if (this.preventsLeavesWaterlog(event.getBlock().getRelative(directional.getFacing()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void trackCombat(final EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof final Player victim)) {
            return;
        }

        final Player attacker = event.getDamager() instanceof final Player player
                ? player
                : event.getDamager() instanceof final Projectile projectile
                                && projectile.getShooter() instanceof final Player shooter
                        ? shooter
                        : null;
        if (attacker == null || attacker.equals(victim)) {
            return;
        }

        final var profileService = this.ultraHardcore.profileService();
        final var combatService = this.ultraHardcore.gameService().combatService();
        combatService.enterCombat(profileService.getOrCreateProfile(attacker));
        combatService.enterCombat(profileService.getOrCreateProfile(victim));
    }

    @EventHandler
    public void onDamage(final EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof final Player player)
                || !(event.getEntity() instanceof final Player victim)
                || event.isCancelled()
                || victim.getNoDamageTicks() > 10) {
            return;
        }

        final var profileService = this.ultraHardcore.profileService();
        final var attackerProfile = profileService.getOrCreateProfile(player);
        final var victimProfile = profileService.getOrCreateProfile(victim);

        this.ultraHardcore
                .eventService()
                .dispatchEvent(new PlayerDamageByPlayerEvent(attackerProfile, victimProfile, event));
    }

    @EventHandler
    public void processOfflineActions(final GameTickEvent event) {
        for (final var profile : this.ultraHardcore
                .profileService()
                .getProfiles(profile -> profile.findPlayer().isPresent())) {
            final var component = profile.getComponent(OfflineActionComponent.class);
            if (component == null) {
                continue;
            }

            final var poll = component.actions().poll();
            if (poll == null) {
                continue;
            }

            final var player = profile.getPlayer();
            poll.onJoin(player);
        }
    }

    @EventHandler
    public void processDamageImmunities(final GameTickEvent event) {
        for (final var profile : this.ultraHardcore
                .profileService()
                .getProfiles(profile -> profile.findPlayer().isPresent())) {
            final var component = profile.getComponent(DamageImmunityComponent.class);
            if (component == null) {
                continue;
            }

            final var iterator = component.immunities().iterator();
            while (iterator.hasNext()) {
                final var next = iterator.next();
                if (next.timeLeft() < 0) {
                    continue;
                }

                next.timeLeft(next.timeLeft() - 1);

                if (next.timeLeft() > 0) {
                    continue;
                }

                iterator.remove();
            }
        }
    }

    @EventHandler
    public void processDamageImmunity(final EntityDamageEvent event) {
        if (!(event.getEntity() instanceof final Player player)) {
            return;
        }

        final var profile = this.ultraHardcore.profileService().getOrCreateProfile(player);
        if (!profile.hasDamageImmunity(event.getCause())) {
            return;
        }

        event.setCancelled(true);
    }

    @EventHandler
    public void processImmunityUntilNextDamage(final EntityDamageEvent event) {
        if (!(event.getEntity() instanceof final Player player)) {
            return;
        }

        final var profile = this.ultraHardcore.profileService().getOrCreateProfile(player);
        final var cause = event.getCause();
        if (profile.getDamageImmunityTicks(cause) != Profile.IMMUNITY_UNTIL_NEXT_DAMAGE_TICKS) {
            return;
        }

        profile.removeDamageImmunity(cause);
        event.setCancelled(true);
    }

    @EventHandler
    public void onSpectatorPlayerInteraction(final PlayerInteractAtEntityEvent event) {
        final Player player = event.getPlayer();
        final ProfileService profileService = this.ultraHardcore.profileService();
        final Profile profile = profileService.getOrCreateProfile(player.getUniqueId());

        if (!profile.spectating()
                || !(event.getRightClicked() instanceof final Player target)) {
            return;
        }

        new InventoryViewMenu(player, target, profileService.getOrCreateProfile(target)).open();
    }

    @EventHandler
    public void onPlayerDeath(final PlayerDeathEvent event) {
        event.setDeathMessage(null);
        event.setKeepInventory(true);
        event.setKeepLevel(true);

        final Player player = event.getEntity();

        final ProfileService profileService = this.ultraHardcore.profileService();
        final Profile profile = profileService.getOrCreateProfile(player.getUniqueId());
        if (!profile.alive()) {
            player.spigot().respawn();
            player.teleport(this.ultraHardcore.worldService().getWorld().getSpawnLocation());
            return;
        }

        final PlayerInventory inventory = player.getInventory();
        final Location deathLocation = player.getLocation().clone();
        profile.addComponent(new PlayerInformationComponent(
                deathLocation,
                inventory.getContents(),
                inventory.getArmorContents(),
                Lists.newArrayList(player.getActivePotionEffects()),
                player.getFireTicks(),
                player.getFallDistance()));

        final Player killer = player.getKiller();
        profile.addComponent(new ProcessingDeathComponent());
        this.ultraHardcore
                .gameService()
                .deathService()
                .processDeath(new DeathContext(
                        profile,
                        (killer == null ? null : profileService.getOrCreateProfile(killer)),
                        event,
                        deathLocation,
                        false));
    }

    @EventHandler
    public void onDeadDamage(final EntityDamageEvent event) {
        if (event.getEntity() instanceof final Player player) {
            final Profile profile = this.ultraHardcore.profileService().getOrCreateProfile(player);
            if (profile.hasComponent(ProcessingDeathComponent.class)) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(final BlockBreakEvent event) {
        final var block = event.getBlock();
        if (!MINING_STATISTICS.containsKey(block.getType())) {
            return;
        }

        final Player player = event.getPlayer();
        final var profile = this.ultraHardcore.profileService().getOrCreateProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        final var miningComponent = profile.getComponent(ProfileMiningComponent.class);
        final var blockType = block.getType();

        boolean limitReached = false;
        if (blockType == IRON_ORE) {
            final var ironLimit = OreConfiguration.IRON_LIMIT_OPTION.getValue();
            if (ironLimit > 0 && miningComponent.getIronMined() >= ironLimit) {
                limitReached = true;
            }
        } else if (blockType == GOLD_ORE) {
            final var goldLimit = OreConfiguration.GOLD_LIMIT_OPTION.getValue();
            if (goldLimit > 0 && miningComponent.getGoldMined() >= goldLimit) {
                limitReached = true;
            }
        } else if (blockType == DIAMOND_ORE) {
            final var diamondLimit = OreConfiguration.DIAMOND_LIMIT_OPTION.getValue();
            if (diamondLimit > 0 && miningComponent.getDiamondMined() >= diamondLimit) {
                limitReached = true;
            }
        }

        if (limitReached) {
            if (blockType == DIAMOND_ORE) {
                player.getInventory().addItem(new ItemStack(Material.GOLD_INGOT, 2));
                event.setExpToDrop(0);
                player.giveExp(ThreadLocalRandom.current().nextInt(2, 6));
            }

            event.getBlock().setType(AIR);
            return;
        }

        MINING_STATISTICS.get(blockType).accept(miningComponent);

        if (blockType == GOLD_ORE || blockType == DIAMOND_ORE) {
            this.ultraHardcore
                    .loggerService()
                    .broadcastSpectator(
                            LogCategories.ORE_MINING,
                            "§6"
                                    + player.getName()
                                    + "§f vient de miner §6"
                                    + (blockType == GOLD_ORE ? "de l'or" : "du diamant")
                                    + "§f (§6"
                                    + this.getMinedAmount(miningComponent, blockType)
                                    + "§f au total).",
                            block.getLocation());
        }

        final var oreName = ORE_NAMES.get(blockType);
        if (oreName != null) {
            final var limit = ORE_TYPES.get(blockType).getOption().getValue();
            if (limit > 0) {
                final var oreColor = oreName.color();
                profile.getActionbar()
                        .registerActionbarEntry(
                                UltraHardcoreKey.key("ore_mined"),
                                text("Vous venez de miner ")
                                        .append(text(ARTICLES.get(blockType)))
                                        .append(oreName)
                                        .append(text("."))
                                        .appendSpace()
                                        .append(text('(', NamedTextColor.GRAY))
                                        .append(text(this.getMinedAmount(miningComponent, blockType), oreColor))
                                        .append(text('/', NamedTextColor.GRAY))
                                        .append(text(limit, oreColor))
                                        .append(text(')', NamedTextColor.GRAY)),
                                Duration.ofSeconds(3L));
            }
        }
    }

    private boolean preventsLeavesWaterlog(final Block block) {
        return Tag.LEAVES.isTagged(block.getType())
                && !this.ultraHardcore.gameService().ruleService().isRuleEnabled("leaves_waterlog");
    }

    private boolean isDisabledItem(final ItemStack item) {
        if (item == null) {
            return false;
        }

        final GameRuleService ruleService = this.ultraHardcore.gameService().ruleService();
        final Material type = item.getType();
        return (type == CROSSBOW && !ruleService.isRuleEnabled("cross_bow"))
                || (type == MACE && !ruleService.isRuleEnabled("mace"))
                || (Tag.ITEMS_SPEARS.isTagged(type) && !ruleService.isRuleEnabled("spear"));
    }

    private int getMinedAmount(final ProfileMiningComponent component, final Material blockType) {
        if (blockType == IRON_ORE) {
            return component.getIronMined();
        } else if (blockType == GOLD_ORE) {
            return component.getGoldMined();
        } else {
            return component.getDiamondMined();
        }
    }
}
