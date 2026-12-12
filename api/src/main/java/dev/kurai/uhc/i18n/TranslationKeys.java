package dev.kurai.uhc.i18n;

import dev.kurai.i18n4j.TranslationKey;

import static dev.kurai.i18n4j.TranslationKey.translationKey;

public final class TranslationKeys {

    public static final TranslationKey BASE_KEY = translationKey("uhc");

    public static final TranslationKey ITEM_KEY = BASE_KEY.append("item");

    public static final TranslationKey SCENARIO_KEY = BASE_KEY.append("scenario");
}
