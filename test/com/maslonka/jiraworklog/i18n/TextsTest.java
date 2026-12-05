package com.maslonka.jiraworklog.i18n;

import org.junit.Test;

import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.Assert.assertEquals;

public class TextsTest {
    @Test
    public void switchesLanguageAndFallsBackToEnglish() {
        try {
            Texts.setLanguage("sk");
            assertEquals("Týždeň", Texts.text("week"));
            Texts.setLanguage("cs");
            assertEquals("Týden", Texts.text("week"));
            Texts.setLanguage("fr");
            assertEquals("Week", Texts.text("week"));
            assertEquals(Locale.ENGLISH, Texts.locale());
        } finally {
            Texts.setLanguage("en");
        }
    }

    @Test
    public void translationsCoverTheEnglishCatalog() {
        var control = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
        var english = ResourceBundle.getBundle("messages.Worklog", Locale.ROOT, control);
        for (String code : new String[]{"sk", "cs"}) {
            var locale = Locale.forLanguageTag(code);
            var localized = ResourceBundle.getBundle("messages.Worklog", locale, control);
            assertEquals(locale, localized.getLocale());
            assertEquals(english.keySet(), localized.keySet());
        }
    }
}
