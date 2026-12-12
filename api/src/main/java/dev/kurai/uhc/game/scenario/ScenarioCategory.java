package dev.kurai.uhc.game.scenario;

import dev.kurai.uhc.i18n.TranslationKeys;
import dev.kurai.uhc.util.Color;
import net.kyori.adventure.text.Component;

import static net.kyori.adventure.text.Component.translatable;

public record ScenarioCategory(String id, Color color) {

    public static final ScenarioCategory COMBAT = new ScenarioCategory("combat", Color.RED);
    public static final ScenarioCategory GAMEPLAY = new ScenarioCategory("gameplay", Color.GREEN);
    public static final ScenarioCategory MINING = new ScenarioCategory("mining", Color.GOLD);
    public static final ScenarioCategory UTILITY = new ScenarioCategory("utility", Color.AQUA);

    public Component displayName() {
        return translatable(
                TranslationKeys.SCENARIO_KEY.append("category").append(this.id).key(), this.color.asTextColor());
    }
}
