package dev.kurai.uhc.profile.component;

import dev.kurai.uhc.ecs.component.Component;

import java.util.Locale;

public record LocaleComponent(Locale locale) implements Component {}
