package dev.kurai.uhc.game.scenario.defaults;

import com.google.common.collect.Lists;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.game.scenario.AbstractScenario;
import dev.kurai.uhc.game.scenario.ScenarioCategory;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Set;

import static org.bukkit.Material.*;

public final class CobblestoneOnlyScenario extends AbstractScenario implements Listener {

    private static final Set<Material> STONE_VARIANTS =
            Set.of(STONE, GRANITE, DIORITE, ANDESITE, DEEPSLATE, COBBLED_DEEPSLATE, TUFF);

    public CobblestoneOnlyScenario(final UltraHardcoreAPI ultraHardcore) {
        super("cobblestone_only", "Cobble Only", ultraHardcore, ScenarioCategory.MINING);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockDropItem(final BlockDropItemEvent event) {
        for (final var item : event.getItems()) {
            final var stack = item.getItemStack();
            if (STONE_VARIANTS.contains(stack.getType())) {
                item.setItemStack(stack.withType(COBBLESTONE));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(final BlockExplodeEvent event) {
        this.convert(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(final EntityExplodeEvent event) {
        this.convert(event.blockList());
    }

    private void convert(final List<Block> blocks) {
        for (final var block : blocks) {
            if (STONE_VARIANTS.contains(block.getType())) {
                block.setType(COBBLESTONE, false);
            }
        }
    }

    @Override
    public List<String> provideLore() {
        return Lists.newArrayList("Les variantes de pierre", "sont§c désactivées§r.");
    }

    @Override
    public ItemStack provideIcon() {
        return new ItemStack(Material.COBBLESTONE);
    }
}
