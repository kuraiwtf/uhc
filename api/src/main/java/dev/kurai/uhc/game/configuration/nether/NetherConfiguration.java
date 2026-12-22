package dev.kurai.uhc.game.configuration.nether;

import dev.kurai.uhc.util.api.option.Option;
import org.bukkit.potion.PotionType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static dev.kurai.uhc.util.api.option.Option.option;
import static net.kyori.adventure.key.Key.key;

public final class NetherConfiguration {

    public static final Option<Boolean> ACCESS_OPTION = option(key("nether_access"), true);

    public static final Option<Boolean> POTIONS_OPTION = option(key("nether_potions"), true);
    public static final Option<Boolean> UPGRADED_POTIONS_OPTION = option(key("nether_upgraded_potions"), true);
    public static final Option<Boolean> EXTENDED_POTIONS_OPTION = option(key("nether_extended_potions"), true);
    public static final Option<Boolean> SPLASH_POTIONS_OPTION = option(key("nether_splash_potions"), true);

    private static final String UPGRADED_PREFIX = "STRONG_";
    private static final String EXTENDED_PREFIX = "LONG_";

    private static final Set<PotionType> UNCONFIGURABLE_TYPES = EnumSet.of(
            PotionType.WATER, PotionType.AWKWARD, PotionType.MUNDANE, PotionType.THICK, PotionType.LUCK);

    public static final Map<PotionType, Option<Boolean>> POTION_TYPE_OPTIONS = createPotionTypeOptions();

    private NetherConfiguration() {}

    public static boolean isPotionTypeEnabled(final PotionType type) {
        if (isUpgraded(type) && !UPGRADED_POTIONS_OPTION.getValue()) {
            return false;
        }

        if (isExtended(type) && !EXTENDED_POTIONS_OPTION.getValue()) {
            return false;
        }

        final Option<Boolean> option = POTION_TYPE_OPTIONS.get(baseType(type));
        return option == null || option.getValue();
    }

    private static Map<PotionType, Option<Boolean>> createPotionTypeOptions() {
        final Map<PotionType, Option<Boolean>> options = new EnumMap<>(PotionType.class);
        for (final PotionType type : PotionType.values()) {
            if (baseType(type) == type && !UNCONFIGURABLE_TYPES.contains(type)) {
                options.put(type, option(key("nether_potion_" + type.getKey().value()), true));
            }
        }

        return Collections.unmodifiableMap(options);
    }

    private static PotionType baseType(final PotionType type) {
        if (isUpgraded(type)) {
            return PotionType.valueOf(type.name().substring(UPGRADED_PREFIX.length()));
        }

        if (isExtended(type)) {
            return PotionType.valueOf(type.name().substring(EXTENDED_PREFIX.length()));
        }

        return type;
    }

    private static boolean isUpgraded(final PotionType type) {
        return type.name().startsWith(UPGRADED_PREFIX);
    }

    private static boolean isExtended(final PotionType type) {
        return type.name().startsWith(EXTENDED_PREFIX);
    }
}
