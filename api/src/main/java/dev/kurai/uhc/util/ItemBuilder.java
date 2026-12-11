package dev.kurai.uhc.util;

import com.google.common.collect.Lists;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.jetbrains.annotations.Contract;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;


public final class ItemBuilder {

    private static final Style DEFAULT_STYLE =
            Style.style(NamedTextColor.WHITE, TextDecoration.ITALIC.withState(false));

    private ItemStack itemStack;

    public ItemBuilder(final ItemStack itemStack) {
        this.itemStack = itemStack.clone();
    }

    public ItemBuilder(final Material material) {
        this(material, 1);
    }

    public ItemBuilder(final Material material, final int amount) {
        this(material, amount, 0);
    }

    public ItemBuilder(final Material material, final int amount, final int data) {
        this(new ItemStack(material, amount, (short) data));
    }

    @Override
    public ItemBuilder clone() {
        return new ItemBuilder(this.itemStack.clone());
    }

    public ItemBuilder editMeta(final Consumer<ItemMeta> modifier) {
        this.itemStack.editMeta(modifier);
        return this;
    }

    public <M extends ItemMeta> ItemBuilder editMeta(final Class<M> metaClass, final Consumer<? super M> modifier) {
        this.itemStack.editMeta(metaClass, modifier);
        return this;
    }

    public ItemBuilder addFlags(final ItemFlag... flags) {
        return this.editMeta(meta -> meta.addItemFlags(flags));
    }

    public ItemBuilder removeFlags(final ItemFlag... flags) {
        return this.editMeta(meta -> meta.removeItemFlags(flags));
    }

    public ItemBuilder enchant(final Enchantment enchantment, final int level) {
        if (this.itemStack.getType() == Material.ENCHANTED_BOOK) {
            this.editMeta(EnchantmentStorageMeta.class, meta -> meta.addStoredEnchant(enchantment, level, true));
        } else {
            this.itemStack.addUnsafeEnchantment(enchantment, level);
        }
        return this;
    }

    public ItemBuilder data(final int data) {
        this.itemStack.setDurability((short) data);
        return this;
    }

    public ItemBuilder amount(final int amount) {
        final int clamped = Math.clamp(amount, 1, 99);
        if (clamped > this.itemStack.getMaxStackSize()) {
            this.editMeta(meta -> meta.setMaxStackSize(clamped));
        }
        this.itemStack.setAmount(clamped);
        return this;
    }

    public ItemBuilder name(final String displayName) {
        return this.name(CC.legacy(displayName));
    }

    public ItemBuilder name(final Component component) {
        return this.editMeta(meta -> meta.displayName(component.applyFallbackStyle(DEFAULT_STYLE)));
    }

    public ItemBuilder name(final Component component, final Locale locale) {
        return this.name(GlobalTranslator.render(component, locale));
    }

    public ItemBuilder lore(final String... lines) {
        return this.lore(Arrays.asList(lines));
    }

    @Contract("_ -> this")
    public ItemBuilder lore(final Collection<String> lines) {
        final var lore = Lists.<Component>newArrayList();
        for (final var line : lines) {
            for (final String str : line.replace("\n", "%newline%")
                    .replace("<newline>", "%newline%")
                    .replace("<nl>", "%newline%")
                    .replace("<line>", "%newline%")
                    .split("%newline%")) {
                lore.add(CC.legacy(str));
            }
        }

        return this.lore(lore);
    }

    public ItemBuilder lore(final String[] line, final String... lines) {
        final var lore = Lists.<String>newArrayList();
        lore.addAll(Arrays.asList(line));
        lore.addAll(Arrays.asList(lines));
        return this.lore(lore);
    }

    public ItemBuilder lore(final Component... components) {
        return this.lore(Arrays.stream(components).toList());
    }

    public ItemBuilder lore(final List<Component> components) {
        return this.editMeta(itemMeta -> itemMeta.lore(components.stream()
                .map(component -> component.applyFallbackStyle(DEFAULT_STYLE))
                .toList()));
    }

    public ItemBuilder lore(final Component component, final Locale locale) {
        return this.lore(splitLines(GlobalTranslator.render(component, locale)));
    }

    private static List<Component> splitLines(final Component component) {
        final List<TextComponent.Builder> lines = Lists.newArrayList(Component.text());
        collectLines(component, Style.empty(), lines);
        return lines.stream().<Component>map(TextComponent.Builder::build).toList();
    }

    private static void collectLines(final Component component, final Style parentStyle,
                                     final List<TextComponent.Builder> lines) {
        final Style style = parentStyle.merge(component.style());
        if (component instanceof TextComponent text) {
            final String[] parts = text.content().split("\n", -1);
            for (int i = 0; i < parts.length; i++) {
                if (i > 0) {
                    lines.add(Component.text());
                }
                if (!parts[i].isEmpty()) {
                    lines.getLast().append(Component.text(parts[i], style));
                }
            }
        } else {
            lines.getLast().append(component.children(List.of()).style(style));
        }
        for (final Component child : component.children()) {
            collectLines(child, style, lines);
        }
    }

    public ItemBuilder unbreakable(final boolean unbreakable) {
        return this.editMeta(meta -> meta.setUnbreakable(unbreakable));
    }

    public ItemBuilder glowing(final boolean glowing) {
        return this.editMeta(meta -> meta.setEnchantmentGlintOverride(glowing ? true : null));
    }

    public ItemBuilder skullOwner(final OfflinePlayer owner) {
        return this.editMeta(SkullMeta.class, meta -> meta.setOwningPlayer(owner));
    }

    public ItemStack asItemStack() {
        return this.itemStack;
    }
}
