package dev.kurai.uhc.game.scenario.defaults;

import com.google.common.collect.Lists;
import dev.kurai.uhc.UltraHardcoreAPI;
import dev.kurai.uhc.game.scenario.AbstractScenario;
import dev.kurai.uhc.game.scenario.ScenarioCategory;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;

public final class HasteyBoysScenario extends AbstractScenario implements Listener {

    private static final Collection<Material> TOOLS = Lists.newArrayList();

    static {
        TOOLS.addAll(Tag.ITEMS_PICKAXES.getValues());
        TOOLS.addAll(Tag.ITEMS_AXES.getValues());
        TOOLS.addAll(Tag.ITEMS_SHOVELS.getValues());
        TOOLS.addAll(Tag.ITEMS_HOES.getValues());
        TOOLS.add(Material.SHEARS);
    }

    public HasteyBoysScenario(final UltraHardcoreAPI ultraHardcore) {
        super("hastey_boys", "Hastey Boys", ultraHardcore, ScenarioCategory.MINING);
    }

    @Override
    public List<String> provideLore() {
        return Lists.newArrayList(
                "Les outils fabriqués sont enchantés", "§bEfficacité III§r ainsi que§b Solidité III§r.");
    }

    @Override
    public ItemStack provideIcon() {
        return new ItemStack(Material.IRON_PICKAXE);
    }

    @EventHandler
    public void onPrepareItemCraft(final PrepareItemCraftEvent event) {
        final var recipe = event.getRecipe();
        if (recipe == null) {
            return;
        }

        final var result = recipe.getResult();
        if (!TOOLS.contains(result.getType())) {
            return;
        }

        result.addUnsafeEnchantment(Enchantment.EFFICIENCY, 3);
        result.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        event.getInventory().setResult(result);
    }
}
