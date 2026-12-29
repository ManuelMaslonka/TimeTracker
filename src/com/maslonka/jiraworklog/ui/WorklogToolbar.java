package com.maslonka.jiraworklog.ui;

import com.intellij.util.ui.JBUI;
import com.maslonka.jiraworklog.domain.WorklogPeriod;

import javax.swing.*;
import java.awt.*;

import static com.maslonka.jiraworklog.i18n.Texts.text;

final class WorklogToolbar {
    private WorklogToolbar() {}

    static JPanel create(TimesheetControls controls) {
        var toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(TimelineColors.SURFACE);
        var row = new JPanel(new CommandRow());
        row.setOpaque(false);
        row.setBorder(JBUI.Borders.empty(5, 8));
        controls.interval.setHorizontalAlignment(SwingConstants.CENTER);
        controls.interval.setBorder(JBUI.Borders.empty(0, 12));
        row.add(views(controls));
        var period = Box.createHorizontalBox();
        for (var part : new JComponent[]{controls.previous, controls.interval, controls.next}) period.add(part);
        row.add(period);
        row.add(controls.today);
        row.add(controls.chooseStart);
        row.add(CommandRow.atEnd(controls.filters.query));
        row.add(controls.filters.project);
        row.add(controls.reload);
        row.add(controls.add);
        toolbar.add(row, BorderLayout.NORTH);
        toolbar.add(controls.capacity, BorderLayout.CENTER);
        toolbar.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent event) {
                boolean narrow = toolbar.getWidth() < JBUI.scale(600);
                controls.filters.query.setColumns(narrow ? 8 : 16);
                controls.capacity.narrow(narrow);
            }
        });
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TimelineColors.GRID));
        return toolbar;
    }

    static JPanel heading(TimesheetControls controls) {
        var heading = new JPanel(new BorderLayout());
        heading.setBackground(TimelineColors.SURFACE);
        heading.setBorder(JBUI.Borders.empty(6, 14, 5, 14));
        var title = new JLabel();
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() * 1.08f));
        title.setForeground(Look.TEXT);
        Runnable update = () -> title.setText(text(controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE ? "timesheet.timeline"
                : controls.mode.getSelectedItem() == WorklogPeriod.Mode.MONTH ? "timesheet.monthly" : "timesheet.weekly"));
        controls.view.addActionListener(_ -> update.run());
        controls.mode.addActionListener(_ -> update.run());
        update.run();
        var mine = new JLabel(" · " + text("my.work"));
        mine.setForeground(Look.MUTED);
        var names = Box.createHorizontalBox();
        names.add(Box.createRigidArea(new Dimension(0, JBUI.scale(28))));
        names.add(title);
        names.add(mine);
        var hint = new JLabel(text("timeline.hint.short"));
        hint.setFont(Look.small(hint.getFont()));
        hint.setForeground(Look.MUTED);
        controls.view.addActionListener(_ -> hint.setVisible(controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE));
        hint.setVisible(controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE);
        var end = Box.createHorizontalBox();
        end.add(hint);
        end.add(controls.monthlyTable);
        heading.add(names, BorderLayout.CENTER);
        heading.add(end, BorderLayout.EAST);
        return heading;
    }

    /** Week and Month open the overview of the period, Timeline shows the hours of the same period. */
    private static JPanel views(TimesheetControls controls) {
        var panel = new Look.Box(new GridLayout(1, 0, JBUI.scale(1), 0), TimelineColors.PANEL);
        panel.setBorder(JBUI.Borders.empty(3));
        var week = segment(WorklogPeriod.Mode.WEEK.toString(), "week");
        var month = segment(WorklogPeriod.Mode.MONTH.toString(), "calendar");
        var timeline = segment(TimesheetViewMode.TIMELINE.toString(), "timeline");
        week.addActionListener(_ -> overview(controls, WorklogPeriod.Mode.WEEK));
        month.addActionListener(_ -> overview(controls, WorklogPeriod.Mode.MONTH));
        timeline.addActionListener(_ -> controls.view.setSelectedItem(TimesheetViewMode.TIMELINE));
        Runnable update = () -> {
            boolean hours = controls.view.getSelectedItem() == TimesheetViewMode.TIMELINE;
            boolean monthly = controls.mode.getSelectedItem() == WorklogPeriod.Mode.MONTH;
            timeline.setSelected(hours);
            month.setSelected(!hours && monthly);
            week.setSelected(!hours && !monthly);
            week.setEnabled(controls.mode.isEnabled());
            month.setEnabled(controls.mode.isEnabled());
            timeline.setEnabled(controls.view.isEnabled());
        };
        for (var choice : java.util.List.of(controls.mode, controls.view)) {
            choice.addActionListener(_ -> update.run());
            choice.addPropertyChangeListener("enabled", _ -> update.run());
        }
        update.run();
        for (var segment : java.util.List.of(week, month, timeline)) panel.add(segment);
        return panel;
    }

    private static void overview(TimesheetControls controls, WorklogPeriod.Mode mode) {
        controls.view.setSelectedItem(TimesheetViewMode.TABLE);
        // Choosing a mode goes back to the current period, so the same one is not chosen again.
        if (controls.mode.getSelectedItem() != mode) controls.mode.setSelectedItem(mode);
        else controls.mode.repaint();
    }

    private static JToggleButton segment(String label, String icon) {
        return new FlatToggle(label, Look.icon(icon), FlatButtonUI.Kind.SEGMENT);
    }
}
