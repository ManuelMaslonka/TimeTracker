package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import javax.swing.*;
import java.awt.Font;
import java.util.List;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class TimesheetControls {
    final WorkCapacitySummary capacity = new WorkCapacitySummary();
    final JBLabel interval = new JBLabel();
    final JButton previous = PluginButtons.button(AllIcons.Actions.Back);
    final JButton next = PluginButtons.button(AllIcons.Actions.Forward);
    final JButton reload = PluginButtons.button(AllIcons.Actions.Refresh);
    final JButton add = PluginButtons.button(text("log.time"), AllIcons.General.Add);
    final JButton settings = PluginButtons.compact(AllIcons.General.GearPlain, text("settings"));
    final JButton chooseStart = PluginButtons.button(text("start.date"), AllIcons.General.History);
    final JComboBox<WorklogPeriod.Mode> mode = new JComboBox<>(WorklogPeriod.Mode.values());
    final JComboBox<TimesheetViewMode> view = new JComboBox<>(TimesheetViewMode.values());

    void bind(TimesheetView displayView, TimesheetDisplay display, Runnable refresh, Runnable create) {
        ToolbarComboSizing.fit(mode);
        ToolbarComboSizing.fit(view);
        label(previous, "previous.period");
        label(next, "next.period");
        label(reload, "refresh");
        interval.setFont(interval.getFont().deriveFont(Font.BOLD));
        view.getAccessibleContext().setAccessibleName(text("timesheet.view"));
        view.addActionListener(_ -> {
            displayView.table.clearHover();
            display.showSelected();
        });
        reload.addActionListener(_ -> refresh.run());
        add.addActionListener(_ -> create.run());
    }

    JPanel toolbar() {
        return WorklogToolbar.create(List.of(view, mode, previous, interval, next, chooseStart), List.of(reload, add, settings, capacity.label));
    }

    void enable(boolean canEdit, boolean canConfigure, boolean canQueue) {
        for (var control : List.of(previous, next, reload, chooseStart, mode)) control.setEnabled(canEdit);
        add.setEnabled(canEdit || canQueue);
        view.setEnabled(canEdit || !canConfigure);
        settings.setEnabled(canConfigure);
    }

    private static void label(JButton button, String key) {
        button.setToolTipText(text(key));
        button.getAccessibleContext().setAccessibleName(text(key));
    }
}
