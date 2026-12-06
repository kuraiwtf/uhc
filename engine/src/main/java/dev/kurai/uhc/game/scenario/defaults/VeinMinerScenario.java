package dev.kurai.uhc.game.scenario.defaults;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.game.scenario.AbstractScenario;
import dev.kurai.uhc.game.scenario.ScenarioCategory;
import dev.kurai.uhc.util.Ores;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class VeinMinerScenario extends AbstractScenario implements Listener {

    private static final Set<UUID> VEIN_MINING = Sets.newHashSet();

    public VeinMinerScenario(final UltraHardcoreAPI ultraHardcore) {
        super("vein_miner", "Vein Miner", ultraHardcore, ScenarioCategory.MINING);
    }

    @Override
    public ItemStack provideIcon() {
        return ItemStack.of(Material.DIAMOND_ORE);
    }

    @EventHandler
    public void onBreak(final BlockBreakEvent event) {
        final Block block = event.getBlock();
        final Player player = event.getPlayer();
        if (!Ores.isOre(block.getType()) || VEIN_MINING.contains(player.getUniqueId())) {
            return;
        }

        final List<Block> ores = this.check(block);
        new VeinMinerTask(player, ores).runTaskTimer(this.ultraHardcore.plugin(), 0, 1L);
        VEIN_MINING.add(player.getUniqueId());
    }

    private List<Block> check(final Block block) {
        final var checkedBlocks = Sets.<Block>newHashSet();
        final var logBlocks = Lists.<Block>newArrayList();
        final var toCheck = Queues.<Block>newArrayDeque();

        checkedBlocks.add(block);
        toCheck.add(block);

        while (!toCheck.isEmpty() && logBlocks.size() < 100) {
            final var current = toCheck.poll();

            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        final var blockAt =
                                current.getLocation().clone().add(x, y, z).getBlock();
                        if (!checkedBlocks.add(blockAt)) {
                            continue;
                        }

                        if (Ores.isSameOre(blockAt.getType(), block.getType())) {
                            toCheck.add(blockAt);
                            logBlocks.add(blockAt);
                        }
                    }
                }
            }
        }

        return logBlocks;
    }

    private static final class VeinMinerTask extends BukkitRunnable {

        private final Player player;
        private final List<Block> blocks;

        public VeinMinerTask(final Player player, final List<Block> blocks) {
            this.player = player;
            this.blocks = blocks;
        }

        @Override
        public void run() {
            if (!this.player.isOnline()) {
                VEIN_MINING.remove(this.player.getUniqueId());
                this.cancel();
                return;
            }

            for (int i = 0; i < 4; i++) {
                if (this.blocks.isEmpty()) {
                    VEIN_MINING.remove(this.player.getUniqueId());
                    this.cancel();
                    return;
                }

                final var ore = this.blocks.removeFirst();
                if (!ore.getType().isAir()) {
                    this.player.breakBlock(ore);
                    ore.getWorld().playSound(ore.getLocation(), Sound.BLOCK_WOOD_BREAK, 1f, 1f);
                }
            }
        }
    }
}
