package dev.kurai.uhc.module.power.defaults.item;

import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.adventure.UltraHardcoreKey;
import dev.kurai.uhc.module.power.AbstractPower;
import dev.kurai.uhc.module.power.restriction.defaults.CooldownPowerRestriction;
import dev.kurai.uhc.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

public abstract class AbstractItemPower extends AbstractPower {

    public static final NamespacedKey POWER_KEY = UltraHardcoreKey.namespacedKey("power_identifier");

    protected AbstractItemPower(
            final String identifier, final String name, final UUID owner, final UltraHardcoreAPI ultraHardcore) {
        super(identifier, name, owner, ultraHardcore);
    }

    public abstract ItemStack provideIcon(final Player player);

    public ItemStack getIcon(final Player player) {
        return new ItemBuilder(this.ultraHardcore.powerService().provideIcon(this, player))
                .editMeta(itemMeta -> itemMeta.getPersistentDataContainer()
                        .set(POWER_KEY, PersistentDataType.STRING, this.identifier))
                .asItemStack();
    }

    public Object provideGlint(final Player player) {
        final CooldownPowerRestriction cooldown = this.findRestriction(CooldownPowerRestriction.class, this.identifier);
        if (cooldown != null && cooldown.restrictsPower(this, player)) {
            return "#AA0000";
        }

        return this.useColorForGlint() ? this.getColor().asJavaColor().getRGB() : "";
    }

    public boolean useColorForGlint() {
        return false;
    }

    public boolean shouldDistributePower(final Player player) {
        return true;
    }

    public boolean isSimilar(final ItemStack itemStack) {
        return itemStack != null
                && itemStack.getType() != Material.AIR
                && itemStack.getPersistentDataContainer().has(POWER_KEY)
                && itemStack
                        .getPersistentDataContainer()
                        .get(POWER_KEY, PersistentDataType.STRING)
                        .equals(this.identifier);
    }

    public final boolean hasPowerInHand(final Player player) {
        return this.isSimilar(player.getInventory().getItemInMainHand());
    }
}
