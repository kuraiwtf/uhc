package dev.kurai.uhc.menu.rules.enchantment;

import dev.kurai.uhc.game.enchantment.EnchantmentLimitService;
import dev.kurai.uhc.game.enchantment.EnchantmentLimitType;
import dev.kurai.uhc.menu.button.ItemButton;
import dev.kurai.uhc.menu.template.BackTemplate;
import dev.kurai.uhc.menu.template.BorderTemplate;
import dev.kurai.uhc.menu.template.PaginationTemplate;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.j4c0b3y.api.menu.pagination.PaginatedMenu;
import net.j4c0b3y.api.menu.pagination.PaginationSlot;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public final class EnchantmentLimitViewMenu extends PaginatedMenu {

    private static final Map<EnchantmentLimitType, Material> REPRESENTATIVES = Map.of(
            EnchantmentLimitType.GLOBAL, Material.BOOK,
            EnchantmentLimitType.IRON, Material.IRON_SWORD,
            EnchantmentLimitType.DIAMOND, Material.DIAMOND_SWORD);

    private final EnchantmentLimitService limitService;

    public EnchantmentLimitViewMenu(final Player player, final EnchantmentLimitService limitService) {
        super("Vos limites d'enchantement", MenuSize.SIX, player);
        this.limitService = limitService;
    }

    @Override
    public List<Button> getEntries() {
        return EnchantmentLimitListMenu.sortedEnchantments().stream()
                .map(enchantment -> new ItemButton(this.icon(enchantment)))
                .map(Button.class::cast)
                .toList();
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        this.apply(new BorderTemplate(new ItemStack(Material.PURPLE_STAINED_GLASS_PANE)));
        this.apply(new BackTemplate(this.getPreviousMenu()));
        this.apply(new PaginationTemplate());

        front.center(new PaginationSlot(this));
    }

    private ItemStack icon(final Enchantment enchantment) {
        final var lore = new ArrayList<String>();
        lore.add("");
        for (final var type : EnchantmentLimitType.values()) {
            lore.add(type.color()
                    + " "
                    + SQUARE
                    + "&f "
                    + type.alias().substring(0, 1).toUpperCase()
                    + type.alias().substring(1)
                    + ": "
                    + this.format(enchantment, type));
        }
        lore.add("");

        return new ItemBuilder(Material.ENCHANTED_BOOK)
                .name(CC.legacy("&d&l%s", enchantment.description()))
                .lore(lore)
                .asItemStack();
    }

    private String format(final Enchantment enchantment, final EnchantmentLimitType type) {
        final OptionalInt limit = this.limitService.effectiveLimit(
                this.getPlayer().getUniqueId(), REPRESENTATIVES.get(type), enchantment);
        if (limit.isEmpty()) {
            return "&aVanilla &7(" + enchantment.getMaxLevel() + ")";
        }
        return limit.getAsInt() == 0 ? "&cInterdit" : "&e" + limit.getAsInt();
    }
}
