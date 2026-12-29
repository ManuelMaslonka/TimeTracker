package com.maslonka.jiraworklog.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ui.components.JBLabel;
import com.maslonka.jiraworklog.domain.WorklogPeriod;
import javax.swing.*;
import java.awt.Font;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class TimesheetControls {
    final JToggleButton monthlyTable = PluginButtons.toggle(TimesheetViewMode.TABLE.toString(), false);
    final TimesheetFilters filters = new TimesheetFilters();
    final WorkCapacitySummary capacity = new WorkCapacitySummary();
    final JBLabel interval = new JBLabel();
    final JButton previous = PluginButtons.button(Look.icon("left"));
    final JButton next = PluginButtons.button(Look.icon("right"));
    final JButton reload = PluginButtons.button(Look.icon("refresh"));
    final JButton add = PluginButtons.primary(text("log.time"));
    final JButton settings = PluginButtons.compact(AllIcons.Actions.MoreHorizontal, text("settings"));
    final JButton today = PluginButtons.button(text("capacity.day.today"));
    final JButton chooseStart = PluginButtons.button(text("start.date"));
    final JComboBox<WorklogPeriod.Mode> mode = new JComboBox<>(WorklogPeriod.Mode.values());
    final JComboBox<TimesheetViewMode> view = new JComboBox<>(TimesheetViewMode.values());

    void bind(TimesheetView displayView, TimesheetDisplay display, Runnable refresh, Runnable create) {
        filters.bind(display::filter);
        monthlyTable.addActionListener(_ -> display.showSelected());
        mode.addActionListener(_ -> display.showSelected());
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
        return WorklogToolbar.create(this);
    }

    void enable(boolean canEdit, boolean canConfigure, boolean canQueue) {
        for (var control : java.util.List.of(previous, next, reload, today, chooseStart, mode)) control.setEnabled(canEdit);
        add.setEnabled(canEdit || canQueue);
        view.setEnabled(canEdit || !canConfigure);
        settings.setEnabled(canConfigure);
    }

    private static void label(JButton button, String key) {
        button.setToolTipText(text(key));
        button.getAccessibleContext().setAccessibleName(text(key));
    }
}
