package dev.kurai.uhc.menu.rules.enchantment;

import dev.kurai.uhc.game.enchantment.EnchantmentLimitService;
import dev.kurai.uhc.game.enchantment.EnchantmentLimitType;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.menu.template.PaginationTemplate;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.pagination.PaginatedMenu;
import net.j4c0b3y.api.menu.pagination.PaginationSlot;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;

import static dev.kurai.uhc.util.CC.BAR;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class EnchantmentLimitListMenu extends PaginatedMenu {

    private final EnchantmentLimitService limitService;
    private final EnchantmentLimitType type;
    private final @Nullable UUID target;

    public EnchantmentLimitListMenu(
            final Player player,
            final EnchantmentLimitService limitService,
            final EnchantmentLimitType type,
            final @Nullable UUID target) {
        super("Limites: " + type.alias(), MenuSize.SIX, player);
        this.limitService = limitService;
        this.type = type;
        this.target = target;
    }

    public static List<Enchantment> sortedEnchantments() {
        return Arrays.stream(Enchantment.values())
                .sorted(Comparator.comparing(enchantment -> enchantment.getKey().getKey()))
                .toList();
    }

    @Override
    public List<Button> getEntries() {
        return sortedEnchantments().stream()
                .map(EnchantmentButton::new)
                .map(Button.class::cast)
                .toList();
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new BorderTemplate(new ItemStack(Material.PURPLE_STAINED_GLASS_PANE)));
        this.apply(new PaginationTemplate());

        front.center(new PaginationSlot(this));
    }

    private OptionalInt limit(final Enchantment enchantment) {
        return this.target == null
                ? this.limitService.limit(this.type, enchantment)
                : this.limitService.limit(this.target, this.type, enchantment);
    }

    private void limit(final Enchantment enchantment, final int level) {
        if (this.target == null) {
            this.limitService.limit(this.type, enchantment, level);
        } else {
            this.limitService.limit(this.target, this.type, enchantment, level);
        }
    }

    private void reset(final Enchantment enchantment) {
        if (this.target == null) {
            this.limitService.resetLimit(this.type, enchantment);
        } else {
            this.limitService.resetLimit(this.target, this.type, enchantment);
        }
    }

    private final class EnchantmentButton extends Button {

        private final Enchantment enchantment;

        private EnchantmentButton(final Enchantment enchantment) {
            this.enchantment = enchantment;
        }

        @Override
        public ItemStack getIcon() {
            final var limit = EnchantmentLimitListMenu.this.limit(this.enchantment);
            final var color = EnchantmentLimitListMenu.this.type.color();
            final var value = limit.isEmpty()
                    ? "&aVanilla &7(" + this.enchantment.getMaxLevel() + ")"
                    : limit.getAsInt() == 0 ? "&cInterdit" : color + limit.getAsInt();

            return new ItemBuilder(limit.isPresent() ? Material.ENCHANTED_BOOK : Material.BOOK)
                    .name(CC.legacy(color + "&l%s", this.enchantment.description()))
                    .lore(
                            "",
                            color + " " + SQUARE + "&f Limite: " + value,
                            "",
                            "&7" + BAR + "&f Clic gauche: &a+1",
                            "&7" + BAR + "&f Clic droit: &c-1",
                            "&7" + BAR + "&f Shift + clic: &evanilla",
                            "")
                    .glowing(limit.isPresent())
                    .asItemStack();
        }

        @Override
        public void onClick(final ButtonClick click) {
            final var menu = EnchantmentLimitListMenu.this;
            final var vanilla = this.enchantment.getMaxLevel();
            final var current = menu.limit(this.enchantment);
            final var clickType = click.getType();

            if (clickType.isShiftClick()) {
                menu.reset(this.enchantment);
            } else if (clickType == ClickType.LEFT) {
                if (current.isPresent()) {
                    final var next = current.getAsInt() + 1;
                    if (next >= vanilla) {
                        menu.reset(this.enchantment);
                    } else {
                        menu.limit(this.enchantment, next);
                    }
                }
            } else if (clickType == ClickType.RIGHT) {
                menu.limit(this.enchantment, Math.max(0, current.orElse(vanilla) - 1));
            }

            click.getMenu().update();
        }
    }
}
