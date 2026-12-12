package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.i18n.Texts;
import javax.swing.JComboBox;
import javax.swing.JMenuItem;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import static com.maslonka.jiraworklog.i18n.Texts.text;

final class LanguageSettings {
    private static final String KEY = "jira.worklog.tracker.language";

    private LanguageSettings() {}

    static void initialize() { Texts.setLanguage(selectedLanguage()); }

    private static String selectedLanguage() { return PropertiesComponent.getInstance().getValue(KEY, "en"); }

    static JMenuItem menu(Project project) {
        var item = new JMenuItem(text("language") + "…");
        item.addActionListener(event -> choose(project));
        return item;
    }

    private static void choose(Project project) {
        var collator = Collator.getInstance(Texts.locale());
        var options = Texts.languageCodes().stream().map(Choice::new)
                .sorted(Comparator.comparing(Choice::toString, collator)).toArray(Choice[]::new);
        var selector = new JComboBox<>(options);
        selector.setSelectedItem(new Choice(selectedLanguage()));
        var dialog = new FormDialog(project, text("language"), text("apply"),
                FormDialog.fields(text("language"), selector)) {};
        if (!dialog.showAndGet() || !(selector.getSelectedItem() instanceof Choice choice)
                || choice.code().equals(selectedLanguage())) return;
        PropertiesComponent.getInstance().setValue(KEY, choice.code());
        Messages.showMessageDialog(project, text("restart.the.ide.to.apply.the.selected.language"),
                text("language"), Messages.getInformationIcon());
    }

    private record Choice(String code) {
        @Override public String toString() {
            var locale = Locale.forLanguageTag(code);
            return locale.getDisplayLanguage(locale);
        }
    }
}
