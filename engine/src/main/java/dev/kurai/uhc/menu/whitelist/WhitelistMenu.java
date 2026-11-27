package dev.kurai.uhc.menu.whitelist;

import com.google.common.base.Joiner;
import dev.kurai.uhc.menu.button.GlassButton;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.menu.template.PaginationTemplate;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.ItemBuilder;
import dev.kurai.uhc.whitelist.WhitelistMeta;
import dev.kurai.uhc.whitelist.WhitelistService;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.pagination.PaginatedMenu;
import net.j4c0b3y.api.menu.pagination.PaginationSlot;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.Comparator;
import java.util.List;

import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class WhitelistMenu extends PaginatedMenu {

    private static final Button GLASS = new GlassButton(new ItemStack(Material.GRAY_STAINED_GLASS_PANE));

    private final WhitelistService whitelistService;
    private final boolean filterOfflineOnly;

    public WhitelistMenu(final Player player, final WhitelistService whitelistService) {
        this(player, whitelistService, false);
    }

    public WhitelistMenu(
            final Player player, final WhitelistService whitelistService, final boolean filterOfflineOnly) {
        super("Liste blanche", MenuSize.FIVE, player);
        this.whitelistService = whitelistService;
        this.filterOfflineOnly = filterOfflineOnly;
    }

    @Override
    public List<Button> getEntries() {
        return this.whitelistService.getWhitelistedPlayers().stream()
                .filter(meta ->
                        !this.filterOfflineOnly || !meta.asOfflinePlayer().isOnline())
                .sorted(Comparator.comparing(meta -> {
                    final var name = meta.asOfflinePlayer().getName();
                    return name != null ? name.toLowerCase() : "";
                }))
                .map(meta -> new WhitelistedPlayerButton(this.whitelistService, meta))
                .map(Button.class::cast)
                .toList();
    }

    @Override
    public void setup(final BackgroundLayer background, final ForegroundLayer foreground) {
        this.apply(new BorderTemplate(new ItemStack(Material.CYAN_STAINED_GLASS_PANE)));
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new PaginationTemplate());

        for (final int slot : new int[] {2, 3, 5, 6, 18, 26, 38, 42}) {
            background.set(slot, GLASS);
        }

        foreground.center(new PaginationSlot(this));
        foreground.set(4, new FilterButton());

        if (this.filterOfflineOnly) {
            background.remove(18);
            foreground.set(18, new CopyOfflineNamesButton());
        }
    }

    private static final class WhitelistedPlayerButton extends Button {

        private final WhitelistService whitelistService;
        private final WhitelistMeta meta;

        private WhitelistedPlayerButton(final WhitelistService whitelistService, final WhitelistMeta meta) {
            this.whitelistService = whitelistService;
            this.meta = meta;
        }

        @Override
        public ItemStack getIcon() {
            final var offlinePlayer = this.meta.asOfflinePlayer();
            final var name = offlinePlayer.getName() != null ? offlinePlayer.getName() : "Inconnu";
            final var online = offlinePlayer.isOnline();
            final var executorOffline = Bukkit.getOfflinePlayer(this.meta.executor());
            final var executorName = executorOffline.getName() != null ? executorOffline.getName() : "Inconnu";

            return new ItemBuilder(Material.PLAYER_HEAD)
                    .name((online ? "&a&l" : "&c&l") + name)
                    .lore(
                            "",
                            "&a " + SQUARE + "&f Statut: " + (online ? "&aEn ligne" : "&cHors-ligne"),
                            "&a " + SQUARE + "&f Ajouté par: &b" + executorName,
                            "&a " + SQUARE + "&f Raison: &7" + this.meta.source(),
                            "")
                    .skullOwner(offlinePlayer)
                    .amount(this.meta.asOfflinePlayer().isOnline() ? 1 : 0)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            if (click.getType() != ClickType.DROP) {
                return;
            }

            this.whitelistService.unwhitelist(this.meta.id());
            click.getMenu().update();
        }
    }

    private final class FilterButton extends Button {

        @Override
        public ItemStack getIcon() {
            final var filterActive = WhitelistMenu.this.filterOfflineOnly;
            return new ItemBuilder(Material.HOPPER)
                    .name("&a&lFiltre")
                    .lore(
                            "",
                            "&a " + SQUARE + "&f Affichage: " + (filterActive ? "&c&lHors-ligne" : "&a&lTous"),
                            "",
                            "&7" + BAR + "&f Basculer entre &atous&f les joueurs",
                            "  et les joueurs &chors-ligne&f uniquement.",
                            "")
                    .glowing(filterActive)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = WhitelistMenu.this;
            new WhitelistMenu(menu.getPlayer(), menu.whitelistService, !menu.filterOfflineOnly).open();
        }
    }

    private final class CopyOfflineNamesButton extends Button {

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.PAPER)
                    .name("&c&lJoueurs déconnectés")
                    .lore(
                            "",
                            "&7" + BAR + "&f Envoie la liste de tous",
                            "  les joueurs dans la&b liste blanche",
                            "  actuellement&c hors-ligne&f.",
                            "")
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var player = click.getMenu().getPlayer();
            final var offlineNames = WhitelistMenu.this.whitelistService.getWhitelistedPlayers().stream()
                    .map(WhitelistMeta::asOfflinePlayer)
                    .filter(offlinePlayer -> !offlinePlayer.isOnline())
                    .map(offlinePlayer -> offlinePlayer.getName() != null ? offlinePlayer.getName() : "Inconnu")
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();

            if (offlineNames.isEmpty()) {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                return;
            }

            player.sendMessage(CC.prefix("&fHors-ligne &7(&c"
                    + offlineNames.size()
                    + "&7)&f: &c"
                    + Joiner.on("&f, &c").join(offlineNames)
                    + "&r."));
        }
    }
}
