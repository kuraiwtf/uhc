package dev.kurai.uhc.menu.scenario.button;

import dev.kurai.uhc.event.EventService;
import dev.kurai.uhc.game.scenario.AbstractScenario;
import dev.kurai.uhc.util.ItemBuilder;
import net.j4c0b3y.api.menu.button.Button;
import net.j4c0b3y.api.menu.button.ButtonClick;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;
import static net.kyori.adventure.text.format.NamedTextColor.GREEN;
import static net.kyori.adventure.text.format.TextDecoration.BOLD;

public final class ScenarioButton extends Button {

    private final @Nullable EventService eventService;
    private final AbstractScenario scenario;
    private final boolean editable;
    private final Locale locale;

    public ScenarioButton(final AbstractScenario scenario, final Locale locale) {
        this(null, scenario, false, locale);
    }

    public ScenarioButton(
            final @Nullable EventService eventService,
            final AbstractScenario scenario,
            final boolean editable,
            final Locale locale) {
        this.eventService = eventService;
        this.scenario = scenario;
        this.editable = editable;
        this.locale = locale;
    }

    @Override
    public ItemStack getIcon() {
        final var enabled = this.scenario.isEnabled();
        final TextComponent.Builder lore = text().append(translatable("uhc.menu.scenario.lore")
                .arguments(
                        this.scenario.getCategory().displayName(),
                        translatable(enabled ? "uhc.menu.scenario.status.enabled" : "uhc.menu.scenario.status.disabled"),
                        this.scenario.description()));

        if (this.editable) {
            lore.append(translatable("uhc.menu.scenario.lore.actions")
                    .arguments(translatable(
                            enabled ? "uhc.menu.scenario.action.disable" : "uhc.menu.scenario.action.enable")));
        }

        return new ItemBuilder(this.scenario.provideIcon())
                .name(text(this.scenario.getName(), GREEN, BOLD))
                .lore(lore.build(), this.locale)
                .glowing(enabled)
                .amount(enabled ? 1 : 0)
                .addFlags(ItemFlag.values())
                .asItemStack();
    }

    @Override
    public void onClick(final ButtonClick click) {
        if (!this.editable || this.eventService == null) {
            return;
        }

        this.scenario.setEnabled(!this.scenario.isEnabled());
        click.getMenu().update();

        if (this.scenario.isEnabled()) {
            this.scenario.onEnable();

            if (this.scenario instanceof final Listener listener) {
                this.eventService.registerListener(listener);
            }
        } else {
            this.scenario.onDisable();

            if (this.scenario instanceof final Listener listener) {
                this.eventService.unregisterListener(listener);
            }
        }
    }
}
