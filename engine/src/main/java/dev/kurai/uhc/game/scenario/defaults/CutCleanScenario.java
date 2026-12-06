package dev.kurai.uhc.game.scenario.defaults;

import com.google.common.collect.Lists;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.game.scenario.AbstractScenario;
import dev.kurai.uhc.game.scenario.ScenarioCategory;
import dev.kurai.uhc.util.Ores;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static org.bukkit.Material.*;

public final class CutCleanScenario extends AbstractScenario implements Listener {

    private static final Collection<EntityType> ALLOWED_ENTITIES =
            Set.of(EntityType.COW, EntityType.PIG, EntityType.CHICKEN, EntityType.SHEEP, EntityType.RABBIT);
    public CutCleanScenario(final UltraHardcoreAPI ultraHardcore) {
        super("cut_clean", "Cut Clean", ultraHardcore, ScenarioCategory.MINING);
    }

    @Override
    public List<String> provideLore() {
        return Lists.newArrayList("La viande et les minerais", "sont cuits automatiquement.");
    }

    @Override
    public ItemStack provideIcon() {
        return new ItemStack(Material.IRON_INGOT);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        final var block = event.getBlock();
        if (!event.isDropItems() || !Ores.isOre(block.getType())) {
            return;
        }

        final var player = event.getPlayer();
        final var drops = block.getDrops(player.getInventory().getItemInMainHand(), player);
        if (drops.isEmpty()) {
            return;
        }

        var smelted = false;
        event.setDropItems(false);
        for (final var drop : drops) {
            final var smeltedType = Ores.smelt(drop.getType());
            final var stack = smeltedType == null ? drop : drop.withType(smeltedType);
            smelted |= smeltedType != null;
            for (final var leftover : player.getInventory().addItem(stack).values()) {
                block.getWorld().dropItemNaturally(player.getLocation(), leftover);
            }
        }

        if (smelted) {
            player.giveExp(ThreadLocalRandom.current().nextInt(3, 7));
        }
    }

    @EventHandler
    public void onDeath(final EntityDeathEvent event) {
        final var entity = event.getEntity();
        if (!ALLOWED_ENTITIES.contains(entity.getType())) {
            return;
        }

        event.getDrops().clear();

        final var world = entity.getWorld();
        final var location = entity.getLocation();

        final var leather = new ItemStack(LEATHER, 2);

        switch (entity.getType()) {
            case COW -> {
                world.dropItemNaturally(location, new ItemStack(COOKED_BEEF, 2));
                world.dropItemNaturally(location, leather);
            }
            case CHICKEN -> {
                world.dropItemNaturally(location, new ItemStack(COOKED_CHICKEN, 2));
                world.dropItemNaturally(location, new ItemStack(FEATHER, 2));
            }
            case PIG -> world.dropItemNaturally(location, new ItemStack(COOKED_PORKCHOP, 2));
            case SHEEP -> {
                world.dropItemNaturally(location, new ItemStack(COOKED_MUTTON, 2));
                world.dropItemNaturally(location, new ItemStack(WHITE_WOOL));
            }
            case RABBIT -> {
                world.dropItemNaturally(location, new ItemStack(COOKED_RABBIT, 2));
                world.dropItemNaturally(location, leather);
            }
        }
    }
}
