package com.maslonka.jiraworklog.i18n;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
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
            Texts.setLanguage("de");
            assertEquals("Woche", Texts.text("week"));
            Texts.setLanguage("fr");
            assertEquals("Semaine", Texts.text("week"));
            Texts.setLanguage("is");
            assertEquals("Week", Texts.text("week"));
            assertEquals(Locale.ENGLISH, Texts.locale());
        } finally {
            Texts.setLanguage("en");
        }
    }

    @Test
    public void translationsCoverTheEnglishCatalog() throws IOException {
        var control = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
        var english = ResourceBundle.getBundle("messages.Worklog", Locale.ROOT, control);
        for (String code : Texts.languageCodes()) {
            if ("en".equals(code)) continue;
            var locale = Locale.forLanguageTag(code);
            var localized = ResourceBundle.getBundle("messages.Worklog", locale, control);
            assertEquals(locale, localized.getLocale());
            var path = "/messages/Worklog_" + code + ".properties";
            try (var reader = new InputStreamReader(Texts.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
                var translations = new Properties();
                translations.load(reader);
                assertEquals(code, english.keySet(), translations.stringPropertyNames());
            }
        }
    }
}
