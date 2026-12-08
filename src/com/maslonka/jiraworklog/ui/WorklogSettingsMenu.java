package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import javax.swing.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogSettingsMenu {
    private WorklogSettingsMenu() {}

    static void bind(JButton settings, Project project, Runnable openConnection, Runnable progressSettings) {
        settings.setToolTipText(text("settings"));
        settings.getAccessibleContext().setAccessibleName(text("settings"));
        settings.addActionListener(_ -> {
            JPopupMenu menu = new JPopupMenu();
            JMenuItem connection = new JMenuItem(text("jira.connection"), AllIcons.General.GearPlain);
            connection.addActionListener(_ -> openConnection.run());
            JMenuItem progress = new JMenuItem(text("progress"), AllIcons.Actions.ListChanges);
            progress.addActionListener(_ -> progressSettings.run());
            menu.add(connection);
            menu.add(progress);
            menu.add(LanguageSettings.menu(project));
            menu.show(settings, settings.getWidth() - menu.getPreferredSize().width, settings.getHeight());
        });
    }
}
