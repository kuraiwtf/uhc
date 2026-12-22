package dev.kurai.uhc.menu.rules.nether;

import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.menu.template.PaginationTemplate;
import dev.kurai.uhc.util.ItemBuilder;
import dev.kurai.uhc.util.api.option.Option;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.pagination.PaginatedMenu;
import net.j4c0b3y.api.menu.pagination.PaginationSlot;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;

import static dev.kurai.uhc.game.configuration.nether.NetherConfiguration.POTION_TYPE_OPTIONS;
import static dev.kurai.uhc.util.CC.SQUARE;
import static net.kyori.adventure.text.Component.translatable;
import static net.kyori.adventure.text.format.NamedTextColor.GREEN;
import static net.kyori.adventure.text.format.NamedTextColor.RED;
import static net.kyori.adventure.text.format.TextDecoration.BOLD;

@NullMarked
public final class PotionTypesMenu extends PaginatedMenu {

    private final boolean editable;

    public PotionTypesMenu(final Player player, final boolean editable) {
        super("Types de potions", MenuSize.FIVE, player);
        this.editable = editable;
    }

    @Override
    public void setup(final BackgroundLayer background, final ForegroundLayer foreground) {
        this.apply(new BorderTemplate(new ItemStack(Material.RED_STAINED_GLASS_PANE)));
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new PaginationTemplate());

        foreground.center(new PaginationSlot(this));
    }

    @Override
    public List<Button> getEntries() {
        return POTION_TYPE_OPTIONS.entrySet().stream()
                .map(entry -> new PotionTypeButton(entry.getKey(), entry.getValue(), this.editable))
                .map(Button.class::cast)
                .toList();
    }

    private static final class PotionTypeButton extends Button {

        private final PotionType type;
        private final Option<Boolean> option;
        private final boolean editable;

        private PotionTypeButton(final PotionType type, final Option<Boolean> option, final boolean editable) {
            this.type = type;
            this.option = option;
            this.editable = editable;
        }

        @Override
        public ItemStack getIcon() {
            final boolean enabled = this.option.getValue();
            final var lore = new ArrayList<String>();
            lore.add("");
            lore.add((enabled ? "&a " : "&c ") + SQUARE + "&f Statut: " + (enabled ? "&aOui" : "&cNon"));
            lore.add("");
            if (this.editable) {
                lore.add("&6» &eCliquez-ici pour " + (enabled ? "désactiver" : "activer"));
                lore.add("");
            }

            return new ItemBuilder(Material.POTION)
                    .editMeta(PotionMeta.class, meta -> meta.setBasePotionType(this.type))
                    .name(translatable(
                            "item.minecraft.potion.effect." + this.type.getKey().value(), enabled ? GREEN : RED, BOLD))
                    .lore(lore)
                    .glowing(enabled)
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            if (!this.editable) {
                return;
            }

            this.option.setValue(!this.option.getValue());
            click.getMenu().update();
        }
    }
}
