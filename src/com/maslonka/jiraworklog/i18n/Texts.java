package com.maslonka.jiraworklog.i18n;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public final class Texts {
    private static volatile ResourceBundle messages = bundle(Locale.ENGLISH);

    private Texts() {}

    public static List<String> languageCodes() {
        return List.of("en", "bg", "ca", "cs", "da", "de", "el", "es", "et", "fi", "fr", "hr", "hu", "id",
                "it", "ja", "ko", "lt", "lv", "nl", "no", "pl", "pt", "ro", "ru", "sk", "sl", "sr", "sv",
                "th", "tr", "uk", "vi", "zh");
    }

    public static void setLanguage(String language) {
        messages = bundle(Locale.forLanguageTag(language));
    }

    private static ResourceBundle bundle(Locale locale) {
        return ResourceBundle.getBundle("messages.Worklog", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
    }

    public static Locale locale() {
        var locale = messages.getLocale();
        return Locale.ROOT.equals(locale) ? Locale.ENGLISH : locale;
    }

    public static String text(String key) {
        return messages.getString(key);
    }
}
