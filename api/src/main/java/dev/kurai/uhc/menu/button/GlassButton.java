package dev.kurai.uhc.menu.button;

import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.button.Button;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Contract;

public final class GlassButton extends Button {

    private final ItemStack display;

    public GlassButton(final ItemStack display) {
        this.display = display;
    }

    @Contract(pure = true)
    @Override
    public ItemStack getIcon() {
        return new ItemBuilder(this.display)
                .name("&0")
                .asItemStack();
    }
}
