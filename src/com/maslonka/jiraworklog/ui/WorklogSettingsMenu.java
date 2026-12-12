package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import javax.swing.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogSettingsMenu {
    private WorklogSettingsMenu() {}

    static void bind(JButton settings, Project project, Runnable openConnection, Runnable progressSettings, Runnable capacitySettings, Runnable refreshHolidays) {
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
            JMenuItem capacity = new JMenuItem(text("capacity.title"), AllIcons.General.History);
            capacity.addActionListener(_ -> capacitySettings.run());
            menu.add(capacity);
            var holidays = new JMenuItem(text("capacity.calendar.refresh"), AllIcons.Actions.Refresh);
            holidays.setEnabled(!WorkCapacitySettings.country().isEmpty());
            holidays.addActionListener(_ -> refreshHolidays.run());
            menu.add(holidays);
            menu.add(LanguageSettings.menu(project));
            menu.show(settings, settings.getWidth() - menu.getPreferredSize().width, settings.getHeight());
        });
    }
}
