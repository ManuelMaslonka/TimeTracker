package com.maslonka.jiraworklog.ui;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.maslonka.jiraworklog.i18n.Texts;

import javax.swing.ButtonGroup;
import javax.swing.JMenu;
import javax.swing.JRadioButtonMenuItem;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class LanguageSettings {
    private static final String KEY = "jira.worklog.tracker.language";

    private LanguageSettings() {}

    static void initialize() {
        Texts.setLanguage(selectedLanguage());
    }

    private static String selectedLanguage() {
        return PropertiesComponent.getInstance().getValue(KEY, "en");
    }

    static JMenu menu(Project project) {
        var menu = new JMenu(text("language"));
        var group = new ButtonGroup();
        add(menu, group, project, "en", "English");
        add(menu, group, project, "sk", "Slovenčina");
        add(menu, group, project, "cs", "Čeština");
        return menu;
    }

    private static void add(JMenu menu, ButtonGroup group, Project project, String code, String label) {
        var item = new JRadioButtonMenuItem(label, code.equals(selectedLanguage()));
        group.add(item);
        menu.add(item);
        item.addActionListener(event -> {
            if (!code.equals(selectedLanguage())) {
                PropertiesComponent.getInstance().setValue(KEY, code);
                Messages.showMessageDialog(project, text("restart.the.ide.to.apply.the.selected.language"),
                        text("language"), Messages.getInformationIcon());
            }
        });
    }
}
