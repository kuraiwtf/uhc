package dev.kurai.uhc.menu.rules.nether;

import dev.kurai.uhc.util.api.option.Option;
import org.bukkit.Material;
import org.jspecify.annotations.NullMarked;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static dev.kurai.uhc.game.configuration.nether.NetherConfiguration.*;
import static dev.kurai.uhc.util.CC.SQUARE;

@NullMarked
public enum NetherSetting {
    ACCESS("Accès au Nether", Material.OBSIDIAN, "&5", ACCESS_OPTION, "l'accès au&5 Nether&f."),
    POTIONS("Potions", Material.BREWING_STAND, "&d", POTIONS_OPTION, "la préparation des&d potions&f."),
    UPGRADED(
            "Potions améliorées",
            Material.GLOWSTONE_DUST,
            "&e",
            UPGRADED_POTIONS_OPTION,
            "les potions de&e niveau II&f."),
    EXTENDED("Potions prolongées", Material.REDSTONE, "&4", EXTENDED_POTIONS_OPTION, "les potions&4 prolongées&f."),
    SPLASH("Potions jetables", Material.GUNPOWDER, "&7", SPLASH_POTIONS_OPTION, "les potions&7 jetables&f.");

    private final String name;
    private final Material material;
    private final String color;
    private final Option<Boolean> option;
    private final String description;

    NetherSetting(
            final String name,
            final Material material,
            final String color,
            final Option<Boolean> option,
            final String description) {
        this.name = name;
        this.material = material;
        this.color = color;
        this.option = option;
        this.description = description;
    }

    public static List<String> statusLore() {
        final long enabledTypes =
                POTION_TYPE_OPTIONS.values().stream().filter(Option::getValue).count();
        return Stream.concat(
                        Arrays.stream(values()).map(NetherSetting::statusLine),
                        Stream.of("&b " + SQUARE + "&f Types de potions: &b" + enabledTypes + "&7/&b"
                                + POTION_TYPE_OPTIONS.size()))
                .toList();
    }

    public String getName() {
        return this.name;
    }

    public Material getMaterial() {
        return this.material;
    }

    public String getColor() {
        return this.color;
    }

    public Option<Boolean> getOption() {
        return this.option;
    }

    public String getDescription() {
        return this.description;
    }

    private String statusLine() {
        return this.color + " " + SQUARE + "&f " + this.name + ": " + (this.option.getValue() ? "&aOui" : "&cNon");
    }
}
