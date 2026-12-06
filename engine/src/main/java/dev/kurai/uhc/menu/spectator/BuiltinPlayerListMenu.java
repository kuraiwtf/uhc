package dev.kurai.uhc.menu.spectator;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.menu.template.PaginationTemplate;
import dev.kurai.uhc.profile.Profile;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.ItemBuilder;
import lombok.RequiredArgsConstructor;
import net.j4c0b3y.api.menu.Menu;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.pagination.PaginatedMenu;
import net.j4c0b3y.api.menu.pagination.PaginationSlot;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class BuiltinPlayerListMenu extends PaginatedMenu {

    private final UltraHardcoreAPI ultraHardcore;

    private boolean aliveOnly;

    public BuiltinPlayerListMenu(final Player player, final UltraHardcoreAPI ultraHardcore) {
        super("Joueurs", MenuSize.FIVE, player);
        this.ultraHardcore = ultraHardcore;
        this.aliveOnly = true;
    }

    @Override
    public List<Button> getEntries() {
        return this.ultraHardcore
                .profileService()
                .getProfile(profile -> !this.aliveOnly || profile.alive())
                .map(PlayerButton::new)
                .map(Button.class::cast)
                .stream()
                .toList();
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BorderTemplate(ItemStack.of(Material.CYAN_STAINED_GLASS_PANE)));
        this.apply(new PaginationTemplate());

        front.center(new PaginationSlot(this));
        front.set(4, new AliveFilterButton(this));
    }

    @Override
    public void update() {
        this.getForeground().set(4, new AliveFilterButton(this));
        super.update();
    }

    @RequiredArgsConstructor
    private static final class AliveFilterButton extends Button {

        private final BuiltinPlayerListMenu menu;

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.HOPPER)
                    .name(Component.text("Filtre des joueurs", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
                    .lore(
                            "",
                            "§d " + CC.SQUARE + "§f Filtre actuel: "
                                    + (this.menu.aliveOnly ? "§aJoueurs en vie" : "§cTous les joueurs"),
                            "")
                    .glowing(this.menu.aliveOnly)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            this.menu.aliveOnly = !this.menu.aliveOnly;
            this.menu.update();

            final Player player = this.menu.getPlayer();
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1, 1);
        }
    }

    @RequiredArgsConstructor
    private static final class PlayerButton extends Button {

        private final Profile profile;

        @Override
        public ItemStack getIcon() {
            return new ItemBuilder(Material.PLAYER_HEAD)
                    .skullOwner(this.profile.getOfflinePlayer())
                    .name(Component.text(this.profile.getName(), NamedTextColor.DARK_AQUA, TextDecoration.BOLD))
                    .lore(
                            "",
                            "Cliquez pour voir l'inventaire du joueur.",
                            ""
                    )
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final Menu menu = click.getMenu();
            menu.close();
            menu.getPlayer().performCommand("invsee " + this.profile.getName());
        }
    }
}
