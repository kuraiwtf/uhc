package dev.kurai.uhc.menu.spectator;

import com.google.common.collect.Lists;
import dev.kurai.uhc.menu.button.GlassButton;
import dev.kurai.uhc.menu.button.ItemButton;
import dev.kurai.uhc.module.power.AbstractPower;
import dev.kurai.uhc.module.power.restriction.PowerRestriction;
import dev.kurai.uhc.profile.Profile;
import dev.kurai.uhc.util.CC;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.Menu;
import net.j4c0b3y.api.menu.MenuSize;
import net.j4c0b3y.api.menu.annotation.AutoUpdate;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.layer.impl.BackgroundLayer;
import net.j4c0b3y.api.menu.layer.impl.ForegroundLayer;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;

import java.text.DecimalFormat;

import static dev.kurai.uhc.util.CC.HEART;
import static dev.kurai.uhc.util.CC.SQUARE;

@AutoUpdate(2)
public final class InventoryViewMenu extends Menu {

    private final Player target;
    private final Profile profile;

    public InventoryViewMenu(final Player player, final Player target, final Profile profile) {
        super("Inventaire - %s".formatted(target.getName()), MenuSize.SIX, player);
        this.target = target;
        this.profile = profile;
    }

    @Override
    public void setup(final BackgroundLayer back, final ForegroundLayer front) {
        final GlassButton glass = new GlassButton(new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
        back.row(4, glass);

        int inventorySlot = 0;
        for (final ItemStack stack : this.target.getInventory().getContents()) {
            if (stack == null || stack.getType() == Material.AIR) {
                inventorySlot++;
                continue;
            }

            front.set(inventorySlot++, new ItemButton(stack));
        }

        int armorSlot = 0;
        for (final ItemStack stack : this.target.getInventory().getArmorContents()) {
            if (stack == null || stack.getType() == Material.AIR) {
                front.set(
                        armorSlot++,
                        5,
                        new ItemButton(new ItemBuilder(Material.RED_DYE)
                                .name("&c&lAucune pièce")
                                .lore("", "&cCe joueur ne porte pas", "&cde pièce d'armure à cet", "&cemplacement.", "")
                                .asItemStack()));
                continue;
            }

            front.set(armorSlot++, 5, new ItemButton(stack));
        }

        back.set(4, 5, glass);
        front.set(5, 5, new HealthButton(this.target));
        front.set(6, 5, new AbilitiesButton(this.target, this.profile));
        front.set(7, 5, new EffectButton(this.target));
        front.set(8, 5, new InformationButton(this.target, this.profile));
    }

    private static final class HealthButton extends Button {

        private final Player target;

        private HealthButton(final Player target) {
            this.target = target;
        }

        @Override
        public ItemStack getIcon() {
            final DecimalFormat decimalFormat = new DecimalFormat("#.#");
            return new ItemBuilder(Material.APPLE)
                    .name("&c&lSanté")
                    .lore(
                            "",
                            "&8 "
                                    + SQUARE
                                    + "&r Vie: &c"
                                    + decimalFormat.format(this.target.getHealth() / 2)
                                    + "§4"
                                    + HEART,
                            "&8 "
                                    + SQUARE
                                    + "&r Absorption: &e"
                                    + decimalFormat.format(this.target.getAbsorptionAmount() / 2)
                                    + "§6"
                                    + HEART,
                            "",
                            "&8 " + SQUARE + "&r Nourriture: &a" + decimalFormat.format(this.target.getFoodLevel()),
                            "&8 " + SQUARE + "&r Saturation: &a" + decimalFormat.format(this.target.getSaturation()),
                            "")
                    .asItemStack();
        }
    }

    private static final class AbilitiesButton extends Button {

        private final Player target;
        private final Profile profile;

        private AbilitiesButton(final Player target, final Profile profile) {
            this.target = target;
            this.profile = profile;
        }

        @Override
        public ItemStack getIcon() {
            final var lines = Lists.<String>newArrayList();
            lines.add("");
            final var powers = this.profile.getPowers();
            if (powers.isEmpty()) {
                lines.add("&8 " + SQUARE + "&r Aucun pouvoir");
            } else {
                for (final AbstractPower power : powers) {
                    boolean restricted = false;

                    for (final PowerRestriction restriction : power.getRestrictions()) {
                        if (restriction.restrictsPower(power, this.target)) {
                            restricted = true;
                            break;
                        }
                    }

                    lines.add("&8 "
                            + SQUARE
                            + "&r "
                            + power.getName()
                            + " "
                            + (restricted ? "&cRestreint" : "&aUtilisable"));
                }
            }
            lines.add("");

            return new ItemBuilder(Material.NETHER_STAR)
                    .name("&a&lCapacités")
                    .lore(lines)
                    .asItemStack();
        }
    }

    private static final class EffectButton extends Button {

        private final Player target;

        private EffectButton(final Player target) {
            this.target = target;
        }

        @Override
        public ItemStack getIcon() {
            final var lines = Lists.<Component>newArrayList();
            lines.add(Component.empty());
            final var effects = this.target.getActivePotionEffects();
            if (effects.isEmpty()) {
                lines.add(CC.legacy("&8 " + SQUARE + "&r Aucun effet"));
            } else {
                for (final PotionEffect effect : effects) {
                    lines.add(CC.legacy(
                            "&8 "
                                    + SQUARE
                                    + "&r %s: &d"
                                    + (effect.getAmplifier() + 1)
                                    + "&8 (&d"
                                    + (effect.getDuration() / 20)
                                    + "s&8)",
                            Component.translatable(effect.getType())));
                }
            }
            lines.add(Component.empty());

            return new ItemBuilder(Material.SPLASH_POTION)
                    .editMeta(PotionMeta.class, meta -> meta.setBasePotionType(PotionType.STRONG_HEALING))
                    .name("&d&lEffets")
                    .lore(lines)
                    .addFlags(ItemFlag.values())
                    .asItemStack();
        }
    }

    private static final class InformationButton extends Button {

        private final Player target;
        private final Profile profile;

        private InformationButton(final Player target, final Profile profile) {
            this.target = target;
            this.profile = profile;
        }

        @Override
        public ItemStack getIcon() {
            final Location location = this.target.getLocation();
            return new ItemBuilder(Material.PLAYER_HEAD)
                    .name("&b&l%s".formatted(this.target.getName()))
                    .lore(
                            "",
                            "&8 "
                                    + SQUARE
                                    + "&r Éliminations:&c %d &8(&c%d&8)"
                                            .formatted(this.profile.kills(), this.profile.assists()),
                            "",
                            "&8 "
                                    + SQUARE
                                    + "&r Position: &b%.1f&f, &b%.1f&f, &b%.1f&f"
                                            .formatted(location.getX(), location.getY(), location.getZ()),
                            "&8 " + SQUARE
                                    + "&r Monde: &b%s"
                                            .formatted(location.getWorld().getName()),
                            "",
                            "&8 " + SQUARE + "&r Feu: &c%d ticks".formatted(Math.max(0, this.target.getFireTicks())),
                            "&8 "
                                    + SQUARE
                                    + "&r En l'air: %s".formatted((this.target.isOnGround() ? "&cNon" : "&aOui")),
                            "&8 "
                                    + SQUARE
                                    + "&r Marche: &a%.1f%%".formatted(((this.target.getWalkSpeed() / 0.2) * 100)),
                            "&8 " + SQUARE + "&r Vol: &a%.1f%%".formatted(((this.target.getFlySpeed() / 0.1) * 100)),
                            "")
                    .skullOwner(this.target)
                    .asItemStack();
        }
    }
}
